package com.example.microblog.service;

import com.example.microblog.entity.PostImage;
import com.example.microblog.exception.BusinessException;
import com.example.microblog.mapper.PostImageMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostImageService {

    private final PostImageMapper postImageMapper;

    public PostImageService(PostImageMapper postImageMapper) {
        this.postImageMapper = postImageMapper;
    }

    public List<PostImage> getImagesByPostId(Long postId) {
        return postImageMapper.selectByPostId(postId);
    }

    public PostImage getImageById(Long imageId) {
        return postImageMapper.selectById(imageId);
    }

    public int getMaxSortOrder(Long postId) {
        return postImageMapper.selectMaxSortOrder(postId);
    }

    public void save(PostImage postImage) {
        postImageMapper.insert(postImage);
    }

    public void deleteImage(Long postId, Long imageId) {
        PostImage image = postImageMapper.selectById(imageId);
        if (image == null || !image.getPostId().equals(postId)) {
            throw new BusinessException(400, "图片不存在或不属于该记录");
        }
        postImageMapper.deleteById(imageId);
    }

    public void deleteByPostId(Long postId) {
        postImageMapper.deleteByPostId(postId);
    }

    public void deleteAll() {
        postImageMapper.deleteAll();
    }
}
