package org.example.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.UUID;

@Service
public class FileStorageService {
    @Value("${aicomic.upload.dir:upload}")
    private String uploadDir;

    private Path baseDir;

    @PostConstruct
    public void init() {
        baseDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(baseDir);
        } catch (Exception ignored) {}
    }

    public String saveFromUrl(String sourceUrl, String subDir, String preferredExt) {
        try {
            String ext = resolveExt(sourceUrl, preferredExt);
            String filename = System.currentTimeMillis() + "-" + UUID.randomUUID().toString().replace("-", "") + "." + ext;
            Path targetDir = baseDir.resolve(subDir).normalize();
            Files.createDirectories(targetDir);
            Path target = targetDir.resolve(filename);
            try (InputStream in = new URL(sourceUrl).openStream()) {
                Files.copy(in, target);
            }
            String rel = "/upload/" + subDir + "/" + filename;
            return rel;
        } catch (Exception e) {
            return null;
        }
    }

    private String resolveExt(String url, String preferred) {
        if (preferred != null && !preferred.trim().isEmpty()) {
            return cleanExt(preferred);
        }
        String lower = url == null ? "" : url.toLowerCase(Locale.ROOT);
        if (lower.contains(".png")) return "png";
        if (lower.contains(".webp")) return "webp";
        if (lower.contains(".gif")) return "gif";
        if (lower.contains(".jpeg") || lower.contains(".jpg")) return "jpg";
        if (lower.contains(".mp4")) return "mp4";
        if (lower.contains(".mov")) return "mov";
        return "jpg";
    }

    private String cleanExt(String ext) {
        String e = ext.toLowerCase(Locale.ROOT);
        if (e.startsWith(".")) e = e.substring(1);
        return e;
    }
}

