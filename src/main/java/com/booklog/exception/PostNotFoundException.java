package com.booklog.exception;

public class PostNotFoundException extends RuntimeException {

    public PostNotFoundException(Long id) {
        super("해당 기록이 없습니다. id=" + id);
    }
}
