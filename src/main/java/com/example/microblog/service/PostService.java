package com.example.microblog.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.microblog.config.MinioProperties;
import com.example.microblog.entity.Post;
import com.example.microblog.entity.PostImage;
import com.example.microblog.exception.BusinessException;
import com.example.microblog.mapper.PostMapper;
import com.example.microblog.vo.PostImageVO;
import com.example.microblog.vo.PostVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class PostService {

    private static final Logger log = LoggerFactory.getLogger(PostService.class);
    private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final PostMapper postMapper;
    private final PostImageService postImageService;
    private final MinioService minioService;
    private final MinioProperties minioProperties;

    public PostService(PostMapper postMapper, PostImageService postImageService, MinioService minioService,
                       MinioProperties minioProperties) {
        this.postMapper = postMapper;
        this.postImageService = postImageService;
        this.minioService = minioService;
        this.minioProperties = minioProperties;
    }

    private static String trimContent(String content) {
        if (content == null) return null;
        String s = content.strip();
        // Remove leading/trailing <br> tags and empty block elements
        s = s.replaceAll("^(?:<\\w+[^>]*>\\s*(?:<br\\s*/?>)?\\s*</\\w+>|\\s*<br\\s*/?>\\s*)+", "");
        s = s.replaceAll("(?:<\\w+[^>]*>\\s*(?:<br\\s*/?>)?\\s*</\\w+>|\\s*<br\\s*/?>\\s*)+$", "");
        return s.strip();
    }

    public Page<PostVO> searchPosts(String keyword, LocalDateTime startTime, LocalDateTime endTime, int page, int size) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(Post::getContent, keyword);
        }
        if (startTime != null) {
            wrapper.ge(Post::getCreatedAt, startTime);
        }
        if (endTime != null) {
            wrapper.le(Post::getCreatedAt, endTime);
        }
        wrapper.orderByDesc(Post::getCreatedAt);

        Page<Post> postPage = new Page<>(page, size);
        postMapper.selectPage(postPage, wrapper);

        Page<PostVO> voPage = new Page<>(page, size, postPage.getTotal());
        List<PostVO> voList = new ArrayList<>();
        for (Post post : postPage.getRecords()) {
            voList.add(toVO(post));
        }
        voPage.setRecords(voList);
        return voPage;
    }

    public PostVO getPostDetail(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(404, "记录不存在");
        }
        return toVO(post);
    }

    @Transactional
    public PostVO createPost(String content, List<MultipartFile> images) {
        Post post = new Post();
        post.setContent(trimContent(content));
        postMapper.insert(post);

        if (images != null && !images.isEmpty()) {
            saveImages(post.getId(), images, 0);
        }

        return getPostDetail(post.getId());
    }

    @Transactional
    public PostVO updatePost(Long id, String content, List<MultipartFile> newImages) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(404, "记录不存在");
        }
        post.setContent(trimContent(content));
        postMapper.updateById(post);

        if (newImages != null && !newImages.isEmpty()) {
            int maxSort = postImageService.getMaxSortOrder(id);
            saveImages(id, newImages, maxSort + 1);
        }

        return getPostDetail(id);
    }

    @Transactional
    public void deleteAllPosts() {
        List<Post> allPosts = postMapper.selectList(null);
        for (Post post : allPosts) {
            List<PostImage> images = postImageService.getImagesByPostId(post.getId());
            for (PostImage image : images) {
                minioService.delete(image.getObjectName());
                if (image.getThumbObjectName() != null) {
                    minioService.delete(image.getThumbObjectName());
                }
            }
        }
        postImageService.deleteAll();
        postMapper.delete(null);
    }

    @Transactional
    public void deletePost(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(404, "记录不存在");
        }

        List<PostImage> images = postImageService.getImagesByPostId(id);
        for (PostImage image : images) {
            minioService.delete(image.getObjectName());
            if (image.getThumbObjectName() != null) {
                minioService.delete(image.getThumbObjectName());
            }
        }
        postImageService.deleteByPostId(id);

        postMapper.deleteById(id);
    }

    public void deleteImage(Long postId, Long imageId) {
        PostImage image = postImageService.getImageById(imageId);
        if (image == null || !image.getPostId().equals(postId)) {
            throw new BusinessException(400, "图片不存在或不属于该记录");
        }
        postImageService.deleteImage(postId, imageId);
        minioService.delete(image.getObjectName());
        if (image.getThumbObjectName() != null) {
            minioService.delete(image.getThumbObjectName());
        }
    }

    private void saveImages(Long postId, List<MultipartFile> images, int startOrder) {
        int order = startOrder;
        for (MultipartFile file : images) {
            if (file.isEmpty()) {
                continue;
            }
            String objectName = MinioService.generateObjectName(file.getOriginalFilename());
            String thumbObjectName = minioService.uploadWithThumbnail(file, objectName);

            PostImage postImage = new PostImage();
            postImage.setPostId(postId);
            postImage.setBucketName(minioProperties.getBucketName());
            postImage.setObjectName(objectName);
            postImage.setThumbObjectName(thumbObjectName);
            postImage.setOriginalName(file.getOriginalFilename());
            postImage.setContentType(file.getContentType());
            postImage.setFileSize(file.getSize());
            postImage.setSortOrder(order);
            postImageService.save(postImage);
            order++;
        }
    }

    private PostVO toVO(Post post) {
        PostVO vo = new PostVO();
        vo.setId(post.getId());
        vo.setContent(post.getContent());
        vo.setCreatedAt(post.getCreatedAt() != null ? post.getCreatedAt().format(ISO_FORMAT) : null);
        vo.setUpdatedAt(post.getUpdatedAt() != null ? post.getUpdatedAt().format(ISO_FORMAT) : null);

        List<PostImage> images = postImageService.getImagesByPostId(post.getId());
        List<PostImageVO> imageVOs = new ArrayList<>();
        for (PostImage img : images) {
            PostImageVO imgVO = new PostImageVO();
            imgVO.setId(img.getId());
            imgVO.setUrl("/images/" + img.getId());
            imgVO.setThumbnailUrl(img.getThumbObjectName() != null ? "/images/" + img.getId() + "/thumb" : "/images/" + img.getId());
            imgVO.setOriginalName(img.getOriginalName());
            imgVO.setContentType(img.getContentType());
            imgVO.setFileSize(img.getFileSize());
            imgVO.setSortOrder(img.getSortOrder());
            imageVOs.add(imgVO);
        }
        vo.setImages(imageVOs);
        return vo;
    }
}
