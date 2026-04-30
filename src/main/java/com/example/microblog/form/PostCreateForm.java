package com.example.microblog.form;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class PostCreateForm {

    private String content;
    private List<MultipartFile> images;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<MultipartFile> getImages() {
        return images;
    }

    public void setImages(List<MultipartFile> images) {
        this.images = images;
    }
}
