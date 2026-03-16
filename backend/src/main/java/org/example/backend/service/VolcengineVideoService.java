package org.example.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URI;
import java.util.*;

@Service
public class VolcengineVideoService {

    private static final Logger log = LoggerFactory.getLogger(VolcengineVideoService.class);

    @Value("${aicomic.volc.ark.video.endpoint:https://ark.cn-beijing.volces.com/api/v3/contents/generations/tasks}")
    private String arkVideoEndpoint;
    @Value("${aicomic.volc.ark.token:20f620f8-bbb6-4581-9db3-51b92d80b3d5}")
    private String arkToken;
    @Value("${aicomic.volc.ark.video.model:doubao-seedance-1-5-pro-251215}")
    private String arkVideoModel;
    @Value("${aicomic.volc.ark.video.fallbackModel:doubao-seedance-1-5-pro-251215}")
    private String arkVideoFallbackModel;

    private final ObjectMapper mapper = new ObjectMapper();

    public Map<String, Object> createImageToVideoTask(String prompt, String imageUrl) {
        Map<String, Object> result = new HashMap<>();
        if (arkToken == null || arkToken.trim().isEmpty()) {
            result.put("error", "Ark token not configured");
            return result;
        }
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", arkVideoModel);
            List<Map<String, Object>> content = new ArrayList<>();
            Map<String, Object> textItem = new HashMap<>();
            textItem.put("type", "text");
            textItem.put("text", prompt == null ? "" : prompt);
            content.add(textItem);
            if (imageUrl != null && !imageUrl.trim().isEmpty()) {
                Map<String, Object> imageItem = new HashMap<>();
                imageItem.put("type", "image_url");
                Map<String, Object> imageUrlObj = new HashMap<>();
                imageUrlObj.put("url", imageUrl);
                imageItem.put("image_url", imageUrlObj);
                content.add(imageItem);
            }
            body.put("content", content);
            body.put("ratio", "adaptive");
            body.put("duration", 5);
            body.put("watermark", false);

            String bodyJson = mapper.writeValueAsString(body);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(arkToken);
            HttpEntity<String> entity = new HttpEntity<>(bodyJson, headers);
            RestTemplate rest = createRestTemplate();
            String resp = rest.postForObject(arkVideoEndpoint, entity, String.class);
            if (resp == null || resp.trim().isEmpty()) {
                result.put("error", "Empty response");
                return result;
            }
            JsonNode root = mapper.readTree(resp);
            // propagate error message if exists
            JsonNode err = root.path("error");
            if (err != null && !err.isMissingNode()) {
                String msg = err.path("message").asText();
                if (msg != null && !msg.isEmpty()) {
                    result.put("error", msg);
                } else {
                    result.put("error", err.toString());
                }
                String code = err.path("code").asText();
                if (code != null && !code.isEmpty()) {
                    result.put("code", code);
                }
            }
            JsonNode data = root.path("data");
            String taskId = data.path("id").asText();
            if (taskId == null || taskId.isEmpty()) {
                taskId = data.path("task_id").asText();
            }
            if (taskId == null || taskId.isEmpty()) {
                taskId = root.path("id").asText();
            }
            if (taskId == null || taskId.isEmpty()) {
                taskId = root.path("task_id").asText();
            }
            if (taskId != null && !taskId.isEmpty()) {
                result.put("taskId", taskId);
            }
            String status = data.path("status").asText();
            if (status == null || status.isEmpty()) {
                status = root.path("status").asText();
            }
            if (status != null && !status.isEmpty()) {
                result.put("status", status);
            }
            String videoUrl = extractVideoUrl(data);
            if (videoUrl == null || videoUrl.isEmpty()) {
                videoUrl = extractVideoUrl(root);
            }
            if (videoUrl != null && !videoUrl.isEmpty()) {
                result.put("videoUrl", videoUrl);
            }
            if (!result.containsKey("taskId") && !result.containsKey("videoUrl") && !result.containsKey("error")) {
                // fallback generic message
                result.put("error", "Video task not accepted");
            }
            if (result.containsKey("taskId") || result.containsKey("videoUrl")) {
                return result;
            }
            if (arkVideoFallbackModel != null && !arkVideoFallbackModel.trim().isEmpty()
                    && !arkVideoFallbackModel.equals(arkVideoModel)) {
                Map<String, Object> body2 = new HashMap<>();
                body2.put("model", arkVideoFallbackModel);
                body2.put("content", content);
                body2.put("ratio", "adaptive");
                body2.put("duration", 5);
                body2.put("watermark", false);
                String bodyJson2 = mapper.writeValueAsString(body2);
                HttpEntity<String> entity2 = new HttpEntity<>(bodyJson2, headers);
                String resp2 = rest.postForObject(arkVideoEndpoint, entity2, String.class);
                if (resp2 != null && !resp2.trim().isEmpty()) {
                    JsonNode root2 = mapper.readTree(resp2);
                    JsonNode err2 = root2.path("error");
                    if (err2 != null && !err2.isMissingNode()) {
                        String msg2 = err2.path("message").asText();
                        if (msg2 != null && !msg2.isEmpty()) {
                            result.put("error", msg2);
                        } else {
                            result.put("error", err2.toString());
                        }
                        String code2 = err2.path("code").asText();
                        if (code2 != null && !code2.isEmpty()) {
                            result.put("code", code2);
                        }
                    }
                    JsonNode data2 = root2.path("data");
                    String taskId2 = data2.path("id").asText();
                    if (taskId2 == null || taskId2.isEmpty()) taskId2 = data2.path("task_id").asText();
                    if (taskId2 == null || taskId2.isEmpty()) taskId2 = root2.path("id").asText();
                    if (taskId2 == null || taskId2.isEmpty()) taskId2 = root2.path("task_id").asText();
                    if (taskId2 != null && !taskId2.isEmpty()) result.put("taskId", taskId2);
                    String status2 = data2.path("status").asText();
                    if (status2 == null || status2.isEmpty()) status2 = root2.path("status").asText();
                    if (status2 != null && !status2.isEmpty()) result.put("status", status2);
                    String videoUrl2 = extractVideoUrl(data2);
                    if (videoUrl2 == null || videoUrl2.isEmpty()) videoUrl2 = extractVideoUrl(root2);
                    if (videoUrl2 != null && !videoUrl2.isEmpty()) result.put("videoUrl", videoUrl2);
                    if (!result.containsKey("taskId") && !result.containsKey("videoUrl") && !result.containsKey("error")) {
                        result.put("error", "Video task not accepted");
                    }
                }
            }
            return result;
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            log.error("Ark video task http error: {}", e.getMessage());
            int code = e.getStatusCode().value();
            if (code == 401) {
                result.put("error", "Ark token invalid or missing");
                result.put("code", "UNAUTHORIZED");
            } else {
                String body = e.getResponseBodyAsString();
                result.put("error", body != null && !body.trim().isEmpty() ? body : "Video task failed");
                result.put("code", String.valueOf(code));
            }
            return result;
        } catch (Exception e) {
            log.error("Ark video task failed: {}", e.getMessage());
            result.put("error", "Video task failed");
            return result;
        }
    }

    public Map<String, Object> getTask(String taskId) {
        Map<String, Object> result = new HashMap<>();
        if (arkToken == null || arkToken.trim().isEmpty()) {
            result.put("error", "Ark token not configured");
            return result;
        }
        if (taskId == null || taskId.trim().isEmpty()) {
            result.put("error", "Task id missing");
            return result;
        }
        try {
            String url = arkVideoEndpoint.endsWith("/") ? arkVideoEndpoint + taskId : arkVideoEndpoint + "/" + taskId;
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(arkToken);
            HttpEntity<Void> entity = new HttpEntity<>(headers);
            RestTemplate rest = createRestTemplate();
            String resp = rest.exchange(url, org.springframework.http.HttpMethod.GET, entity, String.class).getBody();
            if (resp == null || resp.trim().isEmpty()) {
                result.put("error", "Empty response");
                return result;
            }
            JsonNode root = mapper.readTree(resp);
            JsonNode err = root.path("error");
            if (err != null && !err.isMissingNode()) {
                String msg = err.path("message").asText();
                if (msg != null && !msg.isEmpty()) {
                    result.put("error", msg);
                }
                String code = err.path("code").asText();
                if (code != null && !code.isEmpty()) {
                    result.put("code", code);
                }
            }
            JsonNode data = root.path("data");
            String status = data.path("status").asText();
            if (status == null || status.isEmpty()) {
                status = root.path("status").asText();
            }
            if (status != null && !status.isEmpty()) {
                result.put("status", status);
            }
            String message = data.path("message").asText();
            if (message != null && !message.isEmpty()) {
                result.put("message", message);
            }
            String videoUrl = extractVideoUrl(data);
            if (videoUrl == null || videoUrl.isEmpty()) {
                videoUrl = extractVideoUrl(root);
            }
            if (videoUrl != null && !videoUrl.isEmpty()) {
                result.put("videoUrl", videoUrl);
            }
            return result;
        } catch (Exception e) {
            log.error("Ark video task query failed: {}", e.getMessage());
            result.put("error", "Task query failed");
            return result;
        }
    }

    private String extractVideoUrl(JsonNode node) {
        if (node == null || node.isMissingNode()) return null;
        if (node.isObject()) {
            if (node.has("content")) {
                String url = node.path("content").path("video_url").asText();
                if (url != null && !url.isEmpty()) return url;
            }
            if (node.has("video_url")) {
                String url = node.path("video_url").asText();
                if (url != null && !url.isEmpty()) return url;
            }
            if (node.has("type") && "video_url".equalsIgnoreCase(node.path("type").asText())) {
                String url = node.path("video_url").path("url").asText();
                if (url != null && !url.isEmpty()) return url;
                url = node.path("url").asText();
                if (url != null && !url.isEmpty()) return url;
            }
            if (node.has("type") && "video".equalsIgnoreCase(node.path("type").asText())) {
                String url = node.path("url").asText();
                if (url != null && !url.isEmpty()) return url;
            }
            if (node.has("video_url")) {
                JsonNode v = node.path("video_url");
                String url = v.path("url").asText();
                if (url != null && !url.isEmpty()) return url;
            }
            if (node.has("url")) {
                String url = node.path("url").asText();
                if (url != null && isVideoUrl(url)) return url;
            }
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                String found = extractVideoUrl(entry.getValue());
                if (found != null && !found.isEmpty()) return found;
            }
        } else if (node.isArray()) {
            for (JsonNode item : node) {
                String found = extractVideoUrl(item);
                if (found != null && !found.isEmpty()) return found;
            }
        }
        return null;
    }

    private boolean isVideoUrl(String url) {
        String lower = url.toLowerCase(Locale.ROOT);
        return lower.endsWith(".mp4") || lower.endsWith(".mov") || lower.contains(".mp4?") || lower.contains(".mov?");
    }

    private RestTemplate createRestTemplate() {
        String envProxy = Optional.ofNullable(System.getenv("HTTPS_PROXY"))
                .orElse(System.getenv("HTTP_PROXY"));
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        try {
            if (envProxy != null && !envProxy.trim().isEmpty()) {
                URI uri = URI.create(envProxy);
                Proxy proxy = new Proxy(Proxy.Type.HTTP, new InetSocketAddress(uri.getHost(), uri.getPort()));
                factory.setProxy(proxy);
            }
        } catch (Exception ignore) {}
        factory.setConnectTimeout(15000);
        factory.setReadTimeout(220000);
        return new RestTemplate(factory);
    }
}
