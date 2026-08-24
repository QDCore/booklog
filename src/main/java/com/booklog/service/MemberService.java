package com.booklog.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.booklog.entity.Member;
import com.booklog.exception.DuplicateEmailException;
import com.booklog.exception.InvalidCredentialsException;
import com.booklog.repository.MemberRepository;

/**
 * 회원 관련 비즈니스 로직. 회원가입/로그인/조회를 담당한다.
 */
@Service   // 스프링이 이 클래스를 서비스 빈으로 등록 (다른 곳에서 주입받아 사용)
public class MemberService {

    // final + 생성자 주입: 스프링이 아래 두 부품을 넣어준다 (의존성 주입, DI)
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;   // BCrypt 암호화기 (Config에서 빈 등록함)

    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 회원가입: 중복 확인 → 비밀번호 암호화 → 저장
     */
    public Member signup(String email, String password, String nickname) {
        // 1) 이미 가입된 이메일이면 409(Conflict) 예외를 던져 가입을 막는다
        if (memberRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(email);
        }
        // 2) 평문 비밀번호를 BCrypt 해시로 변환 (예: "1234" → "$2a$10$...")
        String encodedPassword = passwordEncoder.encode(password);
        // 3) 암호화된 비밀번호로 회원을 만들어 저장 (평문은 절대 저장하지 않음)
        Member member = new Member(email, encodedPassword, nickname);
        return memberRepository.save(member);
    }

    /**
     * 로그인: 이메일로 회원을 찾고, 비밀번호가 일치하는지 확인
     */
    public Member login(String email, String password) {
        // 이메일로 회원 조회, 없으면 401 예외
        // (보안상 "이메일 없음"과 "비번 틀림"을 같은 예외로 처리해 정보 노출을 막는다)
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);
        // matches(평문, 저장된 해시): 입력 비번을 같은 방식으로 해싱해 저장 해시와 비교
        // (해시를 되돌리는 게 아니라 "비교"하는 것 — BCrypt는 단방향 암호화)
        if (!passwordEncoder.matches(password, member.getPassword())) {
            throw new InvalidCredentialsException();
        }
        return member;
    }

    /**
     * 이메일로 회원 조회. JWT 토큰에서 꺼낸 이메일로 실제 회원 객체를 찾을 때 사용.
     * (게시글/댓글 작성 시 "작성자"를 연결하기 위해 PostService/CommentService가 호출)
     */
    public Member getByEmail(String email) {
        return memberRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);
    }
}
