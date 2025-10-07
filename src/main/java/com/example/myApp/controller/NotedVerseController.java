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

import com.example.myApp.dto.memo.NotedVerseRequestDTO;
import com.example.myApp.dto.memo.NotedVerseResponseDTO;
import com.example.myApp.model.User;
import com.example.myApp.service.NotedVerseService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bibleApi/notedVerse")
public class NotedVerseController {

	private final NotedVerseService nService;

	@PostMapping
	public ResponseEntity<?> recordNotedVerse(@RequestBody NotedVerseRequestDTO nRequestDTO
			,@AuthenticationPrincipal User user){
		try {
			NotedVerseResponseDTO madeNoteResponse = nService.makeNote(nRequestDTO,user);
			return ResponseEntity.status(HttpStatus.CREATED).body(madeNoteResponse);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}
	
	@GetMapping
	public ResponseEntity<?> getNotedVerses(@AuthenticationPrincipal User user,
			@RequestParam(value="page",defaultValue="0") int page,
			@RequestParam(value="size",defaultValue = "6") int size){
		try {
			Pageable pageable = PageRequest.of(page, size, Sort.by("notedDate").descending());
			Page<NotedVerseResponseDTO> notedVerse = nService.findMemos(user,pageable);
			return ResponseEntity.ok(notedVerse);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@GetMapping("/filter")
	public ResponseEntity<?> filterMemos(
			@RequestParam("book") String book,
			@RequestParam(value="page",defaultValue = "0") int page,
			@RequestParam(value="size",defaultValue = "6") int size,
			@AuthenticationPrincipal User user
			){
		try {
			
			Pageable pageable = PageRequest.of(page, size,Sort.by("notedDate").descending());
			Page<NotedVerseResponseDTO> filterdNotes 
				= nService.filterMemosByBookKeyword(book, user,pageable);
			return ResponseEntity.ok(filterdNotes);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@DeleteMapping("/{notedVerseId}")
	public ResponseEntity<?> deleteNotedVerse(@AuthenticationPrincipal User user,
			@PathVariable("notedVerseId") Long notedVerseId){
		try {
			 nService.deleteNotedVerse(notedVerseId,user);
			 return ResponseEntity.noContent().build(); // 204 No Content
	    } catch (IllegalArgumentException e) {
	        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
	    }
	}
	
	@PutMapping
	public ResponseEntity<?> updateNotedVerse(@RequestBody NotedVerseRequestDTO nVerseRequestDTO,
			@AuthenticationPrincipal User user){
		try {
			NotedVerseResponseDTO notedVerseResponseDTO = nService.updateNoteVerse(nVerseRequestDTO, user);
			return ResponseEntity.ok(notedVerseResponseDTO);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("데이터 형식 오류");
		}
	}
}
