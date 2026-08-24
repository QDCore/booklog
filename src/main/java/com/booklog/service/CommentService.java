package com.booklog.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.booklog.entity.Comment;
import com.booklog.entity.Member;
import com.booklog.entity.Post;
import com.booklog.exception.CommentNotFoundException;
import com.booklog.exception.ForbiddenException;
import com.booklog.repository.CommentRepository;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostService postService;
    private final MemberService memberService;

    public CommentService(CommentRepository commentRepository,
            PostService postService,
            MemberService memberService) {
        this.commentRepository = commentRepository;
        this.postService = postService;
        this.memberService = memberService;
    }

    public Comment createComment(Long postId, String email, String content) {
        Post post = postService.getPost(postId);
        Member member = memberService.getByEmail(email);
        Comment comment = new Comment(content, post, member);
        return commentRepository.save(comment);
    }

    public List<Comment> getComments(Long postId) {
        postService.getPost(postId);
        return commentRepository.findByPostId(postId);
    }

    public void deleteComment(Long id, String email) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException(id));
        if (!comment.getMember().getEmail().equals(email)) {
            throw new ForbiddenException("본인이 작성한 댓글만 삭제할 수 있습니다.");
        }
        commentRepository.delete(comment);
    }
}
