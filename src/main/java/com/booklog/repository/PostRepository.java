package com.booklog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.booklog.entity.Post;

public interface PostRepository extends JpaRepository<Post, Long> {
}
