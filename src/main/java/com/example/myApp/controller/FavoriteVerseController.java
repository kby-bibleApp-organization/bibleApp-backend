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

import com.example.myApp.dto.favorite.FavoriteVerseRequestDTO;
import com.example.myApp.dto.favorite.FavoriteVerseResponseDTO;
import com.example.myApp.model.User;
import com.example.myApp.service.FavoriteVerseService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/bibleApi/favorite")
@RequiredArgsConstructor
public class FavoriteVerseController {

	private final FavoriteVerseService fService;
	
	@PostMapping
	public ResponseEntity<?> makeFavoriteVerse(@RequestBody FavoriteVerseRequestDTO fRequestDTO,
			@AuthenticationPrincipal User user){
		try {
			FavoriteVerseResponseDTO fResponseDTO = fService.makeFavoriteVerse(fRequestDTO,user);
			return ResponseEntity.status(HttpStatus.CREATED).body(fResponseDTO);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}
	
	@PutMapping
	public ResponseEntity<?> updateFavoriteVerse(@RequestBody FavoriteVerseRequestDTO fRequestDTO,
			@AuthenticationPrincipal User user){
		try {
			FavoriteVerseResponseDTO fResponseDTO = fService.updateFavoriteVerse(fRequestDTO,user);
			return ResponseEntity.ok(fResponseDTO);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@DeleteMapping("/{favoriteVerseId}")
	public ResponseEntity<?> deleteFavoriteVerse(@PathVariable("favoriteVerseId")
			Long favoriteVerseId, @AuthenticationPrincipal User user){
		try {
			fService.deleteFavoriteVerse(favoriteVerseId,user);
			 return ResponseEntity.noContent().build();
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@GetMapping
	public ResponseEntity<?> getFavoriteVerses(@AuthenticationPrincipal User user,
			@RequestParam(value="page", defaultValue = "0")int page,
			@RequestParam(value="size", defaultValue = "6")int size){
		try {
			Pageable pageable = PageRequest.of(page, size,Sort.by("savedDate").descending());
			Page<FavoriteVerseResponseDTO> fResponseDTOs = fService.findFavoriteVerse(user,pageable);
			return ResponseEntity.ok(fResponseDTOs);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@GetMapping("/filter")
	public ResponseEntity<?> filterFavoriteVerses(@RequestParam("book") String book,
			@RequestParam(value="page", defaultValue = "0")int page,
			@RequestParam(value="size",defaultValue = "6") int size,
			@AuthenticationPrincipal User user){
		try {
			Pageable pageable = PageRequest.of(page, size,Sort.by("saveDate").descending());
			Page<FavoriteVerseResponseDTO> filteredFresponseDTOs = fService.filterFavoriteVerseByBookKeyword(book, user,pageable);
			return ResponseEntity.ok(filteredFresponseDTOs);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	
}
