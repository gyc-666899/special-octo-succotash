package com.counselor.controller;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.ObjectMetadata;
import com.counselor.dto.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/upload")
public class UploadController {
    private static final long MAX_IMAGE_SIZE = 10L * 1024 * 1024;
    private static final Map<String, String> SUPPORTED_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp",
            "image/gif", ".gif",
            "image/bmp", ".bmp"
    );
    private static final Map<String, String> SUPPORTED_EXTENSIONS = Map.of(
            ".jpg", ".jpg",
            ".jpeg", ".jpg",
            ".png", ".png",
            ".webp", ".webp",
            ".gif", ".gif",
            ".bmp", ".bmp"
    );

    @Value("${oss.enabled:false}")
    private boolean ossEnabled;
    @Value("${oss.endpoint:}")
    private String ossEndpoint;
    @Value("${oss.accessKeyId:}")
    private String ossAccessKeyId;
    @Value("${oss.accessKeySecret:}")
    private String ossAccessKeySecret;
    @Value("${oss.bucketName:}")
    private String ossBucketName;
    @Value("${oss.publicBaseUrl:}")
    private String ossPublicBaseUrl;
    @Value("${oss.dir:counselor/uploads}")
    private String ossDir;
    @Value("${oss.signedUrlExpireSeconds:604800}")
    private long ossSignedUrlExpireSeconds;

    @PostMapping
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("请选择上传文件");
        }
        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new IllegalArgumentException("图片不能超过 10MB");
        }
        String ext = resolveExtension(file);
        if (ext == null) {
            throw new IllegalArgumentException("仅支持 JPG、PNG、WEBP、GIF、BMP 图片");
        }

        UploadResult saved = ossEnabled ? saveOss(file, ext) : saveLocal(file, ext);
        Map<String, String> data = new HashMap<>();
        data.put("url", saved.url);
        data.put("mode", saved.mode);
        data.put("objectKey", saved.objectKey);
        return Result.ok(data);
    }

    private UploadResult saveOss(MultipartFile file, String ext) throws IOException {
        validateOssConfig();
        String objectKey = buildObjectKey(ext);
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(file.getSize());
        metadata.setContentType(resolveContentType(file, ext));
        metadata.setCacheControl("public, max-age=31536000");

        OSS client = new OSSClientBuilder().build(ossEndpoint, ossAccessKeyId, ossAccessKeySecret);
        try {
            client.putObject(ossBucketName, objectKey, file.getInputStream(), metadata);
            return new UploadResult(publicUrl(client, objectKey), "oss", objectKey);
        } finally {
            client.shutdown();
        }
    }

    private UploadResult saveLocal(MultipartFile file, String ext) throws IOException {
        File dir = Paths.get("uploads").toAbsolutePath().normalize().toFile();
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("创建上传目录失败");
        }
        String name = UUID.randomUUID() + ext;
        Path target = dir.toPath().resolve(name).normalize();
        file.transferTo(target);
        return new UploadResult("/api/upload/local/" + name, "local", name);
    }

    private void validateOssConfig() {
        if (isBlank(ossEndpoint) || isBlank(ossAccessKeyId) || isBlank(ossAccessKeySecret) || isBlank(ossBucketName)) {
            throw new IllegalArgumentException("阿里云 OSS 未配置完整，请设置 OSS_ENDPOINT、OSS_ACCESS_KEY_ID、OSS_ACCESS_KEY_SECRET、OSS_BUCKET_NAME");
        }
    }

    private String buildObjectKey(String ext) {
        String day = LocalDate.now().toString().replace("-", "/");
        String cleanDir = trimSlashes(ossDir);
        return cleanDir + "/" + day + "/" + UUID.randomUUID() + ext;
    }

    private String publicUrl(OSS client, String objectKey) {
        if (!isBlank(ossPublicBaseUrl)) {
            return trimRightSlash(ossPublicBaseUrl) + "/" + objectKey;
        }
        Date expires = Date.from(Instant.now().plusSeconds(Math.max(60, ossSignedUrlExpireSeconds)));
        return client.generatePresignedUrl(ossBucketName, objectKey, expires).toString();
    }

    private String resolveContentType(MultipartFile file, String ext) {
        String contentType = file.getContentType();
        if (!isBlank(contentType)) {
            return contentType;
        }
        if (".jpg".equals(ext)) return "image/jpeg";
        if (".png".equals(ext)) return "image/png";
        if (".webp".equals(ext)) return "image/webp";
        if (".gif".equals(ext)) return "image/gif";
        if (".bmp".equals(ext)) return "image/bmp";
        return "application/octet-stream";
    }

    private String resolveExtension(MultipartFile file) {
        String contentType = file.getContentType() == null ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (SUPPORTED_TYPES.containsKey(contentType)) {
            return SUPPORTED_TYPES.get(contentType);
        }

        String filename = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase(Locale.ROOT);
        int dot = filename.lastIndexOf('.');
        if (dot >= 0) {
            return SUPPORTED_EXTENSIONS.get(filename.substring(dot));
        }
        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String trimSlashes(String value) {
        if (isBlank(value)) {
            return "counselor/uploads";
        }
        return value.replaceAll("^/+", "").replaceAll("/+$", "");
    }

    private String trimRightSlash(String value) {
        return value.replaceAll("/+$", "");
    }

    private static class UploadResult {
        private final String url;
        private final String mode;
        private final String objectKey;

        private UploadResult(String url, String mode, String objectKey) {
            this.url = url;
            this.mode = mode;
            this.objectKey = objectKey;
        }
    }
}
