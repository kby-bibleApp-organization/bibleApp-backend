package com.example.myApp.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.myApp.dto.memo.NotedVerseRequestDTO;
import com.example.myApp.dto.memo.NotedVerseResponseDTO;
import com.example.myApp.model.Bible;
import com.example.myApp.model.NotedVerse;
import com.example.myApp.model.User;
import com.example.myApp.repository.NotedVerseRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotedVerseService {

	private final NotedVerseRepository nRepository;
	private final BibleService bService;
	
	@Transactional
	public NotedVerseResponseDTO makeNote(NotedVerseRequestDTO nVerseRequestDTO, User user) {
		String content = nVerseRequestDTO.getContent();
		Bible notedVerse = bService.findVerse(nVerseRequestDTO.getMemorizedBible().getBook(),
									nVerseRequestDTO.getMemorizedBible().getChapter(),
									nVerseRequestDTO.getMemorizedBible().getVerse());
		if(notedVerse == null)throw new IllegalArgumentException("메모할려고 하는 구절이 없는 구절입니다.");
		
		NotedVerse nVerse = NotedVerse.builder()
									  .user(user)
									  .bible(notedVerse)
									  .content(content)
									  .build();
		NotedVerse savedNotedVerse = nRepository.save(nVerse);
		return new NotedVerseResponseDTO(savedNotedVerse);
	}
	@Transactional(readOnly = true)
	public Page<NotedVerseResponseDTO> findMemos(User user,Pageable pageable){
	    Page<NotedVerse> initalNotes = nRepository.findByUser(user,pageable);

	    return initalNotes.map(NotedVerseResponseDTO :: new);  // <- Stream 전체에 대해 호출
	}
	
	@Transactional(readOnly = true)
	public Page<NotedVerseResponseDTO> filterMemosByBookKeyword(String book,User user, Pageable pageable){
		Page<NotedVerse> filteredNotes = nRepository.findByUserAndBibleBookContaining(user, book,pageable);
		return filteredNotes.map(NotedVerseResponseDTO :: new);
	}
	
	@Transactional
	public NotedVerseResponseDTO updateNoteVerse(NotedVerseRequestDTO nVerseRequestDTO, User user) {
		Bible requestNoteVerse = nVerseRequestDTO.getMemorizedBible();
		if(requestNoteVerse == null)throw new IllegalArgumentException("메모 수정을 원하는 구절이 똑바로 전달되지 않았습니다.");
		
		Bible updatedNotedBible = bService.findVerse(requestNoteVerse.getBook(), 
													requestNoteVerse.getChapter(), 
													requestNoteVerse.getVerse());
		if(updatedNotedBible == null)throw new IllegalArgumentException("존재하지 않는 구절로는 변경 불가능합니다.");
		
		
		NotedVerse notedVerse = nRepository.findByUserAndId(user, nVerseRequestDTO.getNotedVerseId())
							.orElseThrow(() -> new IllegalArgumentException("해당 구절은 메모한 적이 없습니다."));
		notedVerse.setBible(updatedNotedBible);
		notedVerse.setModifiedDate(LocalDate.now());
		notedVerse.setContent(nVerseRequestDTO.getContent());
		return new NotedVerseResponseDTO(notedVerse);
	}
	
	@Transactional
	public void deleteNotedVerse(Long notedVerseId, User user) {
		NotedVerse chosenForDelete = nRepository.findByUserAndId(user, notedVerseId)
										.orElseThrow(()-> new IllegalArgumentException("해당 구절은 메모한 적이 없습니다."));
		nRepository.delete(chosenForDelete);
	}
	
}
