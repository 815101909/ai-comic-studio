package org.example.backend.controller;

import io.jsonwebtoken.Claims;
import org.example.backend.entity.Image;
import org.example.backend.entity.Project;
import org.example.backend.entity.Scene;
import org.example.backend.entity.Shot;
import org.example.backend.entity.Story;
import org.example.backend.entity.User;
import org.example.backend.entity.Video;
import org.example.backend.repository.*;
import org.example.backend.util.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ObjectMapper mapper = new ObjectMapper();
    private final JwtUtil jwt;
    private final UserRepository users;
    private final ProjectRepository projects;
    private final StoryRepository stories;
    private final CharacterRepository characters;
    private final SceneRepository scenes;
    private final ShotRepository shots;
    private final ImageRepository images;
    private final VideoRepository videos;

    public ProjectController(JwtUtil jwt,
                             UserRepository users,
                             ProjectRepository projects,
                             StoryRepository stories,
                             CharacterRepository characters,
                             SceneRepository scenes,
                             ShotRepository shots,
                             ImageRepository images,
                             VideoRepository videos) {
        this.jwt = jwt;
        this.users = users;
        this.projects = projects;
        this.stories = stories;
        this.characters = characters;
        this.scenes = scenes;
        this.shots = shots;
        this.images = images;
        this.videos = videos;
    }

    private Optional<User> getUserFromToken(String token) {
        if (token == null || token.isEmpty()) {
            return Optional.empty();
        }
        try {
            Claims claims = jwt.parse(token);
            Long uid = ((Number) claims.get("uid")).longValue();
            return users.findById(uid);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @PostMapping
    public ResponseEntity<?> createProject(@CookieValue(name = "token", required = false) String token,
                                           @RequestBody Map<String, Object> body) {
        Optional<User> opt = getUserFromToken(token);
        if (!opt.isPresent()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "未登录"));
        }
        String title = Optional.ofNullable((String) body.get("title")).orElse("未命名项目");
        String description = Optional.ofNullable((String) body.get("description")).orElse("");
        Project p = new Project();
        p.setUserId(opt.get().getId());
        p.setTitle(title);
        p.setDescription(description);
        if (body.get("status") != null) {
            try {
                p.setStatus(Project.Status.valueOf(body.get("status").toString()));
            } catch (Exception ignored) {
            }
        }
        Project saved = projects.save(p);
        Map<String, Object> res = new HashMap<>();
        res.put("id", saved.getId());
        res.put("userId", saved.getUserId());
        res.put("title", saved.getTitle());
        res.put("status", saved.getStatus().name());
        return ResponseEntity.ok(res);
    }

    @GetMapping
    public ResponseEntity<?> listProjects(@CookieValue(name = "token", required = false) String token) {
        Optional<User> opt = getUserFromToken(token);
        if (!opt.isPresent()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "未登录"));
        }
        List<Project> list = projects.findByUserIdOrderByUpdatedAtDesc(opt.get().getId());
        List<Map<String, Object>> result = new ArrayList<>();
        for (Project p : list) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", p.getId());
            m.put("title", p.getTitle());
            m.put("status", p.getStatus().name());
            m.put("updatedAt", p.getUpdatedAt());
            if (p.getCoverImageId() != null) {
                images.findById(p.getCoverImageId()).ifPresent(img -> m.put("coverUrl", img.getUrl()));
            }
            List<Scene> sc = scenes.findByProjectId(p.getId());
            m.put("sceneCount", sc.size());
            result.add(m);
        }
        return ResponseEntity.ok(Collections.singletonMap("projects", result));
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<?> updateProject(@CookieValue(name = "token", required = false) String token,
                                           @PathVariable Long projectId,
                                           @RequestBody Map<String, Object> body) {
        Optional<User> opt = getUserFromToken(token);
        if (!opt.isPresent()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "未登录"));
        }
        Optional<Project> pOpt = projects.findByIdAndUserId(projectId, opt.get().getId());
        if (!pOpt.isPresent()) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "项目不存在"));
        }
        Project p = pOpt.get();
        if (body.get("title") != null) {
            p.setTitle(body.get("title").toString());
        }
        if (body.get("description") != null) {
            p.setDescription(body.get("description").toString());
        }
        if (body.get("status") != null) {
            try {
                p.setStatus(Project.Status.valueOf(body.get("status").toString()));
            } catch (Exception ignored) {
            }
        }
        if (body.get("coverImageId") != null) {
            try {
                p.setCoverImageId(Long.valueOf(body.get("coverImageId").toString()));
            } catch (Exception ignored) {
            }
        }
        projects.save(p);
        return ResponseEntity.ok(Collections.singletonMap("ok", true));
    }

    @PostMapping("/{projectId}/stories")
    public ResponseEntity<?> saveStory(@CookieValue(name = "token", required = false) String token,
                                       @PathVariable Long projectId,
                                       @RequestBody Map<String, Object> body) {
        Optional<User> opt = getUserFromToken(token);
        if (!opt.isPresent()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "未登录"));
        }
        Optional<Project> pOpt = projects.findByIdAndUserId(projectId, opt.get().getId());
        if (!pOpt.isPresent()) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "项目不存在"));
        }
        Story story = new Story();
        story.setProjectId(projectId);
        story.setUserPrompt(Optional.ofNullable((String) body.get("userPrompt")).orElse(""));
        Object expanded = body.get("expandedStory");
        if (expanded != null) {
            String es = expanded.toString();
            try {
                mapper.readTree(es);
                story.setExpandedStory(es);
            } catch (Exception ignore) {
                try {
                    Map<String, Object> wrap = new HashMap<>();
                    wrap.put("text", es);
                    story.setExpandedStory(mapper.writeValueAsString(wrap));
                } catch (Exception e) {
                    story.setExpandedStory("{\"text\":\"\"}");
                }
            }
        }
        if (body.get("tokens") != null) {
            try {
                story.setTokens(Integer.valueOf(body.get("tokens").toString()));
            } catch (Exception ignored) {
            }
        }
        if (body.get("model") != null) {
            story.setModel(body.get("model").toString());
        }
        if (body.get("status") != null) {
            try {
                story.setStatus(Story.Status.valueOf(body.get("status").toString()));
            } catch (Exception ignored) {
            }
        } else {
            story.setStatus(Story.Status.DONE);
        }
        Story saved = stories.save(story);
        Map<String, Object> res = new HashMap<>();
        res.put("id", saved.getId());
        res.put("projectId", saved.getProjectId());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/{projectId}/characters/replace")
    @Transactional
    public ResponseEntity<?> replaceCharacters(@CookieValue(name = "token", required = false) String token,
                                               @PathVariable Long projectId,
                                               @RequestBody Map<String, Object> body) {
        Optional<User> opt = getUserFromToken(token);
        if (!opt.isPresent()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "未登录"));
        }
        Optional<Project> pOpt = projects.findByIdAndUserId(projectId, opt.get().getId());
        if (!pOpt.isPresent()) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "项目不存在"));
        }
        Object listObj = body.get("characters");
        if (!(listObj instanceof List)) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "参数不合法"));
        }
        characters.deleteByProjectId(projectId);
        List<?> list = (List<?>) listObj;
        int count = 0;
        for (Object obj : list) {
            if (!(obj instanceof Map)) continue;
            Map<?, ?> m = (Map<?, ?>) obj;
            String name = Optional.ofNullable(m.get("name")).map(Object::toString).orElse("").trim();
            if (name.isEmpty()) continue;
            org.example.backend.entity.Character c = new org.example.backend.entity.Character();
            c.setProjectId(projectId);
            c.setName(name);
            c.setDescription(Optional.ofNullable(m.get("description")).map(Object::toString).orElse(""));
            c.setPrompt(Optional.ofNullable(m.get("prompt")).map(Object::toString).orElse(""));
            String imageUrl = Optional.ofNullable(m.get("imageUrl")).map(Object::toString).orElse("").trim();
            if (!imageUrl.isEmpty()) {
                Image img = new Image();
                img.setProjectId(projectId);
                img.setShotId(null);
                img.setUrl(imageUrl);
                img.setStatus(Image.Status.DONE);
                Image savedImg = images.save(img);
                c.setRefImageId(savedImg.getId());
            }
            c.setStatus(org.example.backend.entity.Character.Status.DONE);
            characters.save(c);
            count++;
        }
        Map<String, Object> res = new HashMap<>();
        res.put("count", count);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/{projectId}/scenes/replace")
    @Transactional
    public ResponseEntity<?> replaceScenes(@CookieValue(name = "token", required = false) String token,
                                           @PathVariable Long projectId,
                                           @RequestBody Map<String, Object> body) {
        Optional<User> opt = getUserFromToken(token);
        if (!opt.isPresent()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "未登录"));
        }
        Optional<Project> pOpt = projects.findByIdAndUserId(projectId, opt.get().getId());
        if (!pOpt.isPresent()) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "项目不存在"));
        }
        Object listObj = body.get("scenes");
        if (!(listObj instanceof List)) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "参数不合法"));
        }
        List<Scene> existing = scenes.findByProjectId(projectId);
        List<Long> sceneIds = new ArrayList<>();
        for (Scene s : existing) {
            sceneIds.add(s.getId());
        }
        if (!sceneIds.isEmpty()) {
            shots.deleteBySceneIdIn(sceneIds);
        }
        scenes.deleteByProjectId(projectId);
        List<?> list = (List<?>) listObj;
        int sceneCount = 0;
        int shotCount = 0;
        for (Object obj : list) {
            if (!(obj instanceof Map)) continue;
            Map<?, ?> m = (Map<?, ?>) obj;
            Integer seq = null;
            if (m.get("sceneNumber") != null) {
                try { seq = Integer.valueOf(m.get("sceneNumber").toString()); } catch (Exception ignored) {}
            }
            if (seq == null && m.get("seq") != null) {
                try { seq = Integer.valueOf(m.get("seq").toString()); } catch (Exception ignored) {}
            }
            if (seq == null) {
                seq = sceneCount + 1;
            }
            String description = Optional.ofNullable(m.get("description")).map(Object::toString).orElse("");
            String imagePrompt = Optional.ofNullable(m.get("imagePrompt")).map(Object::toString).orElse("");
            String videoPrompt = Optional.ofNullable(m.get("videoPrompt")).map(Object::toString).orElse("");
            Scene scene = new Scene();
            scene.setProjectId(projectId);
            scene.setSeq(seq);
            scene.setSynopsis(description);
            scene.setImagePrompt(imagePrompt);
            scene.setVideoPrompt(videoPrompt);
            scene.setStatus(Scene.Status.READY);
            Scene saved = scenes.save(scene);
            sceneCount++;

            Shot shot = new Shot();
            shot.setSceneId(saved.getId());
            shot.setSeq(1);
            shot.setText(description);
            shot.setStatus(Shot.Status.PENDING);
            shots.save(shot);
            shotCount++;
        }
        Map<String, Object> res = new HashMap<>();
        res.put("scenes", sceneCount);
        res.put("shots", shotCount);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/{projectId}/scenes/media")
    @Transactional
    public ResponseEntity<?> saveSceneMedia(@CookieValue(name = "token", required = false) String token,
                                            @PathVariable Long projectId,
                                            @RequestBody Map<String, Object> body) {
        Optional<User> opt = getUserFromToken(token);
        if (!opt.isPresent()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "未登录"));
        }
        Optional<Project> pOpt = projects.findByIdAndUserId(projectId, opt.get().getId());
        if (!pOpt.isPresent()) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "项目不存在"));
        }
        Object listObj = body.get("scenes");
        if (!(listObj instanceof List)) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "参数不合法"));
        }
        int savedImages = 0;
        int savedVideos = 0;
        for (Object obj : (List<?>) listObj) {
            if (!(obj instanceof Map)) continue;
            Map<?, ?> m = (Map<?, ?>) obj;
            Integer seq = null;
            if (m.get("sceneNumber") != null) {
                try { seq = Integer.valueOf(m.get("sceneNumber").toString()); } catch (Exception ignored) {}
            }
            if (seq == null) continue;
            Optional<Scene> sceneOpt = scenes.findByProjectIdAndSeq(projectId, seq);
            if (!sceneOpt.isPresent()) continue;
            Scene scene = sceneOpt.get();
            Optional<Shot> shotOpt = shots.findFirstBySceneIdOrderBySeqAsc(scene.getId());
            Shot shot = shotOpt.orElseGet(() -> {
                Shot s = new Shot();
                s.setSceneId(scene.getId());
                s.setSeq(1);
                s.setText(scene.getSynopsis());
                s.setStatus(Shot.Status.PENDING);
                return shots.save(s);
            });
            String imageUrl = m.get("imageUrl") != null ? m.get("imageUrl").toString() : "";
            if (!imageUrl.isEmpty()) {
                Image img = new Image();
                img.setProjectId(projectId);
                img.setShotId(shot.getId());
                img.setUrl(imageUrl);
                img.setExpiresAt(java.time.LocalDateTime.now().plusDays(7));
                img.setStatus(Image.Status.DONE);
                Image saved = images.save(img);
                shot.setImageId(saved.getId());
                shot.setStatus(Shot.Status.IMG_DONE);
                savedImages++;
            }
            String videoUrl = m.get("videoUrl") != null ? m.get("videoUrl").toString() : "";
            if (!videoUrl.isEmpty()) {
                Video vid = new Video();
                vid.setProjectId(projectId);
                vid.setShotId(shot.getId());
                vid.setUrl(videoUrl);
                vid.setExpiresAt(java.time.LocalDateTime.now().plusDays(7));
                vid.setStatus(Video.Status.DONE);
                Video saved = videos.save(vid);
                shot.setVideoId(saved.getId());
                shot.setStatus(Shot.Status.VID_DONE);
                savedVideos++;
            }
            shots.save(shot);
        }
        Map<String, Object> res = new HashMap<>();
        res.put("images", savedImages);
        res.put("videos", savedVideos);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/{projectId}/scenes/content")
    @Transactional
    public ResponseEntity<?> saveSceneContent(@CookieValue(name = "token", required = false) String token,
                                              @PathVariable Long projectId,
                                              @RequestBody Map<String, Object> body) {
        Optional<User> opt = getUserFromToken(token);
        if (!opt.isPresent()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "未登录"));
        }
        Optional<Project> pOpt = projects.findByIdAndUserId(projectId, opt.get().getId());
        if (!pOpt.isPresent()) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "项目不存在"));
        }
        Object listObj = body.get("scenes");
        if (!(listObj instanceof List)) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "参数不合法"));
        }
        int updated = 0;
        for (Object obj : (List<?>) listObj) {
            if (!(obj instanceof Map)) continue;
            Map<?, ?> m = (Map<?, ?>) obj;
            Integer seq = null;
            if (m.get("sceneNumber") != null) {
                try { seq = Integer.valueOf(m.get("sceneNumber").toString()); } catch (Exception ignored) {}
            }
            if (seq == null) continue;
            Optional<Scene> sceneOpt = scenes.findByProjectIdAndSeq(projectId, seq);
            if (!sceneOpt.isPresent()) continue;
            Scene scene = sceneOpt.get();
            if (m.get("description") != null) {
                scene.setSynopsis(m.get("description").toString());
            }
            if (m.get("imagePrompt") != null) {
                scene.setImagePrompt(m.get("imagePrompt").toString());
            }
            if (m.get("videoPrompt") != null) {
                scene.setVideoPrompt(m.get("videoPrompt").toString());
            }
            scenes.save(scene);
            Optional<Shot> shotOpt = shots.findFirstBySceneIdOrderBySeqAsc(scene.getId());
            if (shotOpt.isPresent() && m.get("description") != null) {
                Shot shot = shotOpt.get();
                shot.setText(m.get("description").toString());
                shots.save(shot);
            }
            updated++;
        }
        Map<String, Object> res = new HashMap<>();
        res.put("updated", updated);
        return ResponseEntity.ok(res);
    }

    @PostMapping("/{projectId}/cover")
    public ResponseEntity<?> saveCover(@CookieValue(name = "token", required = false) String token,
                                       @PathVariable Long projectId,
                                       @RequestBody Map<String, Object> body) {
        Optional<User> opt = getUserFromToken(token);
        if (!opt.isPresent()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "未登录"));
        }
        Optional<Project> pOpt = projects.findByIdAndUserId(projectId, opt.get().getId());
        if (!pOpt.isPresent()) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "项目不存在"));
        }
        String imageUrl = Optional.ofNullable((String) body.get("imageUrl")).orElse("");
        if (imageUrl.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("error", "imageUrl 为空"));
        }
        Image img = new Image();
        img.setProjectId(projectId);
        img.setShotId(null);
        img.setUrl(imageUrl);
        img.setStatus(Image.Status.DONE);
        Image saved = images.save(img);
        Project p = pOpt.get();
        p.setCoverImageId(saved.getId());
        projects.save(p);
        Map<String, Object> res = new HashMap<>();
        res.put("imageId", saved.getId());
        res.put("ok", true);
        return ResponseEntity.ok(res);
    }
    
    @GetMapping("/{projectId}/scenes")
    public ResponseEntity<?> getScenes(@CookieValue(name = "token", required = false) String token,
                                       @PathVariable Long projectId) {
        Optional<User> opt = getUserFromToken(token);
        if (!opt.isPresent()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "未登录"));
        }
        Optional<Project> pOpt = projects.findByIdAndUserId(projectId, opt.get().getId());
        if (!pOpt.isPresent()) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "项目不存在"));
        }
        List<Scene> sc = scenes.findByProjectId(projectId);
        sc.sort(Comparator.comparing(Scene::getSeq));
        List<Map<String, Object>> list = new ArrayList<>();
        for (Scene s : sc) {
            Map<String, Object> m = new HashMap<>();
            m.put("sceneNumber", s.getSeq());
            m.put("description", Optional.ofNullable(s.getSynopsis()).orElse(""));
            m.put("imagePrompt", Optional.ofNullable(s.getImagePrompt()).orElse(""));
            m.put("videoPrompt", Optional.ofNullable(s.getVideoPrompt()).orElse(""));
            Optional<Shot> shotOpt = shots.findFirstBySceneIdOrderBySeqAsc(s.getId());
            if (shotOpt.isPresent()) {
                Shot sh = shotOpt.get();
                if (sh.getImageId() != null) {
                    images.findById(sh.getImageId()).ifPresent(img -> m.put("imageUrl", img.getUrl()));
                }
                if (sh.getVideoId() != null) {
                    videos.findById(sh.getVideoId()).ifPresent(v -> m.put("videoUrl", v.getUrl()));
                }
            }
            list.add(m);
        }
        Map<String, Object> res = new HashMap<>();
        res.put("scenes", list);
        return ResponseEntity.ok(res);
    }

    @GetMapping("/{projectId}/detail")
    public ResponseEntity<?> getProjectDetail(@CookieValue(name = "token", required = false) String token,
                                              @PathVariable Long projectId) {
        Optional<User> opt = getUserFromToken(token);
        if (!opt.isPresent()) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "未登录"));
        }
        Optional<Project> pOpt = projects.findByIdAndUserId(projectId, opt.get().getId());
        if (!pOpt.isPresent()) {
            return ResponseEntity.status(404).body(Collections.singletonMap("error", "项目不存在"));
        }
        Project p = pOpt.get();
        Map<String, Object> res = new HashMap<>();
        res.put("id", p.getId());
        res.put("title", p.getTitle());
        if (p.getCoverImageId() != null) {
            images.findById(p.getCoverImageId()).ifPresent(img -> res.put("coverUrl", img.getUrl()));
        } else {
            res.put("coverUrl", "");
        }
        String storyText = "";
        stories.findTopByProjectIdOrderByUpdatedAtDesc(projectId).ifPresent(s -> {
            String expanded = Optional.ofNullable(s.getExpandedStory()).orElse("");
            try {
                com.fasterxml.jackson.databind.JsonNode node = mapper.readTree(expanded);
                String t = node.path("text").asText();
                if (t != null && !t.trim().isEmpty()) {
                    res.put("story", t);
                } else {
                    res.put("story", expanded);
                }
            } catch (Exception e) {
                res.put("story", expanded);
            }
        });
        if (!res.containsKey("story")) {
            String desc = Optional.ofNullable(p.getDescription()).orElse("");
            if (desc != null && !desc.trim().isEmpty()) {
                res.put("story", desc);
            } else {
                List<Scene> sc2 = scenes.findByProjectId(projectId);
                sc2.sort(Comparator.comparing(Scene::getSeq));
                StringBuilder sb = new StringBuilder();
                int limit = 8;
                int count = 0;
                for (Scene s : sc2) {
                    String syn = Optional.ofNullable(s.getSynopsis()).orElse("").trim();
                    if (!syn.isEmpty()) {
                        if (sb.length() > 0) sb.append("。");
                        sb.append(syn);
                        count++;
                        if (count >= limit) break;
                    }
                }
                res.put("story", sb.toString());
            }
        }
        List<Map<String, Object>> chars = new ArrayList<>();
        for (org.example.backend.entity.Character c : characters.findByProjectId(projectId)) {
            Map<String, Object> m = new HashMap<>();
            m.put("name", Optional.ofNullable(c.getName()).orElse(""));
            m.put("description", Optional.ofNullable(c.getDescription()).orElse(""));
            if (c.getRefImageId() != null) {
                images.findById(c.getRefImageId()).ifPresent(img -> m.put("imageUrl", img.getUrl()));
            }
            chars.add(m);
        }
        res.put("characters", chars);
        res.put("genre", ""); // 当前未存储体裁，先留空
        return ResponseEntity.ok(res);
    }
}
