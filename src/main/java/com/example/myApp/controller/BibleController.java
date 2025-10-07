package com.example.myApp.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.myApp.dto.bible.BibleResponseDTO;
import com.example.myApp.model.Bible;
import com.example.myApp.service.BibleService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/bibleApi/bible")
@RequiredArgsConstructor
public class BibleController {
	
	private final BibleService bibleService;
	
	// 더 간결한 버전
	@GetMapping("/verse")
	public ResponseEntity<Bible> getVerseById(@RequestParam("id") Long id) {
	    return bibleService.findBibleById(id)
	            .map(bible -> ResponseEntity.ok(bible)) // 값이 있으면 200 OK 응답 생성
	            .orElseGet(() -> ResponseEntity.notFound().build()); // 값이 없으면 404 Not Found 응답 생성
	}
    
	@GetMapping("/chapters/{book}")
    public ResponseEntity<Page<BibleResponseDTO>> retrieveBibleByChapter(
            @PathVariable("book") String book,
            @RequestParam(value = "page", defaultValue = "0") int page) {
        
        try {
            // size는 의미가 없지만, Pageable을 만들기 위해 1로 고정
            Pageable pageable = PageRequest.of(page, 1);
            Page<BibleResponseDTO> biblePage = bibleService.retrieveBibleByChapterPage(book, pageable);
            return ResponseEntity.ok(biblePage);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

}
