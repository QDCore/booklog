package com.booklog.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.booklog.entity.Post;
import com.booklog.repository.PostRepository;

@Service
public class PostService {

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public Post createPost(String bookTitle, String author, String content) {
        Post post = new Post(bookTitle, author, content);
        return postRepository.save(post);
    }

    public List<Post> getPosts() {
        return postRepository.findAll();
    }
}
