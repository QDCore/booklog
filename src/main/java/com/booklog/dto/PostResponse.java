package com.booklog.dto;

import java.time.LocalDateTime;

import com.booklog.entity.Post;

/**
 * 게시글 응답 DTO.
 * Post 엔티티를 그대로 응답하면 연결된 Member(비밀번호 포함)까지 노출되므로,
 * 클라이언트에게 보여줄 필드만 골라 담는다. (작성자는 닉네임만 노출)
 *
 * record: 값만 담는 간단한 클래스 (필드/생성자/getter 자동 생성)
 */
public record PostResponse(
        Long id,
        String bookTitle,
        String author,          // 책 저자
        String content,
        String writerNickname,  // 글쓴이 닉네임 (비밀번호·이메일 등은 제외)
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    // 엔티티 → DTO 변환 공장 메서드. PostResponse.from(post) 형태로 사용.
    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getBookTitle(),
                post.getAuthor(),
                post.getContent(),
                post.getMember().getNickname(),   // 작성자에서 닉네임만 꺼냄
                post.getCreatedAt(),
                post.getUpdatedAt());
    }
}
