package com.booklog.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.booklog.entity.Member;
import com.booklog.exception.DuplicateEmailException;
import com.booklog.exception.InvalidCredentialsException;
import com.booklog.repository.MemberRepository;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private MemberService memberService;

    @Test
    @DisplayName("회원가입 시 비밀번호는 암호화되어 저장된다")
    void signup_encodesPassword() {
        given(memberRepository.existsByEmail("hong@test.com")).willReturn(false);
        given(passwordEncoder.encode("password123")).willReturn("ENCODED_PW");
        given(memberRepository.save(any(Member.class))).willAnswer(inv -> inv.getArgument(0));

        Member result = memberService.signup("hong@test.com", "password123", "홍길동");

        assertThat(result.getEmail()).isEqualTo("hong@test.com");
        assertThat(result.getPassword()).isEqualTo("ENCODED_PW");
        assertThat(result.getNickname()).isEqualTo("홍길동");
        verify(memberRepository).save(any(Member.class));
    }

    @Test
    @DisplayName("이미 가입된 이메일이면 예외가 발생하고 저장되지 않는다")
    void signup_duplicateEmail_throws() {
        given(memberRepository.existsByEmail("hong@test.com")).willReturn(true);

        assertThatThrownBy(() -> memberService.signup("hong@test.com", "password123", "홍길동"))
                .isInstanceOf(DuplicateEmailException.class);

        verify(memberRepository, never()).save(any(Member.class));
    }

    @Test
    @DisplayName("로그인 성공 시 회원을 반환한다")
    void login_success() {
        Member member = new Member("hong@test.com", "ENCODED_PW", "홍길동");
        given(memberRepository.findByEmail("hong@test.com")).willReturn(Optional.of(member));
        given(passwordEncoder.matches("password123", "ENCODED_PW")).willReturn(true);

        Member result = memberService.login("hong@test.com", "password123");

        assertThat(result).isSameAs(member);
    }

    @Test
    @DisplayName("비밀번호가 일치하지 않으면 예외가 발생한다")
    void login_wrongPassword_throws() {
        Member member = new Member("hong@test.com", "ENCODED_PW", "홍길동");
        given(memberRepository.findByEmail("hong@test.com")).willReturn(Optional.of(member));
        given(passwordEncoder.matches("wrong", "ENCODED_PW")).willReturn(false);

        assertThatThrownBy(() -> memberService.login("hong@test.com", "wrong"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    @DisplayName("존재하지 않는 이메일로 로그인하면 예외가 발생한다")
    void login_unknownEmail_throws() {
        given(memberRepository.findByEmail("nobody@test.com")).willReturn(Optional.empty());

        assertThatThrownBy(() -> memberService.login("nobody@test.com", "password123"))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
