package com.booklog.dto;

import java.time.LocalDateTime;

import com.booklog.entity.Member;

public record MemberResponse(Long id, String email, String nickname, LocalDateTime createdAt) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getEmail(),
                member.getNickname(),
                member.getCreatedAt());
    }
}
