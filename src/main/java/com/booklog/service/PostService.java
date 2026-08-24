package com.booklog.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.booklog.entity.Post;
import com.booklog.exception.PostNotFoundException;
import com.booklog.repository.CommentRepository;
import com.booklog.repository.PostRepository;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    public PostService(PostRepository postRepository, CommentRepository commentRepository) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
    }

    public Post createPost(String bookTitle, String author, String content) {
        Post post = new Post(bookTitle, author, content);
        return postRepository.save(post);
    }

    public List<Post> getPosts() {
        return postRepository.findAll();
    }

    public Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException(id));
    }

    @Transactional
    public Post updatePost(Long id, String bookTitle, String author, String content) {
        Post post = getPost(id);
        post.update(bookTitle, author, content);
        return post;
    }

    @Transactional
    public void deletePost(Long id) {
        Post post = getPost(id);
        commentRepository.deleteByPostId(id);
        postRepository.delete(post);
    }
}
