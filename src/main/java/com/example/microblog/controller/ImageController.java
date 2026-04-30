package com.example.microblog.controller;

import com.example.microblog.entity.PostImage;
import com.example.microblog.service.MinioService;
import com.example.microblog.service.PostImageService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.io.InputStream;
import java.io.OutputStream;

@Controller
public class ImageController {

    private final PostImageService postImageService;
    private final MinioService minioService;

    public ImageController(PostImageService postImageService, MinioService minioService) {
        this.postImageService = postImageService;
        this.minioService = minioService;
    }

    @GetMapping("/images/{imageId}")
    public void getImage(@PathVariable Long imageId, HttpServletResponse response) {
        try {
            PostImage image = postImageService.getImageById(imageId);
            if (image == null) {
                response.setStatus(404);
                return;
            }

            response.setContentType(image.getContentType() != null ? image.getContentType() : "application/octet-stream");
            if (image.getFileSize() != null) {
                response.setContentLengthLong(image.getFileSize());
            }

            streamObject(image.getObjectName(), response);
        } catch (Exception e) {
            try {
                response.sendError(500, "图片加载失败");
            } catch (Exception ignored) {
            }
        }
    }

    @GetMapping("/images/{imageId}/thumb")
    public void getThumbnail(@PathVariable Long imageId, HttpServletResponse response) {
        try {
            PostImage image = postImageService.getImageById(imageId);
            if (image == null) {
                response.setStatus(404);
                return;
            }

            String objectName = image.getThumbObjectName();
            if (objectName == null) {
                // No thumbnail, serve original
                response.sendRedirect("/images/" + imageId);
                return;
            }

            response.setContentType("image/jpeg");

            try (InputStream in = minioService.getObject(objectName);
                 OutputStream out = response.getOutputStream()) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) {
                    out.write(buf, 0, n);
                }
            }
        } catch (Exception e) {
            try {
                response.sendError(500, "缩略图加载失败");
            } catch (Exception ignored) {
            }
        }
    }

    private void streamObject(String objectName, HttpServletResponse response) throws Exception {
        try (InputStream in = minioService.getObject(objectName);
             OutputStream out = response.getOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
        }
    }
}
