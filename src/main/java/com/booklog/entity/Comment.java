package com.booklog.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 댓글 엔티티. DB의 comment 테이블과 매핑된다.
 * 댓글은 "어떤 글(post)의" + "누가 쓴(member)" 것이므로 연관관계가 2개다.
 */
@Entity
@Getter
@NoArgsConstructor
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String content;     // 댓글 내용

    // 이 댓글이 달린 게시글 (여러 댓글 : 하나의 글 = N:1)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    private Post post;

    // 이 댓글을 작성한 회원 (여러 댓글 : 하나의 회원 = N:1)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @CreationTimestamp
    private LocalDateTime createdAt;

    // 생성자: 내용 + 어느 글인지(post) + 누가 쓰는지(member)를 받는다
    public Comment(String content, Post post, Member member) {
        this.content = content;
        this.post = post;
        this.member = member;
    }
}
