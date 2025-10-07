package com.example.myApp.dto.post;

import com.example.myApp.model.Post;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PostResponseDTO {

	private Long id;
	private String author;
	private String content;
	private Long likeCount;
	private String title;
	
	
	public PostResponseDTO(Post post,Long like) {
		this.id = post.getId();
		this.author = post.getUser().getUsername();
		this.content = post.getContent();
		this.likeCount = like;
		this.title = post.getTitle();
	}
	
	public PostResponseDTO(Post post) {
		this.id = post.getId();
		this.author = post.getUser().getUsername();
		this.content = post.getContent();
		this.title = post.getTitle();
	}
}
