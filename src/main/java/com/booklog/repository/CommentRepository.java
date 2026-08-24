package com.booklog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.booklog.entity.Comment;

/**
 * 댓글 DB 접근 인터페이스.
 * JpaRepository<엔티티, PK타입>을 상속하면 save/findById/findAll/delete 등이 자동 제공된다.
 */
public interface CommentRepository extends JpaRepository<Comment, Long> {

    // 쿼리 메서드: 메서드 "이름"만으로 SQL이 자동 생성된다.
    // findByPostId → "post의 id가 일치하는 댓글들을 조회" (특정 글의 댓글 목록)
    List<Comment> findByPostId(Long postId);

    // deleteByPostId → "특정 글의 댓글을 전부 삭제" (게시글 삭제 전 자식 정리에 사용)
    void deleteByPostId(Long postId);
}
