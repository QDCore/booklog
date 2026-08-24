package com.booklog.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.booklog.entity.Member;
import com.booklog.entity.Post;
import com.booklog.exception.ForbiddenException;
import com.booklog.exception.PostNotFoundException;
import com.booklog.repository.CommentRepository;
import com.booklog.repository.PostRepository;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private MemberService memberService;

    @InjectMocks
    private PostService postService;

    @Test
    @DisplayName("게시글 작성 시 로그인한 회원이 작성자로 연결된다")
    void createPost_linksWriter() {
        Member member = new Member("hong@test.com", "ENC", "홍길동");
        given(memberService.getByEmail("hong@test.com")).willReturn(member);
        given(postRepository.save(any(Post.class))).willAnswer(inv -> inv.getArgument(0));

        Post result = postService.createPost("hong@test.com", "클린 코드", "로버트 마틴", "좋은 책");

        assertThat(result.getMember()).isSameAs(member);
        assertThat(result.getBookTitle()).isEqualTo("클린 코드");
    }

    @Test
    @DisplayName("존재하지 않는 게시글을 조회하면 예외가 발생한다")
    void getPost_notFound_throws() {
        given(postRepository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> postService.getPost(99L))
                .isInstanceOf(PostNotFoundException.class);
    }

    @Test
    @DisplayName("작성자가 아닌 사람이 수정하면 권한 예외가 발생한다")
    void updatePost_notOwner_throwsForbidden() {
        Member owner = new Member("owner@test.com", "ENC", "주인");
        Post post = new Post("클린 코드", "마틴", "내용", owner);
        given(postRepository.findById(1L)).willReturn(Optional.of(post));

        assertThatThrownBy(() ->
                postService.updatePost(1L, "other@test.com", "해킹", "타인", "바꿈"))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    @DisplayName("작성자 본인이 수정하면 내용이 변경된다")
    void updatePost_owner_success() {
        Member owner = new Member("owner@test.com", "ENC", "주인");
        Post post = new Post("클린 코드", "마틴", "내용", owner);
        given(postRepository.findById(1L)).willReturn(Optional.of(post));

        Post result = postService.updatePost(1L, "owner@test.com", "클린 코드(개정)", "마틴", "수정본");

        assertThat(result.getBookTitle()).isEqualTo("클린 코드(개정)");
        assertThat(result.getContent()).isEqualTo("수정본");
    }
}
