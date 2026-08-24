package com.booklog.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.booklog.entity.Comment;
import com.booklog.entity.Member;
import com.booklog.entity.Post;
import com.booklog.exception.CommentNotFoundException;
import com.booklog.exception.ForbiddenException;
import com.booklog.repository.CommentRepository;

/**
 * 댓글 비즈니스 로직. 작성/목록/삭제를 담당한다.
 * 게시글 존재 확인(PostService)과 작성자 조회(MemberService)를 재사용한다.
 */
@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostService postService;      // 게시글 존재 확인 재사용
    private final MemberService memberService;  // 작성자 조회 재사용

    public CommentService(CommentRepository commentRepository,
            PostService postService,
            MemberService memberService) {
        this.commentRepository = commentRepository;
        this.postService = postService;
        this.memberService = memberService;
    }

    /**
     * 댓글 작성: 대상 게시글 확인 → 작성자 연결 → 저장
     */
    public Comment createComment(Long postId, String email, String content) {
        Post post = postService.getPost(postId);        // 없는 글이면 여기서 404
        Member member = memberService.getByEmail(email); // 작성자 찾기
        Comment comment = new Comment(content, post, member);
        return commentRepository.save(comment);
    }

    /**
     * 특정 게시글의 댓글 목록 (공개)
     */
    public List<Comment> getComments(Long postId) {
        postService.getPost(postId);   // 게시글 존재 확인 (없으면 404)
        // findByPostId: 메서드 이름으로 SQL이 자동 생성되는 쿼리 메서드
        return commentRepository.findByPostId(postId);
    }

    /**
     * 댓글 삭제: 본인 댓글일 때만 삭제
     */
    public void deleteComment(Long id, String email) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new CommentNotFoundException(id));  // 없으면 404
        // 소유권 검사: 댓글 작성자와 요청자가 다르면 403
        if (!comment.getMember().getEmail().equals(email)) {
            throw new ForbiddenException("본인이 작성한 댓글만 삭제할 수 있습니다.");
        }
        commentRepository.delete(comment);
    }
}
