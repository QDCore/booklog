package com.booklog.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.booklog.entity.Member;
import com.booklog.entity.Post;
import com.booklog.exception.ForbiddenException;
import com.booklog.exception.PostNotFoundException;
import com.booklog.repository.CommentRepository;
import com.booklog.repository.PostRepository;

/**
 * 게시글(독서 기록) 비즈니스 로직. 작성/조회/수정/삭제 + 소유권 검사를 담당한다.
 */
@Service
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository; // 게시글 삭제 시 댓글 먼저 지우려고 사용
    private final MemberService memberService;          // 작성자(회원) 조회에 사용

    public PostService(PostRepository postRepository,
            CommentRepository commentRepository,
            MemberService memberService) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.memberService = memberService;
    }

    /**
     * 게시글 작성: 로그인한 회원을 작성자로 연결해 저장
     * @param email 현재 로그인한 사용자 이메일 (컨트롤러가 JWT에서 꺼내 넘겨줌)
     */
    public Post createPost(String email, String bookTitle, String author, String content) {
        Member member = memberService.getByEmail(email);   // 이메일로 작성자 찾기
        Post post = new Post(bookTitle, author, content, member); // 작성자를 연결해 생성
        return postRepository.save(post);
    }

    /** 전체 목록 조회 (공개) */
    public List<Post> getPosts() {
        return postRepository.findAll();   // JpaRepository가 제공하는 기본 메서드
    }

    /** 단건 조회. 없으면 404 예외. 상세/수정/삭제가 모두 재사용한다. */
    public Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException(id));
    }

    /**
     * 수정: 본인 글일 때만 내용 변경
     * @Transactional 안에서 post.update()로 값을 바꾸면 JPA가 변경을 감지해
     * 트랜잭션 종료 시 자동으로 UPDATE 쿼리를 실행한다 (더티 체킹 → save() 불필요)
     */
    @Transactional
    public Post updatePost(Long id, String email, String bookTitle, String author, String content) {
        Post post = getPost(id);        // 없으면 여기서 404
        checkOwner(post, email);        // 본인 아니면 403
        post.update(bookTitle, author, content);
        return post;
    }

    /**
     * 삭제: 본인 글일 때만 삭제
     * 댓글이 이 글을 외래키로 참조하므로, 게시글보다 댓글을 먼저 지워야
     * 참조 무결성 위반(FK 오류)이 나지 않는다. 두 삭제를 한 트랜잭션으로 묶는다.
     */
    @Transactional
    public void deletePost(Long id, String email) {
        Post post = getPost(id);
        checkOwner(post, email);
        commentRepository.deleteByPostId(id);  // 자식(댓글) 먼저 삭제
        postRepository.delete(post);           // 그다음 부모(게시글) 삭제
    }

    /**
     * 소유권 검사: 글 작성자와 요청자가 다르면 403 예외.
     * 수정/삭제가 공유하는 핵심 보안 로직.
     */
    private void checkOwner(Post post, String email) {
        if (!post.getMember().getEmail().equals(email)) {
            throw new ForbiddenException("본인이 작성한 글만 수정하거나 삭제할 수 있습니다.");
        }
    }
}
