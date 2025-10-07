package com.example.myApp.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.myApp.dto.post.PostRequestDTO;
import com.example.myApp.dto.post.PostResponseDTO;
import com.example.myApp.model.User;
import com.example.myApp.service.PostService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/bibleApi/community/post")
@RequiredArgsConstructor
public class PostController {

	private final PostService postService;
	
	@PostMapping
	public ResponseEntity<?> registerPost(@RequestBody PostRequestDTO pRequestDTO,
			@AuthenticationPrincipal User user){
		try {
			PostResponseDTO newPost = postService.createPost(pRequestDTO, user);
			return ResponseEntity.status(HttpStatus.CREATED).body(newPost); 
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}
	
	@PutMapping("/update")
	public ResponseEntity<?> updatePost(@RequestBody PostRequestDTO pRequestDTO,
			@AuthenticationPrincipal User user){
		try {
			PostResponseDTO updatedPost = postService.updatePost(pRequestDTO, user);
			return ResponseEntity.ok(updatedPost);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("데이터 형식 오류");
		}
	}
	
	@DeleteMapping("/{postId}")
	public ResponseEntity<?> deletePost(@PathVariable("postId")Long postId,
			@AuthenticationPrincipal User user){
		try {
			postService.deletePost(postId, user);
			return ResponseEntity.noContent().build();
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@GetMapping
	public ResponseEntity<?> retrievePosts(@RequestParam(value="page", defaultValue = "0") int page,
			@RequestParam(value="size", defaultValue = "15") int size){
		try {
			Pageable pageable = PageRequest.of(page, size,Sort.by("postingDate").descending());
			Page<PostResponseDTO> posts = postService.retrievePosts(pageable);
			return ResponseEntity.ok(posts); 
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@GetMapping("/filter")
	public ResponseEntity<?> filteredPosts(@RequestParam(value="page", defaultValue = "0") int page,
			@RequestParam(value="size", defaultValue = "15") int size,
			@RequestParam(value="title")String title,
			@AuthenticationPrincipal User user){
		try {
			Pageable pageable = PageRequest.of(page, size,Sort.by("postingDate").descending());
			Page<PostResponseDTO> filteredPosts = postService.filteredPosts(title, user, pageable);
			return ResponseEntity.ok(filteredPosts);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	
}
