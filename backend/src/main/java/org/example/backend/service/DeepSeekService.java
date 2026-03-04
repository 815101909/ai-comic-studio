package org.example.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.net.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

@Service
public class DeepSeekService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekService.class);

    @Value("${aicomic.deepseek.apiKey:}")
    private String apiKey;

    @Value("${aicomic.deepseek.model:deepseek-chat}")
    private String model;

    @Value("${aicomic.deepseek.endpoint:https://api.deepseek.com/chat/completions}")
    private String endpoint;

    private RestTemplate createRestTemplate() {
        try {
            String envProxy = Optional.ofNullable(System.getenv("HTTPS_PROXY"))
                    .orElse(System.getenv("HTTP_PROXY"));
            boolean usePropProxy = false;
            String propHost = System.getProperty("aicomic.proxy.host", "");
            int propPort = Integer.parseInt(System.getProperty("aicomic.proxy.port", "0"));
            String propUser = System.getProperty("aicomic.proxy.user", "");
            String propPass = System.getProperty("aicomic.proxy.pass", "");
            if (!propHost.isEmpty() && propPort > 0) {
                usePropProxy = true;
            }
            if (envProxy != null && !envProxy.trim().isEmpty() || usePropProxy) {
                Proxy proxy;
                if (usePropProxy) {
                    proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(propHost, propPort));
                    if (!propUser.isEmpty()) {
                        final String u = propUser;
                        final char[] p = propPass.toCharArray();
                        java.net.Authenticator.setDefault(new java.net.Authenticator() {
                            @Override
                            protected PasswordAuthentication getPasswordAuthentication() {
                                return new PasswordAuthentication(u, p);
                            }
                        });
                    }
                } else {
                    URI uri = URI.create(envProxy);
                    proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(uri.getHost(), uri.getPort()));
                    String ui = uri.getUserInfo();
                    if (ui != null && !ui.isEmpty()) {
                        String[] parts = ui.split(":", 2);
                        final String u = parts[0];
                        final String pw = parts.length > 1 ? parts[1] : "";
                        java.net.Authenticator.setDefault(new java.net.Authenticator() {
                            @Override
                            protected PasswordAuthentication getPasswordAuthentication() {
                                return new PasswordAuthentication(u, pw.toCharArray());
                            }
                        });
                    }
                }
                SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
                factory.setProxy(proxy);
                factory.setConnectTimeout(15000);
                factory.setReadTimeout(90000);
                return new RestTemplate(factory);
            }
        } catch (Exception e) {
            log.warn("Proxy setup failed: {}", e.getMessage());
        }
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(15000);
        factory.setReadTimeout(90000);
        return new RestTemplate(factory);
    }
    private final ObjectMapper mapper = new ObjectMapper();

    public Optional<Map<String, Object>> expandStory(String title, String genre, String story) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.warn("DeepSeek API key is not configured. Using fallback content.");
            return Optional.empty();
        }
        try {
            RestTemplate restTemplate = createRestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Accept", "application/json");

            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("temperature", 0.8);
            body.put("max_tokens", 5200);
            body.put("stream", false);

            String systemPrompt = String.join("\n", Arrays.asList(
                    "你是一位专业的漫剧编剧，擅长将简短的故事灵感扩展为完整的漫剧剧本。",
                    "你需要：",
                    "1. 保留用户的核心创意和故事走向",
                    "2. 丰富场景描写、人物对话、情绪氛围",
                    "3. 构建清晰的故事结构（开端、发展、高潮、结局）",
                    "4. 每个场景要有画面感，适合漫画呈现",
                    "5. 对话要自然生动，符合角色性格",
                    "6. 故事类型为：" + (genre == null || genre.trim().isEmpty() ? "通用" : genre)
            ));
            String userPrompt = String.format(Locale.CHINA,
                    "请将以下故事灵感扩展为完整的漫剧剧本：\n\n%s故事灵感：\n%s\n\n请生成至少800字的完整故事脚本，包含详细的场景描写和角色对话。",
                    (title != null && !title.trim().isEmpty()) ? ("标题：" + title + "\n") : "",
                    story == null ? "" : story);

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(msg("system", systemPrompt));
            messages.add(msg("user", userPrompt));
            body.put("messages", messages);

            HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(body), headers);
            List<String> endpoints = new ArrayList<>();
            endpoints.add(endpoint);
            if (endpoint.contains("/v1/")) {
                endpoints.add(endpoint.replace("/v1/", "/"));
            } else if (endpoint.contains("api.deepseek.com/")) {
                endpoints.add(endpoint.replace("api.deepseek.com/", "api.deepseek.com/v1/"));
            }
            String resp = null;
            for (String ep : new LinkedHashSet<>(endpoints)) {
                for (int attempt = 1; attempt <= 2; attempt++) {
                    try {
                        resp = restTemplate.postForObject(ep, entity, String.class);
                        if (resp != null && !resp.trim().isEmpty()) {
                            break;
                        }
                    } catch (Exception ex) {
                        if (isUnknownHost(ex)) {
                            log.error("DNS resolve failed for DeepSeek endpoint: {}", ep);
                            return Optional.empty();
                        }
                        if (isTimeout(ex)) {
                            log.warn("DeepSeek call timeout on attempt {} to {}", attempt, ep);
                            try { Thread.sleep(800L * attempt); } catch (InterruptedException ignored) {}
                            continue;
                        }
                        log.error("DeepSeek call error on {} attempt {}: {}", ep, attempt, ex.getMessage());
                        break;
                    }
                }
                if (resp != null && !resp.trim().isEmpty()) {
                    break;
                }
            }

            if (resp == null || resp.trim().isEmpty()) {
                log.warn("DeepSeek API returned empty response.");
                return Optional.empty();
            }
            JsonNode root = mapper.readTree(resp);
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.size() == 0) {
                log.warn("DeepSeek API response has no choices: {}", root.toString());
                return Optional.empty();
            }
            String content = choices.get(0).path("message").path("content").asText();
            if (content == null) {
                log.warn("DeepSeek API response content is null.");
                return Optional.empty();
            }
            Map<String, Object> result = new HashMap<>();
            result.put("title", (title == null || title.trim().isEmpty()) ? "未命名漫剧项目" : title);
            result.put("expandedStory", new String(content.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8));
            result.put("source", "deepseek");
            return Optional.of(result);
        } catch (Exception e) {
            log.error("DeepSeek API call failed: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<String> generateCoverPrompt(String title, String genre, String storyOrSummary) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            return Optional.empty();
        }
        try {
            RestTemplate restTemplate = createRestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Accept", "application/json");

            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("temperature", 0.6);
            body.put("max_tokens", 500);
            body.put("stream", false);

            String systemPrompt = String.join("\n", Arrays.asList(
                    "你是一位封面设计提示词工程师，请根据故事生成「封面图」的中文描述提示词。",
                    "要求：1) 聚焦主角与场景，不要剧透；2) 无任何文字元素；3) 强调光影与构图；4) 20-40字；",
                    "输出JSON：{\"coverPrompt\":\"...\"}，不要输出其它文本。"
            ));
            String userPrompt = String.format(Locale.CHINA,
                    "标题：%s\n类型：%s\n故事摘要：%s",
                    (title == null || title.trim().isEmpty()) ? "未命名" : title,
                    (genre == null || genre.trim().isEmpty()) ? "通用" : genre,
                    storyOrSummary == null ? "" : storyOrSummary);

            Map<String, Object> msgBody = new HashMap<>();
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(msg("system", systemPrompt));
            messages.add(msg("user", userPrompt));
            msgBody.put("model", model);
            msgBody.put("temperature", 0.6);
            msgBody.put("max_tokens", 300);
            msgBody.put("stream", false);
            msgBody.put("messages", messages);

            HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(msgBody), headers);
            String resp = restTemplate.postForObject(endpoint, entity, String.class);
            if (resp == null || resp.trim().isEmpty()) return Optional.empty();
            JsonNode root = mapper.readTree(resp);
            String content = root.path("choices").path(0).path("message").path("content").asText();
            if (content == null || content.trim().isEmpty()) return Optional.empty();
            try {
                JsonNode obj = mapper.readTree(content.trim());
                String prompt = obj.path("coverPrompt").asText();
                if (prompt != null && !prompt.trim().isEmpty()) {
                    return Optional.of(prompt.trim());
                }
            } catch (Exception ignored) {
                // fallback: strip possible leading label
                String cleaned = content.replaceAll("^\\s*coverPrompt\\s*[:：]\\s*", "").trim();
                if (!cleaned.isEmpty()) return Optional.of(cleaned);
            }
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public Optional<List<Map<String, Object>>> extractCharacters(String title, String genre, String story) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.warn("DeepSeek API key is not configured. Using fallback content.");
            return Optional.empty();
        }
        try {
            RestTemplate restTemplate = createRestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Accept", "application/json");

            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("temperature", 0.7);
            body.put("max_tokens", 5200);
            body.put("stream", false);

            String systemPrompt = String.join("\n", Arrays.asList(
                    "你是一位专业的漫剧角色设计师。请从给定故事中提取主要角色，并为每个角色提供详细描述。",
                    "描述要包含：外貌特征、服装风格、性格特点、在故事中的角色定位。",
                    "最多输出6个角色。",
                    "故事类型为：" + (genre == null || genre.trim().isEmpty() ? "通用" : genre),
                    "请严格输出JSON，不要输出任何额外文本。",
                    "JSON格式：{\"characters\":[{\"name\":\"角色名\",\"description\":\"角色描述\"}]}"
            ));
            String userPrompt = String.format(Locale.CHINA,
                    "标题：%s\n故事：%s",
                    (title == null || title.trim().isEmpty()) ? "未命名" : title,
                    story == null ? "" : story);

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(msg("system", systemPrompt));
            messages.add(msg("user", userPrompt));
            body.put("messages", messages);

            HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(body), headers);
            List<String> endpoints = new ArrayList<>();
            endpoints.add(endpoint);
            if (endpoint.contains("/v1/")) {
                endpoints.add(endpoint.replace("/v1/", "/"));
            } else if (endpoint.contains("api.deepseek.com/")) {
                endpoints.add(endpoint.replace("api.deepseek.com/", "api.deepseek.com/v1/"));
            }
            String resp = null;
            for (String ep : new LinkedHashSet<>(endpoints)) {
                for (int attempt = 1; attempt <= 2; attempt++) {
                    try {
                        resp = restTemplate.postForObject(ep, entity, String.class);
                        if (resp != null && !resp.trim().isEmpty()) {
                            break;
                        }
                    } catch (Exception ex) {
                        if (isUnknownHost(ex)) {
                            log.error("DNS resolve failed for DeepSeek endpoint: {}", ep);
                            return Optional.empty();
                        }
                        if (isTimeout(ex)) {
                            log.warn("DeepSeek call timeout on attempt {} to {}", attempt, ep);
                            try { Thread.sleep(800L * attempt); } catch (InterruptedException ignored) {}
                            continue;
                        }
                        log.error("DeepSeek call error on {} attempt {}: {}", ep, attempt, ex.getMessage());
                        break;
                    }
                }
                if (resp != null && !resp.trim().isEmpty()) {
                    break;
                }
            }

            if (resp == null || resp.trim().isEmpty()) {
                log.warn("DeepSeek API returned empty response.");
                return Optional.empty();
            }
            JsonNode root = mapper.readTree(resp);
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.size() == 0) {
                log.warn("DeepSeek API response has no choices: {}", root.toString());
                return Optional.empty();
            }
            String content = choices.get(0).path("message").path("content").asText();
            if (content == null) {
                log.warn("DeepSeek API response content is null.");
                return Optional.empty();
            }
            Optional<List<Map<String, Object>>> parsed = parseCharactersFromContent(content);
            if (parsed.isPresent()) {
                return parsed;
            }
            return Optional.empty();
        } catch (Exception e) {
            log.error("DeepSeek API call failed: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<List<Map<String, Object>>> splitStoryboard(String title, String genre, String story) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.warn("DeepSeek API key is not configured. Using fallback content.");
            return Optional.empty();
        }
        try {
            RestTemplate restTemplate = createRestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);
            headers.set("Accept", "application/json");

            Map<String, Object> body = new HashMap<>();
            body.put("model", model);
            body.put("temperature", 0.6);
            body.put("max_tokens", 5200);
            body.put("stream", false);

            String systemPrompt = String.join("\n", Arrays.asList(
                    "你是一位专业的分镜导演，请将故事拆分为8-12个镜头。",
                    "每个镜头需包含：画面描述、图片提示词（中文）、视频提示词（中文）、出现角色列表。",
                    "不要输出“第X幕/第一幕/第二幕/标题/章节”等结构性文字，也不要复述标题。",
                    "每个镜头只描述具体画面，不要包含阶段标题。",
                    "故事类型为：" + (genre == null || genre.trim().isEmpty() ? "通用" : genre),
                    "请严格按编号输出，不要输出任何额外文本。",
                    "格式示例：",
                    "1. 镜头描述：......",
                    "图片提示词：......",
                    "视频提示词：......",
                    "角色：角色A, 角色B"
            ));
            String userPrompt = String.format(Locale.CHINA,
                    "标题：%s\n故事：%s",
                    (title == null || title.trim().isEmpty()) ? "未命名" : title,
                    story == null ? "" : story);

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(msg("system", systemPrompt));
            messages.add(msg("user", userPrompt));
            body.put("messages", messages);

            HttpEntity<String> entity = new HttpEntity<>(mapper.writeValueAsString(body), headers);
            List<String> endpoints = new ArrayList<>();
            endpoints.add(endpoint);
            if (endpoint.contains("/v1/")) {
                endpoints.add(endpoint.replace("/v1/", "/"));
            } else if (endpoint.contains("api.deepseek.com/")) {
                endpoints.add(endpoint.replace("api.deepseek.com/", "api.deepseek.com/v1/"));
            }
            String resp = null;
            for (String ep : new LinkedHashSet<>(endpoints)) {
                for (int attempt = 1; attempt <= 2; attempt++) {
                    try {
                        resp = restTemplate.postForObject(ep, entity, String.class);
                        if (resp != null && !resp.trim().isEmpty()) {
                            break;
                        }
                    } catch (Exception ex) {
                        if (isUnknownHost(ex)) {
                            log.error("DNS resolve failed for DeepSeek endpoint: {}", ep);
                            return Optional.empty();
                        }
                        if (isTimeout(ex)) {
                            log.warn("DeepSeek call timeout on attempt {} to {}", attempt, ep);
                            try { Thread.sleep(800L * attempt); } catch (InterruptedException ignored) {}
                            continue;
                        }
                        log.error("DeepSeek call error on {} attempt {}: {}", ep, attempt, ex.getMessage());
                        break;
                    }
                }
                if (resp != null && !resp.trim().isEmpty()) {
                    break;
                }
            }

            if (resp == null || resp.trim().isEmpty()) {
                log.warn("DeepSeek API returned empty response.");
                return Optional.empty();
            }
            JsonNode root = mapper.readTree(resp);
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.size() == 0) {
                log.warn("DeepSeek API response has no choices: {}", root.toString());
                return Optional.empty();
            }
            String content = choices.get(0).path("message").path("content").asText();
            if (content == null) {
                log.warn("DeepSeek API response content is null.");
                return Optional.empty();
            }
            Optional<List<Map<String, Object>>> parsed = parseScenesFromContent(content);
            if (parsed.isPresent()) {
                return parsed;
            }
            return Optional.empty();
        } catch (Exception e) {
            log.error("DeepSeek API call failed: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private Optional<List<Map<String, Object>>> parseCharactersFromContent(String content) {
        String trimmed = content.trim();
        List<String> candidates = new ArrayList<>();
        candidates.add(trimmed);
        int objStart = trimmed.indexOf('{');
        int objEnd = trimmed.lastIndexOf('}');
        if (objStart >= 0 && objEnd > objStart) {
            candidates.add(trimmed.substring(objStart, objEnd + 1));
        }
        int arrStart = trimmed.indexOf('[');
        int arrEnd = trimmed.lastIndexOf(']');
        if (arrStart >= 0 && arrEnd > arrStart) {
            candidates.add(trimmed.substring(arrStart, arrEnd + 1));
        }

        for (String c : candidates) {
            try {
                JsonNode node = mapper.readTree(c);
                JsonNode arr = node.isArray() ? node : node.path("characters");
                if (arr != null && arr.isArray()) {
                    List<Map<String, Object>> list = new ArrayList<>();
                    for (JsonNode item : arr) {
                        String name = item.path("name").asText();
                        String description = item.path("description").asText();
                        if (name != null && !name.trim().isEmpty()) {
                            Map<String, Object> m = new LinkedHashMap<>();
                            m.put("name", name.trim());
                            m.put("description", description == null ? "" : description.trim());
                            list.add(m);
                        }
                    }
                    if (!list.isEmpty()) {
                        return Optional.of(list);
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return Optional.empty();
    }

    private Optional<List<Map<String, Object>>> parseScenesFromContent(String content) {
        String trimmed = content.trim();
        List<String> candidates = new ArrayList<>();
        candidates.add(trimmed);
        int objStart = trimmed.indexOf('{');
        int objEnd = trimmed.lastIndexOf('}');
        if (objStart >= 0 && objEnd > objStart) {
            candidates.add(trimmed.substring(objStart, objEnd + 1));
        }
        int arrStart = trimmed.indexOf('[');
        int arrEnd = trimmed.lastIndexOf(']');
        if (arrStart >= 0 && arrEnd > arrStart) {
            candidates.add(trimmed.substring(arrStart, arrEnd + 1));
        }

        for (String c : candidates) {
            try {
                JsonNode node = mapper.readTree(c);
                JsonNode arr = node.isArray() ? node : node.path("scenes");
                if (arr != null && arr.isArray()) {
                    List<Map<String, Object>> list = new ArrayList<>();
                    for (JsonNode item : arr) {
                        String description = item.path("description").asText();
                        String imagePrompt = item.path("imagePrompt").asText();
                        String videoPrompt = item.path("videoPrompt").asText();
                        List<String> characters = new ArrayList<>();
                        JsonNode chars = item.path("characters");
                        if (chars != null && chars.isArray()) {
                            for (JsonNode ch : chars) {
                                String n = ch.asText();
                                if (n != null && !n.trim().isEmpty()) {
                                    characters.add(n.trim());
                                }
                            }
                        }
                        if (description != null && !description.trim().isEmpty()) {
                            Map<String, Object> m = new LinkedHashMap<>();
                            m.put("description", description.trim());
                            m.put("imagePrompt", imagePrompt == null ? "" : imagePrompt.trim());
                            m.put("videoPrompt", videoPrompt == null ? "" : videoPrompt.trim());
                            m.put("characters", characters);
                            list.add(m);
                        }
                    }
                    if (!list.isEmpty()) {
                        return Optional.of(list);
                    }
                }
            } catch (Exception ignored) {
            }
        }
        Optional<List<Map<String, Object>>> numbered = parseNumberedScenes(trimmed);
        if (numbered.isPresent()) {
            return numbered;
        }
        return Optional.empty();
    }

    private Optional<List<Map<String, Object>>> parseNumberedScenes(String content) {
        String text = content.replace("\r\n", "\n");
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(?m)^\\s*(\\d+)[\\.、]\\s*");
        java.util.regex.Matcher matcher = pattern.matcher(text);
        List<Integer> starts = new ArrayList<>();
        while (matcher.find()) {
            starts.add(matcher.start());
        }
        if (starts.isEmpty()) {
            return Optional.empty();
        }
        starts.add(text.length());
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 0; i < starts.size() - 1; i++) {
            int start = starts.get(i);
            int end = starts.get(i + 1);
            String block = text.substring(start, end).trim();
            if (block.isEmpty()) continue;
            java.util.Set<String> labels = new java.util.LinkedHashSet<>(java.util.Arrays.asList(
                    "画面描述", "镜头描述", "图片提示词", "视频提示词", "角色"
            ));
            String description = extractBlockValue(block, "画面描述", labels);
            if (description == null || description.trim().isEmpty()) {
                description = extractBlockValue(block, "镜头描述", labels);
            }
            String imagePrompt = extractBlockValue(block, "图片提示词", labels);
            String videoPrompt = extractBlockValue(block, "视频提示词", labels);
            String charactersLine = extractBlockValue(block, "角色", labels);
            List<String> characters = new ArrayList<>();
            if (charactersLine != null && !charactersLine.trim().isEmpty()) {
                String[] parts = charactersLine.split("[,，、]");
                for (String p : parts) {
                    String t = p.trim();
                    if (!t.isEmpty()) characters.add(t);
                }
            }
            if (description == null || description.trim().isEmpty()) {
                String[] lines = block.split("\n");
                description = lines[0].replaceFirst("^\\s*\\d+[\\.、]\\s*", "").trim();
            }
            description = normalizeSceneDescription(description);
            if (description != null && !description.trim().isEmpty()) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("description", description.trim());
                m.put("imagePrompt", imagePrompt == null ? "" : imagePrompt.trim());
                m.put("videoPrompt", videoPrompt == null ? "" : videoPrompt.trim());
                m.put("characters", characters);
                list.add(m);
            }
        }
        if (list.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(list);
    }

    private String extractLineValue(String block, String label) {
        java.util.regex.Pattern p = java.util.regex.Pattern.compile("(?m)^\\s*" + java.util.regex.Pattern.quote(label) + "\\s*[:：]\\s*(.+)$");
        java.util.regex.Matcher m = p.matcher(block);
        if (m.find()) {
            return m.group(1).trim();
        }
        return null;
    }

    private String extractBlockValue(String block, String label, java.util.Set<String> stopLabels) {
        String[] lines = block.split("\n");
        StringBuilder sb = null;
        java.util.regex.Pattern labelPattern = java.util.regex.Pattern.compile("^\\s*" + java.util.regex.Pattern.quote(label) + "\\s*[:：]\\s*(.*)$");
        StringBuilder stop = new StringBuilder();
        for (String l : stopLabels) {
            if (stop.length() > 0) stop.append("|");
            stop.append(java.util.regex.Pattern.quote(l));
        }
        java.util.regex.Pattern stopPattern = java.util.regex.Pattern.compile("^\\s*(?:" + stop + ")\\s*[:：].*$");
        for (String line : lines) {
            if (sb == null) {
                java.util.regex.Matcher m = labelPattern.matcher(line);
                if (m.find()) {
                    sb = new StringBuilder();
                    String first = m.group(1).trim();
                    if (!first.isEmpty()) sb.append(first);
                }
            } else {
                if (stopPattern.matcher(line).find()) {
                    break;
                }
                String t = line.trim();
                if (!t.isEmpty()) {
                    if (sb.length() > 0) sb.append(' ');
                    sb.append(t);
                }
            }
        }
        return sb == null ? null : sb.toString().trim();
    }

    private String normalizeSceneDescription(String description) {
        if (description == null) return null;
        String text = description.trim();
        text = text.replaceFirst("^(第\\s*[一二三四五六七八九十\\d]+\\s*幕[:：\\-\\s]*)", "");
        text = text.replaceFirst("^(标题|章节)[:：\\-\\s]*", "");
        return text.trim();
    }

    private Map<String, String> msg(String role, String content) {
        Map<String, String> m = new HashMap<>();
        m.put("role", role);
        m.put("content", content);
        return m;
    }

    private boolean isTimeout(Throwable t) {
        Throwable e = t;
        while (e != null) {
            if (e instanceof java.net.SocketTimeoutException) return true;
            e = e.getCause();
        }
        return false;
    }

    private boolean isUnknownHost(Throwable t) {
        Throwable e = t;
        while (e != null) {
            if (e instanceof java.net.UnknownHostException) return true;
            e = e.getCause();
        }
        return false;
    }
}
