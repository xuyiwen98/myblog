package com.example.microblog.service;

import com.example.microblog.config.MinioProperties;
import com.example.microblog.exception.BusinessException;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
public class MinioService {

    private static final Logger log = LoggerFactory.getLogger(MinioService.class);
    private static final long THUMB_THRESHOLD = 1_000_000; // 1MB
    private static final int THUMB_MAX_SIZE = 300;

    private final MinioClient minioClient;
    private final MinioProperties minioProperties;

    public MinioService(MinioClient minioClient, MinioProperties minioProperties) {
        this.minioClient = minioClient;
        this.minioProperties = minioProperties;
    }

    public static String generateObjectName(String originalFilename) {
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        return "posts/" + datePath + "/" + UUID.randomUUID().toString() + ext;
    }

    public String upload(MultipartFile file) {
        try {
            String objectName = generateObjectName(file.getOriginalFilename());

            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .object(objectName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            return objectName;
        } catch (Exception e) {
            log.error("MinIO upload failed", e);
            throw new BusinessException(500, "图片上传失败");
        }
    }

    /**
     * Upload original image. If the file is larger than 1MB, also generate and upload a thumbnail.
     * Returns the thumbnail object name (null if no thumbnail was generated).
     */
    public String uploadWithThumbnail(MultipartFile file, String objectName) {
        try {
            // Upload original
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .object(objectName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());

            // Generate and upload thumbnail for large images
            if (file.getSize() > THUMB_THRESHOLD) {
                byte[] thumbBytes = generateThumbnail(file.getBytes());
                if (thumbBytes != null) {
                    String thumbObjectName = objectName + "_thumb";
                    minioClient.putObject(PutObjectArgs.builder()
                            .bucket(minioProperties.getBucketName())
                            .object(thumbObjectName)
                            .stream(new ByteArrayInputStream(thumbBytes), thumbBytes.length, -1)
                            .contentType("image/jpeg")
                            .build());
                    return thumbObjectName;
                }
            }
            return null;
        } catch (Exception e) {
            log.error("MinIO upload failed", e);
            throw new BusinessException(500, "图片上传失败");
        }
    }

    public InputStream getObject(String objectName) {
        try {
            return minioClient.getObject(GetObjectArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .object(objectName)
                    .build());
        } catch (Exception e) {
            log.error("MinIO getObject failed: {}", objectName, e);
            throw new BusinessException(500, "图片读取失败");
        }
    }

    public void delete(String objectName) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .object(objectName)
                    .build());
        } catch (Exception e) {
            log.warn("MinIO delete failed, object will be orphaned: {}", objectName, e);
        }
    }

    private byte[] generateThumbnail(byte[] imageBytes) {
        try {
            BufferedImage original = ImageIO.read(new ByteArrayInputStream(imageBytes));
            if (original == null) return null;

            int width = original.getWidth();
            int height = original.getHeight();

            if (width <= THUMB_MAX_SIZE && height <= THUMB_MAX_SIZE) return null;

            if (width > height) {
                height = height * THUMB_MAX_SIZE / width;
                width = THUMB_MAX_SIZE;
            } else {
                width = width * THUMB_MAX_SIZE / height;
                height = THUMB_MAX_SIZE;
            }

            BufferedImage thumb = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = thumb.createGraphics();
            g.drawImage(original, 0, 0, width, height, null);
            g.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(thumb, "jpeg", baos);
            return baos.toByteArray();
        } catch (Exception e) {
            log.warn("Failed to generate thumbnail", e);
            return null;
        }
    }
}
