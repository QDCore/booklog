package com.booklog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PostUpdateRequest {

    @NotBlank(message = "책 제목은 필수입니다.")
    private String bookTitle;

    @NotBlank(message = "저자는 필수입니다.")
    private String author;

    @NotBlank(message = "내용은 필수입니다.")
    private String content;
}
