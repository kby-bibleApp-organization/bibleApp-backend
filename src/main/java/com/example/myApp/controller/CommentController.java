package com.example.myApp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.myApp.dto.comment.CommentRequesetDTO;
import com.example.myApp.dto.comment.CommentResponseDTO;
import com.example.myApp.model.User;
import com.example.myApp.service.CommentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/bibleApi/community/post")
@RequiredArgsConstructor
public class CommentController {

	private final CommentService commentService;
	
	@PostMapping("/comment")
	public ResponseEntity<?> createComment(@RequestBody CommentRequesetDTO cRequesetDTO,
			@AuthenticationPrincipal User user){
		try {
			CommentResponseDTO newComment = commentService.createComment(cRequesetDTO, user);
			return ResponseEntity.status(HttpStatus.CREATED).body(newComment);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}
	
	@GetMapping("/{postId}/comments")
	public ResponseEntity<?> retrieveCommentsByPostId(@PathVariable("postId")Long postId,
			@AuthenticationPrincipal User user){
		try {
			List<CommentResponseDTO> comments = commentService.retrieveCommentsByPostId(postId);
			return ResponseEntity.ok(comments);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@PutMapping("/comments/{commentId}")
	public ResponseEntity<?> updateComment(@PathVariable("commentId") Long commentId,
			@RequestBody CommentRequesetDTO cRequesetDTO, 
			@AuthenticationPrincipal User user){
		try {
			CommentResponseDTO updatedComment = commentService.updateComment(commentId, cRequesetDTO, user);
			return ResponseEntity.ok(updatedComment);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@DeleteMapping("/comments/{commentId}")
	public ResponseEntity<?> deleteComment(@PathVariable("commentId") Long commentId,
			@AuthenticationPrincipal User user){
		try {
			commentService.deleteComment(commentId, user);
			return ResponseEntity.noContent().build();  
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
}
