package com.example.microblog.vo;

import java.util.List;

public class PostVO {

    private Long id;
    private String content;
    private String createdAt;
    private String updatedAt;
    private List<PostImageVO> images;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<PostImageVO> getImages() {
        return images;
    }

    public void setImages(List<PostImageVO> images) {
        this.images = images;
    }
}
