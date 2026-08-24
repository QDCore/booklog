package com.booklog.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.booklog.dto.PostCreateRequest;
import com.booklog.dto.PostResponse;
import com.booklog.dto.PostUpdateRequest;
import com.booklog.entity.Post;
import com.booklog.service.PostService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public PostResponse createPost(
            @AuthenticationPrincipal String email,
            @Valid @RequestBody PostCreateRequest request) {
        Post post = postService.createPost(
                email,
                request.getBookTitle(),
                request.getAuthor(),
                request.getContent());
        return PostResponse.from(post);
    }

    @GetMapping
    public List<PostResponse> getPosts() {
        return postService.getPosts().stream()
                .map(PostResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public PostResponse getPost(@PathVariable Long id) {
        return PostResponse.from(postService.getPost(id));
    }

    @PutMapping("/{id}")
    public PostResponse updatePost(
            @PathVariable Long id,
            @AuthenticationPrincipal String email,
            @Valid @RequestBody PostUpdateRequest request) {
        Post post = postService.updatePost(
                id,
                email,
                request.getBookTitle(),
                request.getAuthor(),
                request.getContent());
        return PostResponse.from(post);
    }

    @DeleteMapping("/{id}")
    public void deletePost(
            @PathVariable Long id,
            @AuthenticationPrincipal String email) {
        postService.deletePost(id, email);
    }
}
