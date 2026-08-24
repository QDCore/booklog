package com.booklog.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 회원 엔티티. DB의 member 테이블과 매핑된다.
 * (엔티티 = 자바 객체이면서 동시에 DB 한 행(row)에 대응하는 데이터 그릇)
 */
@Entity                       // 이 클래스를 JPA가 관리하는 DB 테이블로 인식
@Getter                       // Lombok: 모든 필드의 getter를 자동 생성 (setter는 일부러 안 만듦)
@NoArgsConstructor            // Lombok: 파라미터 없는 기본 생성자 생성 (JPA가 내부적으로 필요로 함)
public class Member {

    @Id                                               // 기본키(PK) 지정
    @GeneratedValue(strategy = GenerationType.IDENTITY) // PK를 DB가 자동 증가(auto increment)
    private Long id;

    // nullable=false: 비어있으면 안 됨 / unique=true: 중복 불가
    // → 이메일 중복 가입을 DB 차원에서도 막는 "2차 방어선" (1차는 Service의 existsByEmail)
    @Column(nullable = false, unique = true)
    private String email;

    // 여기에는 평문이 아니라 "BCrypt로 암호화된 해시"가 저장된다
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String nickname;

    @CreationTimestamp        // 엔티티가 처음 저장될 때 현재 시각이 자동 입력됨
    private LocalDateTime createdAt;

    // 회원 생성용 생성자. id/createdAt은 자동 생성되므로 받지 않는다.
    public Member(String email, String password, String nickname) {
        this.email = email;
        this.password = password;   // 암호화된 비밀번호를 받는다 (암호화는 Service에서 처리)
        this.nickname = nickname;
    }
}
