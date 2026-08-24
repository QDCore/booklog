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

@Service
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final MemberService memberService;

    public PostService(PostRepository postRepository,
            CommentRepository commentRepository,
            MemberService memberService) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.memberService = memberService;
    }

    public Post createPost(String email, String bookTitle, String author, String content) {
        Member member = memberService.getByEmail(email);
        Post post = new Post(bookTitle, author, content, member);
        return postRepository.save(post);
    }

    public List<Post> getPosts() {
        return postRepository.findAll();
    }

    public Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new PostNotFoundException(id));
    }

    @Transactional
    public Post updatePost(Long id, String email, String bookTitle, String author, String content) {
        Post post = getPost(id);
        checkOwner(post, email);
        post.update(bookTitle, author, content);
        return post;
    }

    @Transactional
    public void deletePost(Long id, String email) {
        Post post = getPost(id);
        checkOwner(post, email);
        commentRepository.deleteByPostId(id);
        postRepository.delete(post);
    }

    private void checkOwner(Post post, String email) {
        if (!post.getMember().getEmail().equals(email)) {
            throw new ForbiddenException("본인이 작성한 글만 수정하거나 삭제할 수 있습니다.");
        }
    }
}
