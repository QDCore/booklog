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

/**
 * 댓글 API의 입구.
 * 주소가 두 종류(글에 속한 댓글 / 개별 댓글)라 클래스 공통 prefix 없이 메서드마다 전체 주소를 적었다.
 */
@RestController
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    /** 댓글 작성: POST /api/posts/{postId}/comments (로그인 필수) */
    @PostMapping("/api/posts/{postId}/comments")
    public CommentResponse createComment(
            @PathVariable Long postId,                        // 어느 글에 다는 댓글인지
            @AuthenticationPrincipal String email,            // 작성자(현재 사용자)
            @Valid @RequestBody CommentCreateRequest request) {
        Comment comment = commentService.createComment(postId, email, request.getContent());
        return CommentResponse.from(comment);
    }

    /** 댓글 목록: GET /api/posts/{postId}/comments (공개) */
    @GetMapping("/api/posts/{postId}/comments")
    public List<CommentResponse> getComments(@PathVariable Long postId) {
        return commentService.getComments(postId).stream()
                .map(CommentResponse::from)
                .toList();
    }

    /** 댓글 삭제: DELETE /api/comments/{id} (로그인 + 본인만) */
    @DeleteMapping("/api/comments/{id}")
    public void deleteComment(
            @PathVariable Long id,
            @AuthenticationPrincipal String email) {
        commentService.deleteComment(id, email);
    }
}
