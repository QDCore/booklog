package com.booklog.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.booklog.dto.PostCreateRequest;
import com.booklog.dto.PostResponse;
import com.booklog.dto.PostUpdateRequest;
import com.booklog.entity.Post;
import com.booklog.service.PostService;

import jakarta.validation.Valid;

/**
 * 게시글 API의 입구. 요청을 받아 Service에 넘기고, 결과를 응답 DTO로 변환해 반환한다.
 * 컨트롤러는 로직을 직접 처리하지 않는다 (교통정리 역할).
 */
@RestController                    // 반환값을 JSON으로 응답하는 컨트롤러
@RequestMapping("/api/posts")      // 이 클래스의 모든 주소 앞에 /api/posts 가 붙음
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    /** 작성: POST /api/posts (로그인 필수) */
    @PostMapping
    public PostResponse createPost(
            @AuthenticationPrincipal String email,          // JWT 필터가 등록한 현재 사용자 이메일
            @Valid @RequestBody PostCreateRequest request) { // @Valid: 입력값 검증 실행, @RequestBody: JSON→객체
        Post post = postService.createPost(
                email, request.getBookTitle(), request.getAuthor(), request.getContent());
        return PostResponse.from(post);   // 엔티티 → 응답 DTO 변환 (민감정보 제외)
    }

    /** 목록: GET /api/posts (공개) */
    @GetMapping
    public List<PostResponse> getPosts() {
        // 엔티티 목록을 응답 DTO 목록으로 한 번에 변환 (스트림 사용)
        return postService.getPosts().stream()
                .map(PostResponse::from)
                .toList();
    }

    /** 상세: GET /api/posts/{id} (공개) */
    @GetMapping("/{id}")
    public PostResponse getPost(@PathVariable Long id) {   // @PathVariable: 주소의 {id} 값을 꺼냄
        return PostResponse.from(postService.getPost(id));
    }

    /** 수정: PUT /api/posts/{id} (로그인 + 본인만) */
    @PutMapping("/{id}")
    public PostResponse updatePost(
            @PathVariable Long id,
            @AuthenticationPrincipal String email,          // 소유권 검사에 사용
            @Valid @RequestBody PostUpdateRequest request) {
        Post post = postService.updatePost(
                id, email, request.getBookTitle(), request.getAuthor(), request.getContent());
        return PostResponse.from(post);
    }

    /** 삭제: DELETE /api/posts/{id} (로그인 + 본인만) */
    @DeleteMapping("/{id}")
    public void deletePost(
            @PathVariable Long id,
            @AuthenticationPrincipal String email) {
        postService.deletePost(id, email);
    }
}
