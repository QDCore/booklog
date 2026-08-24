package com.booklog.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.booklog.entity.Member;

/**
 * 회원 DB 접근 인터페이스.
 */
public interface MemberRepository extends JpaRepository<Member, Long> {

    // existsByEmail → "이 이메일이 이미 존재하는지" true/false 반환 (회원가입 중복 확인)
    boolean existsByEmail(String email);

    // findByEmail → 이메일로 회원 조회. 없을 수도 있으므로 Optional로 감싸 반환
    // (로그인, 그리고 작성자 조회(getByEmail)에 사용)
    Optional<Member> findByEmail(String email);
}
