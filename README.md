# 📚 BookLog — 독서 기록 커뮤니티 백엔드

회원이 읽은 책을 기록하고, 다른 사람의 기록에 댓글을 남기는 **독서 기록 커뮤니티**의 백엔드 API 서버입니다.
신입 백엔드 개발자 취업을 목표로, **REST API 설계 · JPA · 인증/권한 · 예외 처리**의 기본기 완성에 집중한 사이드 프로젝트입니다.

---

## 🛠 기술 스택

| 영역 | 기술 |
|------|------|
| 언어 | Java 21 |
| 프레임워크 | Spring Boot 3.5 |
| 데이터 접근 | Spring Data JPA (Hibernate) |
| 데이터베이스 | H2 (In-memory) |
| 인증/보안 | Spring Security + JWT (jjwt), BCrypt |
| 검증 | Bean Validation |
| 빌드 | Gradle |
| 형상관리 | Git / GitHub |

---

## ✨ 주요 기능

- **회원**: 회원가입(이메일 중복 방지, 비밀번호 BCrypt 암호화), 로그인(JWT 발급)
- **독서 기록(Post)**: 작성 · 목록 조회 · 상세 조회 · 수정 · 삭제 (CRUD)
- **댓글(Comment)**: 작성 · 목록 조회 · 삭제
- **인증/권한**:
  - JWT 기반 인증 (Stateless)
  - 조회(GET)는 누구나, 작성·수정·삭제는 **로그인 필수**
  - **본인이 작성한 글/댓글만** 수정·삭제 가능
- **완성도**: 입력값 검증, 상황별 HTTP 상태코드로 일관된 예외 응답

---

## 📡 API 명세

| 기능 | Method | URL | 인증 |
|------|--------|-----|------|
| 회원가입 | POST | `/api/members/signup` | ❌ |
| 로그인 | POST | `/api/members/login` | ❌ |
| 기록 작성 | POST | `/api/posts` | ✅ |
| 기록 목록 | GET | `/api/posts` | ❌ |
| 기록 상세 | GET | `/api/posts/{id}` | ❌ |
| 기록 수정 | PUT | `/api/posts/{id}` | ✅ (본인) |
| 기록 삭제 | DELETE | `/api/posts/{id}` | ✅ (본인) |
| 댓글 작성 | POST | `/api/posts/{postId}/comments` | ✅ |
| 댓글 목록 | GET | `/api/posts/{postId}/comments` | ❌ |
| 댓글 삭제 | DELETE | `/api/comments/{id}` | ✅ (본인) |

인증이 필요한 요청은 로그인으로 발급받은 토큰을 헤더에 담아 보냅니다.

```
Authorization: Bearer {accessToken}
```

### 응답 상태코드

| 코드 | 의미 | 예 |
|------|------|-----|
| 200 | 성공 | 정상 처리 |
| 400 | 잘못된 요청 | 입력값 검증 실패 (빈 제목, 이메일 형식 오류 등) |
| 401 | 인증 실패 | 토큰 없음/무효, 로그인 정보 불일치 |
| 403 | 권한 없음 | 남의 글/댓글 수정·삭제 시도 |
| 404 | 없음 | 존재하지 않는 기록/댓글 |
| 409 | 충돌 | 이미 가입된 이메일 |

---

## 🗄 도메인 설계

3개의 엔티티로 구성되며, `MEMBER 1—N POST`, `POST 1—N COMMENT`, `MEMBER 1—N COMMENT` 관계를 가집니다.

- **Member** — `id`, `email`(unique), `password`(BCrypt 해시), `nickname`, `createdAt`
- **Post** — `id`, `bookTitle`, `author`(책 저자), `content`, `member`(작성자 FK), `createdAt`, `updatedAt`
- **Comment** — `id`, `content`, `post`(FK), `member`(작성자 FK), `createdAt`

---

## 📂 패키지 구조

```
com.booklog
├── config          # 설정 (SecurityConfig, PasswordEncoderConfig)
├── controller      # REST 컨트롤러 (요청/응답)
├── service         # 비즈니스 로직
├── repository      # 데이터 접근 (Spring Data JPA)
├── entity          # JPA 엔티티 (Member, Post, Comment)
├── dto             # 요청/응답 DTO
├── jwt             # JWT 발급·검증 및 인증 필터
└── exception       # 커스텀 예외 + 전역 예외 처리
```

계층형 구조(Controller → Service → Repository)로 역할을 분리했습니다.

---

## 🔐 인증 방식 (JWT)

1. 로그인 성공 시 서버가 회원 이메일을 담은 **JWT(access token)** 를 발급합니다.
2. 이후 클라이언트는 요청 헤더에 토큰을 실어 보냅니다.
3. `JwtAuthenticationFilter`가 토큰을 검증하고 인증 정보를 등록합니다.
4. 보호된 API는 인증된 사용자만 접근할 수 있으며, 수정·삭제는 작성자 본인인지까지 확인합니다.

세션을 사용하지 않는 **Stateless** 방식으로 설계했습니다.

---

## 🚀 실행 방법

```bash
# 1. 저장소 클론
git clone https://github.com/QDCore/booklog.git
cd booklog

# 2. 실행 (Windows: gradlew.bat)
./gradlew bootRun
```

- 서버: `http://localhost:8080`
- H2 콘솔: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:booklog`)

### 빠른 사용 예시

```bash
# 회원가입
curl -X POST http://localhost:8080/api/members/signup \
  -H "Content-Type: application/json" \
  -d '{"email":"hong@test.com","password":"password123","nickname":"홍길동"}'

# 로그인 → accessToken 획득
curl -X POST http://localhost:8080/api/members/login \
  -H "Content-Type: application/json" \
  -d '{"email":"hong@test.com","password":"password123"}'

# 독서 기록 작성 (토큰 필요)
curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {accessToken}" \
  -d '{"bookTitle":"클린 코드","author":"로버트 마틴","content":"좋은 책"}'
```

---

## 📌 향후 확장 계획

- [ ] 좋아요 / 검색(제목·저자) / 페이징
- [ ] 테스트 코드 작성
- [ ] Docker 컨테이너화 + AWS 배포
- [ ] H2 → MySQL 전환
