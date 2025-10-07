package com.example.myApp.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.myApp.dto.bible.BibleRequestDTO;
import com.example.myApp.dto.bible.BibleResponseDTO;
import com.example.myApp.model.Bible;
import com.example.myApp.repository.BibleRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BibleService {
	
	private final BibleRepository bibleRepository; // final 추가
	
	public Optional<Bible> findBibleById(Long id) {
		return bibleRepository.findById(id);
	}
	
	@Transactional(readOnly = true)
	public Bible findVerse(String book,Long chapter,Long verse) {
		return bibleRepository.findByBookAndChapterAndVerse(book, chapter, verse);
	}
	
	public List<BibleResponseDTO> retrieveBibleByBookAndChapter(BibleRequestDTO bRequestDTO){
		String book = bRequestDTO.getBook();
		Long chapter = bRequestDTO.getChapter();
		List<Bible> bibleList = bibleRepository.findByBookAndChapter(book, chapter);
		if(bibleList.isEmpty()) {
			throw new IllegalArgumentException("해당하는 말씀 구절들을 가져올 수 없습니다.");
		}
		
		return bibleList.stream()
						.map(BibleResponseDTO :: new)
						.toList();
	}
	
	@Transactional(readOnly = true)
	public Page<BibleResponseDTO> retrieveBibleByChapterPage(String book,Pageable pageable){
		long chapter = pageable.getPageNumber() + 1L;
		long totalChapter = bibleRepository.countDistinctChapterByBook(book);
		if(totalChapter == 0 || chapter > totalChapter) {
			throw new IllegalArgumentException("요청한 말씀이나 장이 존재하지 않습니다.");
		}
		
		List<Bible> bibleList = bibleRepository.findByBookAndChapter(book, chapter);
		List<BibleResponseDTO> bDtoList = bibleList.stream()
												    .map(BibleResponseDTO :: new)
												    .toList();
		return new PageImpl<>(bDtoList, pageable, totalChapter);
	}
	
	public long countByBook(String book) {
		return bibleRepository.countByBook(book);
	}
	
	public List<Long> findIdsByBookAndIdBetween(String book,Long startId,
			Long endId){
		return bibleRepository.findIdsByBookAndIdBetween(book, startId, endId);
	}
	
	public List<String> findAllDistinctBookNames(){
		return bibleRepository.findAllDistinctBookNames();
	}
	
}