package com.example.myApp.dto.comment;

import lombok.Getter;

@Getter
public class CommentRequesetDTO {

	private Long postId;
	private Long parentId;
	private String content;
	private String author;
}
