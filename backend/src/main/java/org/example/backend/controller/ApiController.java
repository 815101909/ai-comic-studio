package org.example.backend.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import org.springframework.beans.factory.annotation.Value;

import java.util.*;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final org.example.backend.service.DeepSeekService deepSeekService;
    private final org.example.backend.service.VolcengineImageService volcengineImageService;
    private final org.example.backend.service.VolcengineVideoService volcengineVideoService;
    private final org.example.backend.service.FileStorageService fileStorageService;
    @Value("${aicomic.publicBaseUrl:}")
    private String publicBaseUrl;

    public ApiController(org.example.backend.service.DeepSeekService deepSeekService,
                         org.example.backend.service.VolcengineImageService volcengineImageService,
                         org.example.backend.service.VolcengineVideoService volcengineVideoService,
                         org.example.backend.service.FileStorageService fileStorageService) {
        this.deepSeekService = deepSeekService;
        this.volcengineImageService = volcengineImageService;
        this.volcengineVideoService = volcengineVideoService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> res = new HashMap<>();
        res.put("status", "ok");
        res.put("ts", System.currentTimeMillis());
        return res;
    }

    @GetMapping("/home/cases")
    public List<Map<String, Object>> cases(@RequestParam(defaultValue = "6") int limit) {
        List<Map<String, Object>> list = new ArrayList<>();
        for (int i = 1; i <= limit; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("projectId", i);
            item.put("title", "示例作品 " + i);
            item.put("genre", "奇幻冒险");
            item.put("coverUrl", "/images/showcase-" + ((i - 1) % 6 + 1) + ".jpg");
            item.put("videoUrl", "");
            item.put("duration", 60);
            item.put("views", 1000 * i);
            list.add(item);
        }
        return list;
    }

    @PostMapping(value = "/story/expand", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> expandStory(@RequestBody Map<String, Object> body) {
        String title = Optional.ofNullable((String) body.get("title")).orElse("未命名漫剧项目");
        String genre = Optional.ofNullable((String) body.get("genre")).orElse("奇幻冒险");
        String story = Optional.ofNullable((String) body.get("story")).orElse("");

        Optional<Map<String, Object>> ai = deepSeekService.expandStory(title, genre, story);
        if (ai.isPresent()) {
            Map<String, Object> res = new HashMap<>(ai.get());
            String summary = res.getOrDefault("expandedStory", "").toString();
            deepSeekService.generateCoverPrompt(title, genre, summary.isEmpty() ? story : summary)
                    .ifPresent(prompt -> res.put("coverPrompt", prompt));
            return res;
        }
        String expanded = "[AI生成的故事扩展]\n\n"
                + "基于你的灵感\"" + story + "\"，这是一个关于" + genre + "的故事。\n\n"
                + "第一幕：起源\n在遥远的未来，人类已经掌握了星际旅行的技术...\n\n"
                + "第二幕：冲突\n主角意外发现了一个惊人的秘密...\n\n"
                + "第三幕：高潮\n最终决战即将来临...";

        Map<String, Object> res = new HashMap<>();
        res.put("title", title);
        res.put("expandedStory", expanded);
        res.put("coverPrompt", "主角剪影立于城市天际线前，霓虹与薄雾交织，强光对比，无文字");
        res.put("source", "mock");
        return res;
    }

    @PostMapping(value = "/story/characters", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> characters(@RequestBody Map<String, Object> body) {
        String title = Optional.ofNullable((String) body.get("title")).orElse("未命名漫剧项目");
        String genre = Optional.ofNullable((String) body.get("genre")).orElse("通用");
        String expandedStory = Optional.ofNullable((String) body.get("expandedStory")).orElse("");
        String story = (expandedStory != null && !expandedStory.trim().isEmpty())
                ? expandedStory
                : Optional.ofNullable((String) body.get("story")).orElse("");
        Optional<List<Map<String, Object>>> ai = deepSeekService.extractCharacters(title, genre, story);
        if (ai.isPresent()) {
            Map<String, Object> res = new HashMap<>();
            res.put("characters", ai.get());
            res.put("source", "deepseek");
            return res;
        }
        List<Map<String, Object>> chars = new ArrayList<>();
        chars.add(charItem("主角", "年轻的探险家，棕色短发，身穿复古飞行员夹克"));
        chars.add(charItem("反派", "神秘的黑衣人，戴着面具，眼神冷酷"));
        Map<String, Object> res = new HashMap<>();
        res.put("characters", chars);
        res.put("source", "mock");
        return res;
    }

    @PostMapping(value = "/storyboard/generate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> generateStoryboard(@RequestBody Map<String, Object> body) {
        String title = Optional.ofNullable((String) body.get("title")).orElse("未命名漫剧项目");
        String genre = Optional.ofNullable((String) body.get("genre")).orElse("通用");
        String story = Optional.ofNullable((String) body.get("story")).orElse("");
        Optional<List<Map<String, Object>>> ai = deepSeekService.splitStoryboard(title, genre, story);
        if (ai.isPresent()) {
            Map<String, Object> res = new HashMap<>();
            res.put("scenes", ai.get());
            res.put("source", "deepseek");
            return res;
        }
        Map<String, Object> res = new HashMap<>();
        res.put("scenes", fallbackScenes(story, genre));
        res.put("source", "mock");
        return res;
    }

    @PostMapping(value = "/image/generate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> generateImage(@RequestBody Map<String, Object> body) {
        String type = Optional.ofNullable((String) body.get("type")).orElse("cover");
        String imageUrl;
        boolean usedArk = false;
        if ("cover".equalsIgnoreCase(type)) {
            String prompt = Optional.ofNullable((String) body.get("prompt")).orElse("Cinematic manga cover, dramatic lighting");
            Integer width = Optional.ofNullable((Integer) body.get("width")).orElse(768);
            Integer height = Optional.ofNullable((Integer) body.get("height")).orElse(1024);
            Double scale = Optional.ofNullable((Double) body.get("scale")).orElse(2.5);
            Integer seed = Optional.ofNullable((Integer) body.get("seed")).orElse(-1);
            Optional<String> volc = volcengineImageService.generateCover(prompt, width, height, scale, seed);
            if (volc.isPresent()) {
                imageUrl = volc.get();
                usedArk = true;
            } else {
                Map<String, Object> err = new HashMap<>();
                err.put("error", "生成失败");
                err.put("source", "error");
                return err;
            }
        } else if ("character".equalsIgnoreCase(type)) {
            String name = Optional.ofNullable((String) body.get("name")).orElse("角色");
            String description = Optional.ofNullable((String) body.get("description")).orElse("");
            String genre = Optional.ofNullable((String) body.get("genre")).orElse("通用");
            String style = Optional.ofNullable((String) body.get("style")).orElse("动漫风格");
            String prompt = Optional.ofNullable((String) body.get("prompt")).orElse(
                    "创建一张" + style + "的角色立绘。角色名称：" + name + "。角色描述：" + description + "。故事类型：" + genre + "。要求：角色符合描述，不要包含任何文字。"
            );
            Optional<String> volc = volcengineImageService.generateCover(prompt, null, null, null, null);
            if (volc.isPresent()) {
                imageUrl = volc.get();
                usedArk = true;
            } else {
                Map<String, Object> err = new HashMap<>();
                err.put("error", "生成失败");
                err.put("source", "error");
                return err;
            }
        } else if ("scene".equalsIgnoreCase(type)) {
            String base = Optional.ofNullable((String) body.get("prompt")).orElse("Storyboard scene, cinematic lighting");
            String prompt = base + "，16:9 横屏构图，widescreen cinematic framing，landscape aspect ratio，禁止竖构图";
            List<String> images = new ArrayList<>();
            Object imgs = body.get("images");
            if (imgs instanceof List) {
                for (Object it : (List<?>) imgs) {
                    if (it != null) {
                        String val = it.toString().trim();
                        if (!val.isEmpty()) {
                            images.add(val);
                        }
                    }
                }
            }
            Optional<String> volc = volcengineImageService.generateWithImages(prompt, images.isEmpty() ? null : images);
            if (volc.isPresent()) {
                imageUrl = volc.get();
                usedArk = true;
            } else {
                Map<String, Object> err = new HashMap<>();
                err.put("error", "生成失败");
                err.put("source", "error");
                return err;
            }
        } else {
            Map<String, Object> err = new HashMap<>();
            err.put("error", "生成失败");
            err.put("source", "error");
            return err;
        }
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            String rel = fileStorageService.saveFromUrl(imageUrl, "images", null);
            if (rel != null) {
                if (publicBaseUrl != null && !publicBaseUrl.trim().isEmpty()) {
                    String base = publicBaseUrl.endsWith("/") ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1) : publicBaseUrl;
                    imageUrl = base + rel;
                } else {
                    imageUrl = ServletUriComponentsBuilder.fromCurrentContextPath().path(rel).toUriString();
                }
            }
        }
        Map<String, Object> res = new HashMap<>();
        res.put("image", imageUrl);
        res.put("source", usedArk ? "ark" : "mock");
        return res;
    }

    @PostMapping(value = "/video/generate", consumes = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> generateVideo(@RequestBody Map<String, Object> body) {
        String prompt = Optional.ofNullable((String) body.get("prompt")).orElse("");
        String imageUrl = Optional.ofNullable((String) body.get("imageUrl")).orElse("");
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            String lower = imageUrl.toLowerCase(Locale.ROOT).trim();
            boolean looksLocal = lower.contains("localhost") || lower.contains("127.0.0.1") || lower.contains("::1") || lower.startsWith("/upload/");
            if (looksLocal) {
                if (publicBaseUrl != null && !publicBaseUrl.trim().isEmpty()) {
                    int idx = imageUrl.indexOf("/upload/");
                    if (idx >= 0) {
                        String rel = imageUrl.substring(idx);
                        String base = publicBaseUrl.endsWith("/") ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1) : publicBaseUrl;
                        imageUrl = base + rel;
                    }
                } else {
                    Map<String, Object> err = new HashMap<>();
                    err.put("error", "imageUrl 非公网可访问，请配置 aicomic.publicBaseUrl 或提供公网 URL");
                    err.put("source", "error");
                    return err;
                }
            }
        } else {
            imageUrl = null;
        }
        Map<String, Object> res = volcengineVideoService.createImageToVideoTask(prompt, imageUrl);
        Object urlObj = res.get("videoUrl");
        if (urlObj != null) {
            String url = urlObj.toString();
            if (!url.trim().isEmpty()) {
                String rel = fileStorageService.saveFromUrl(url, "videos", "mp4");
                if (rel != null) {
                    if (publicBaseUrl != null && !publicBaseUrl.trim().isEmpty()) {
                        String base = publicBaseUrl.endsWith("/") ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1) : publicBaseUrl;
                        res.put("videoUrl", base + rel);
                    } else {
                        res.put("videoUrl", ServletUriComponentsBuilder.fromCurrentContextPath().path(rel).toUriString());
                    }
                }
            }
        }
        res.put("source", "ark");
        return res;
    }

    @GetMapping("/video/tasks/{taskId}")
    public Map<String, Object> getVideoTask(@PathVariable String taskId) {
        Map<String, Object> res = volcengineVideoService.getTask(taskId);
        Object urlObj = res.get("videoUrl");
        if (urlObj != null) {
            String url = urlObj.toString();
            if (!url.trim().isEmpty()) {
                String rel = fileStorageService.saveFromUrl(url, "videos", "mp4");
                if (rel != null) {
                    if (publicBaseUrl != null && !publicBaseUrl.trim().isEmpty()) {
                        String base = publicBaseUrl.endsWith("/") ? publicBaseUrl.substring(0, publicBaseUrl.length() - 1) : publicBaseUrl;
                        res.put("videoUrl", base + rel);
                    } else {
                        res.put("videoUrl", ServletUriComponentsBuilder.fromCurrentContextPath().path(rel).toUriString());
                    }
                }
            }
        }
        res.put("source", "ark");
        return res;
    }

    private Map<String, Object> charItem(String name, String description) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", name);
        m.put("description", description);
        return m;
    }

    private List<Map<String, Object>> fallbackScenes(String story, String genre) {
        List<Map<String, Object>> scenes = new ArrayList<>();
        if (story == null) story = "";
        String normalized = story.replace("！", "。").replace("？", "。").replace("\n", "。");
        String[] parts = normalized.split("。");
        List<String> sentences = new ArrayList<>();
        for (String p : parts) {
            String t = p.trim();
            if (!t.isEmpty()) {
                sentences.add(t);
            }
        }
        if (sentences.isEmpty()) {
            sentences.add("故事开端，主角登场");
            sentences.add("矛盾出现，故事推进");
            sentences.add("高潮冲突，情绪爆发");
            sentences.add("尾声收束，故事结束");
        }
        int index = 0;
        while (index < sentences.size() && scenes.size() < 10) {
            StringBuilder desc = new StringBuilder();
            for (int i = 0; i < 2 && index < sentences.size(); i++) {
                if (desc.length() > 0) desc.append("。");
                desc.append(sentences.get(index));
                index++;
            }
            String description = desc.toString();
            Map<String, Object> item = new HashMap<>();
            item.put("description", description);
            item.put("imagePrompt", "Storyboard scene, " + genre + " style, " + description);
            item.put("videoPrompt", "Camera movement for " + genre + " scene, " + description);
            item.put("characters", Collections.emptyList());
            scenes.add(item);
        }
        return scenes;
    }
}
