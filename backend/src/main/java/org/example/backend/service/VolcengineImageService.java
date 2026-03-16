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
public class VolcengineImageService {

    private static final Logger log = LoggerFactory.getLogger(VolcengineImageService.class);

    @Value("${aicomic.volc.ark.endpoint:https://ark.cn-beijing.volces.com/api/v3/images/generations}")
    private String arkEndpoint;
    @Value("${aicomic.volc.ark.token:20f620f8-bbb6-4581-9db3-51b92d80b3d5}")
    private String arkToken;
    @Value("${aicomic.volc.ark.model:doubao-seedream-4-5-251128}")
    private String arkModel;
    @Value("${aicomic.volc.ark.size:2K}")
    private String arkSize;
    @Value("${aicomic.volc.ark.watermark:true}")
    private Boolean arkWatermark;

    private final ObjectMapper mapper = new ObjectMapper();

    public Optional<String> generateCover(String prompt, Integer width, Integer height, Double scale, Integer seed) {
        if (arkToken == null || arkToken.trim().isEmpty()) {
            log.warn("Ark token not configured. Using fallback image.");
            return Optional.empty();
        }
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", arkModel);
            body.put("prompt", prompt);
            body.put("sequential_image_generation", "disabled");
            body.put("response_format", "url");
            body.put("size", arkSize);
            body.put("stream", false);
            body.put("watermark", arkWatermark != null ? arkWatermark : Boolean.TRUE);

            String bodyJson = mapper.writeValueAsString(body);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(arkToken);
            HttpEntity<String> entity = new HttpEntity<>(bodyJson, headers);
            RestTemplate rest = createRestTemplate();
            String resp = rest.postForObject(arkEndpoint, entity, String.class);
            if (resp == null || resp.trim().isEmpty()) {
                log.warn("Ark image generation empty response");
                return Optional.empty();
            }
            JsonNode json = mapper.readTree(resp);
            JsonNode data = json.path("data");
            if (data.isArray() && data.size() > 0) {
                String url = data.get(0).path("url").asText();
                if (url == null || url.isEmpty()) {
                    url = data.get(0).path("image_url").asText();
                }
                if (url != null && !url.isEmpty()) {
                    return Optional.of(url);
                }
            }
            JsonNode error = json.path("error");
            if (!error.isMissingNode() && error.isObject()) {
                log.warn("Ark image generation error: {}", error.toString());
            } else {
                log.warn("Ark image generation no url: {}", json.toString());
            }
            return Optional.empty();
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            if (e.getStatusCode().value() == 401) {
                log.warn("Ark token invalid or missing.");
                return Optional.empty();
            }
            log.error("Ark image generation failed: {}", e.getMessage());
            return Optional.empty();
        } catch (Exception e) {
            log.error("Ark image generation failed: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<String> generateWithImages(String prompt, List<String> images) {
        if (arkToken == null || arkToken.trim().isEmpty()) {
            log.warn("Ark token not configured. Using fallback image.");
            return Optional.empty();
        }
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", arkModel);
            body.put("prompt", prompt);
            body.put("sequential_image_generation", (images != null && !images.isEmpty()) ? "auto" : "disabled");
            body.put("response_format", "url");
            body.put("size", arkSize);
            body.put("stream", false);
            body.put("watermark", arkWatermark != null ? arkWatermark : Boolean.TRUE);
            if (images != null && !images.isEmpty()) {
                body.put("image", images);
            }

            String bodyJson = mapper.writeValueAsString(body);
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(arkToken);
            HttpEntity<String> entity = new HttpEntity<>(bodyJson, headers);
            RestTemplate rest = createRestTemplate();
            String resp = rest.postForObject(arkEndpoint, entity, String.class);
            if (resp == null || resp.trim().isEmpty()) {
                log.warn("Ark image generation empty response");
                return Optional.empty();
            }
            JsonNode json = mapper.readTree(resp);
            JsonNode data = json.path("data");
            if (data.isArray() && data.size() > 0) {
                String url = data.get(0).path("url").asText();
                if (url == null || url.isEmpty()) {
                    url = data.get(0).path("image_url").asText();
                }
                if (url != null && !url.isEmpty()) {
                    return Optional.of(url);
                }
            }
            JsonNode error = json.path("error");
            if (!error.isMissingNode() && error.isObject()) {
                log.warn("Ark image generation error: {}", error.toString());
            } else {
                log.warn("Ark image generation no url: {}", json.toString());
            }
            return Optional.empty();
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            if (e.getStatusCode().value() == 401) {
                log.warn("Ark token invalid or missing.");
                return Optional.empty();
            }
            log.error("Ark image generation failed: {}", e.getMessage());
            return Optional.empty();
        } catch (Exception e) {
            log.error("Ark image generation failed: {}", e.getMessage());
            return Optional.empty();
        }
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
        factory.setReadTimeout(120000);
        return new RestTemplate(factory);
    }

}
