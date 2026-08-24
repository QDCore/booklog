package com.booklog.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.booklog.dto.CommentCreateRequest;
import com.booklog.dto.CommentResponse;
import com.booklog.entity.Comment;
import com.booklog.service.CommentService;

import jakarta.validation.Valid;

@RestController
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/api/posts/{postId}/comments")
    public CommentResponse createComment(
            @PathVariable Long postId,
            @AuthenticationPrincipal String email,
            @Valid @RequestBody CommentCreateRequest request) {
        Comment comment = commentService.createComment(postId, email, request.getContent());
        return CommentResponse.from(comment);
    }

    @GetMapping("/api/posts/{postId}/comments")
    public List<CommentResponse> getComments(@PathVariable Long postId) {
        return commentService.getComments(postId).stream()
                .map(CommentResponse::from)
                .toList();
    }

    @DeleteMapping("/api/comments/{id}")
    public void deleteComment(
            @PathVariable Long id,
            @AuthenticationPrincipal String email) {
        commentService.deleteComment(id, email);
    }
}
