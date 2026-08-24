package com.booklog.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.booklog.entity.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostId(Long postId);

    void deleteByPostId(Long postId);
}
