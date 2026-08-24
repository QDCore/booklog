package com.booklog.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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
 * 독서 기록(게시글) 엔티티. DB의 post 테이블과 매핑된다.
 */
@Entity
@Getter
@NoArgsConstructor
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String bookTitle;   // 책 제목

    private String author;      // ⚠️ "책의 저자" (글쓴이가 아님! 글쓴이는 아래 member)

    private String content;     // 기록 내용

    // 연관관계: 여러(Many) 게시글이 한(One) 회원에 속한다 (N:1)
    // fetch=LAZY: member 정보는 실제로 꺼내 쓸 때만 조회 (불필요한 쿼리 방지, 실무 기본값)
    // @JoinColumn: DB의 post 테이블에 member_id 라는 외래키(FK) 컬럼이 생긴다
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;      // 이 글을 작성한 회원 (= 글쓴이)

    @CreationTimestamp          // 최초 저장 시각 자동 기록
    private LocalDateTime createdAt;

    @UpdateTimestamp            // 값이 변경될 때마다 수정 시각 자동 갱신
    private LocalDateTime updatedAt;

    // 생성자: 작성 시 필요한 값 + 작성자(member)를 받는다
    public Post(String bookTitle, String author, String content, Member member) {
        this.bookTitle = bookTitle;
        this.author = author;
        this.content = content;
        this.member = member;
    }

    // 수정용 메서드. setter를 열지 않고 이 메서드로만 값을 바꾸게 해서
    // "언제/어디서 데이터가 변경되는지"를 이 통로로 통제한다.
    // (@Transactional 안에서 이 메서드로 값을 바꾸면 JPA 더티 체킹이 자동 UPDATE)
    public void update(String bookTitle, String author, String content) {
        this.bookTitle = bookTitle;
        this.author = author;
        this.content = content;
    }
}
