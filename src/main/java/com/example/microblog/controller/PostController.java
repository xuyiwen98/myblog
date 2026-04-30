package com.example.microblog.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.microblog.form.PostCreateForm;
import com.example.microblog.form.PostSearchForm;
import com.example.microblog.form.PostUpdateForm;
import com.example.microblog.service.PostService;
import com.example.microblog.vo.PostVO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String keyword,
                        @RequestParam(required = false) LocalDateTime startTime,
                        @RequestParam(required = false) LocalDateTime endTime,
                        @RequestParam(defaultValue = "1") int page,
                        Model model) {
        Page<PostVO> postPage = postService.searchPosts(keyword, startTime, endTime, page, 10);

        PostSearchForm searchForm = new PostSearchForm();
        searchForm.setKeyword(keyword);
        searchForm.setStartTime(startTime);
        searchForm.setEndTime(endTime);

        model.addAttribute("posts", postPage.getRecords());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", postPage.getPages() > 0 ? postPage.getPages() : 1);
        model.addAttribute("searchForm", searchForm);
        model.addAttribute("createForm", new PostCreateForm());
        return "index";
    }

    @GetMapping("/posts/new")
    public String newPage(Model model) {
        model.addAttribute("createForm", new PostCreateForm());
        return "new";
    }

    @PostMapping("/posts")
    public String create(@ModelAttribute PostCreateForm form, RedirectAttributes ra) {
        try {
            postService.createPost(form.getContent(), form.getImages());
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @GetMapping("/posts/{id}")
    public String detail(@PathVariable Long id, Model model) {
        PostVO post = postService.getPostDetail(id);
        model.addAttribute("post", post);
        return "detail";
    }

    @GetMapping("/posts/{id}/edit")
    public String editPage(@PathVariable Long id, Model model) {
        PostVO post = postService.getPostDetail(id);
        model.addAttribute("post", post);
        model.addAttribute("updateForm", new PostUpdateForm());
        return "edit";
    }

    @PostMapping("/posts/{id}")
    public String update(@PathVariable Long id, @ModelAttribute PostUpdateForm form, RedirectAttributes ra) {
        try {
            postService.updatePost(id, form.getContent(), form.getImages());
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/posts/" + id + "/edit";
        }
        return "redirect:/posts/" + id;
    }

    @PostMapping("/posts/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            postService.deletePost(id);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/posts/{postId}/images/{imageId}/delete")
    public String deleteImage(@PathVariable Long postId, @PathVariable Long imageId, RedirectAttributes ra) {
        try {
            postService.deleteImage(postId, imageId);
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/posts/" + postId + "/edit";
    }
}
