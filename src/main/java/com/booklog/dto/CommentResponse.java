package com.booklog.dto;

import java.time.LocalDateTime;

import com.booklog.entity.Comment;

public record CommentResponse(Long id, String content, Long postId, LocalDateTime createdAt) {

    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getContent(),
                comment.getPost().getId(),
                comment.getCreatedAt());
    }
}
