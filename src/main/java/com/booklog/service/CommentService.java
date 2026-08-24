package com.booklog.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.booklog.entity.Comment;
import com.booklog.entity.Post;
import com.booklog.exception.CommentNotFoundException;
import com.booklog.repository.CommentRepository;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostService postService;

    public CommentService(CommentRepository commentRepository, PostService postService) {
        this.commentRepository = commentRepository;
        this.postService = postService;
    }

    public Comment createComment(Long postId, String content) {
        Post post = postService.getPost(postId);
        Comment comment = new Comment(content, post);
        return commentRepository.save(comment);
    }

    public List<Comment> getComments(Long postId) {
        postService.getPost(postId);
        return commentRepository.findByPostId(postId);
    }

    public void deleteComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException(id));
        commentRepository.delete(comment);
    }
}
