# BookLog — 독서 기록 커뮤니티 (백엔드)

## 개요
회원이 읽은 책을 기록하고, 리뷰(독후감)를 남기고, 다른 사람의 기록에 댓글을 다는 서비스.
취업 포트폴리오용 **첫 백엔드 사이드 프로젝트**. 목표는 화려함이 아니라 **백엔드 기본기 완성**.

## 목표 (이걸 증명한다)
- REST API 설계 (CRUD)
- DB 설계 + JPA 연동
- 회원가입 / 로그인 (인증·권한)
- 예외 처리 / 입력값 검증
- README + Git 관리

## 기술 스택
| 영역 | 기술 |
|---|---|
| 언어 | Java 17 |
| 프레임워크 | Spring Boot 3.x |
| DB 접근 | Spring Data JPA |
| DB | H2(개발 초기) → MySQL |
| 인증 | Spring Security + JWT (초기엔 세션도 가능) |
| 빌드 | Gradle |
| 형상관리 | Git + GitHub |

## MVP 기능 (이것부터 끝까지 완성)
- [ ] 회원가입 / 로그인
- [ ] 독서 기록 CRUD (작성·목록·상세·수정·삭제)
- [ ] 댓글 작성·삭제
- [ ] 본인 글/댓글만 수정·삭제 (권한)
- [ ] 예외 처리 / 검증

## 확장 기능 (MVP 완성 후 선택)
- [ ] 좋아요
- [ ] 검색 (제목/작가)
- [ ] 페이징
- [ ] (보너스) 리뷰 감정분석 ML 기능
- [ ] Docker 컨테이너화 + AWS 배포

## DB 설계 (MVP 기준 3테이블)
- **MEMBER** (id, email, password, nickname, created_at)
- **POST** (id, member_id[FK], book_title, author, content, created_at, updated_at)
- **COMMENT** (id, post_id[FK], member_id[FK], content, created_at)

관계: MEMBER 1—N POST, POST 1—N COMMENT, MEMBER 1—N COMMENT

## API 명세 (MVP)
| 기능 | Method | URL | 인증 |
|---|---|---|---|
| 회원가입 | POST | `/api/members/signup` | ❌ |
| 로그인 | POST | `/api/members/login` | ❌ |
| 기록 작성 | POST | `/api/posts` | ✅ |
| 기록 목록 | GET | `/api/posts` | ❌ |
| 기록 상세 | GET | `/api/posts/{id}` | ❌ |
| 기록 수정 | PUT | `/api/posts/{id}` | ✅(본인) |
| 기록 삭제 | DELETE | `/api/posts/{id}` | ✅(본인) |
| 댓글 작성 | POST | `/api/posts/{postId}/comments` | ✅ |
| 댓글 삭제 | DELETE | `/api/comments/{id}` | ✅(본인) |

## 진행 단계
1. 기획·설계 (이 문서) ✅
2. 개발 환경 세팅 (start.spring.io → 프로젝트 생성)
3. 핵심 CRUD API 구현
4. 회원/인증 + 완성도(예외·검증)
5. 마무리(README·Git·배포)
