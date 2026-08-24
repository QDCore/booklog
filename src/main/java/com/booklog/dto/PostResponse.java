package com.booklog.dto;

import java.time.LocalDateTime;

import com.booklog.entity.Post;

public record PostResponse(
        Long id,
        String bookTitle,
        String author,
        String content,
        String writerNickname,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getBookTitle(),
                post.getAuthor(),
                post.getContent(),
                post.getMember().getNickname(),
                post.getCreatedAt(),
                post.getUpdatedAt());
    }
}
