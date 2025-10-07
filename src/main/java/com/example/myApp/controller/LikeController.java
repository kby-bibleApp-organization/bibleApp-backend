package com.example.myApp.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.myApp.dto.post.like.LikeResponseDTO;
import com.example.myApp.model.User;
import com.example.myApp.service.LikeService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("bibleApi/community/posts")

public class LikeController {

	private final LikeService likeService;
	
	@PostMapping("/{postId}/like")
	public ResponseEntity<?> toggleLike(@PathVariable("postId") Long postId,
			@AuthenticationPrincipal User user){
		try {
			 if (user == null) {
		         return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
			 }
			 LikeResponseDTO response = likeService.toggleLike(user, postId);
			 return ResponseEntity.ok(response);
			
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}
	
}
