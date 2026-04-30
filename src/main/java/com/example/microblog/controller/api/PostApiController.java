package com.example.microblog.controller.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.microblog.dto.ApiResponse;
import com.example.microblog.service.PostService;
import com.example.microblog.vo.PostVO;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class PostApiController {

    private final PostService postService;

    public PostApiController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/posts")
    public ApiResponse<Map<String, Object>> list(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) LocalDateTime startTime,
                                                 @RequestParam(required = false) LocalDateTime endTime,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        Page<PostVO> postPage = postService.searchPosts(keyword, startTime, endTime, page, size);
        Map<String, Object> data = new HashMap<>();
        data.put("records", postPage.getRecords());
        data.put("total", postPage.getTotal());
        data.put("page", postPage.getCurrent());
        data.put("size", postPage.getSize());
        data.put("totalPages", postPage.getPages());
        return ApiResponse.ok(data);
    }

    @GetMapping("/posts/{id}")
    public ApiResponse<PostVO> detail(@PathVariable Long id) {
        PostVO post = postService.getPostDetail(id);
        return ApiResponse.ok(post);
    }

    @PostMapping("/posts")
    public ApiResponse<PostVO> create(@RequestParam String content,
                                      @RequestParam(required = false) List<MultipartFile> images) {
        PostVO post = postService.createPost(content, images);
        return ApiResponse.ok(post);
    }

    @PutMapping("/posts/{id}")
    public ApiResponse<PostVO> update(@PathVariable Long id,
                                      @RequestParam String content,
                                      @RequestParam(required = false) List<MultipartFile> images) {
        PostVO post = postService.updatePost(id, content, images);
        return ApiResponse.ok(post);
    }

    @DeleteMapping("/posts/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        postService.deletePost(id);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/posts/{postId}/images/{imageId}")
    public ApiResponse<Void> deleteImage(@PathVariable Long postId, @PathVariable Long imageId) {
        postService.deleteImage(postId, imageId);
        return ApiResponse.ok(null);
    }

//    /**
//     * 危险操作：删除所有博文及图片（清空数据库 + MinIO）
//     * 取消注释即可启用
//     */
//    @DeleteMapping("/posts/all")
//    public ApiResponse<Void> deleteAll() {
//        postService.deleteAllPosts();
//        return ApiResponse.ok("所有博文已删除", null);
//    }
}
