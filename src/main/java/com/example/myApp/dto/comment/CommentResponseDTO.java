package com.example.myApp.dto.comment;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.example.myApp.model.Comment;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponseDTO {

	private Long id;
	private String content;
	private String author;
	private LocalDate createdDate;
	private List<CommentResponseDTO> children = new ArrayList<>();
	
	public CommentResponseDTO(Comment comment) {
		this.id = comment.getId();
		this.content = comment.getContent();
		this.author = comment.getUser().getName();
		this.createdDate = comment.getRegDate();
		
//		this.children = comment.getChildren().stream()
//						.map(CommentResponseDTO::new)
//						.collect(Collectors.toCollection(ArrayList::new));
	}
	
}