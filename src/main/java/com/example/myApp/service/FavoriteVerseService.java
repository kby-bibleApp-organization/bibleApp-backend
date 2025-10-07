package com.example.myApp.service;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.myApp.dto.favorite.FavoriteVerseRequestDTO;
import com.example.myApp.dto.favorite.FavoriteVerseResponseDTO;
import com.example.myApp.model.Bible;
import com.example.myApp.model.FavoriteVerse;
import com.example.myApp.model.User;
import com.example.myApp.repository.FavoriteVerseRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FavoriteVerseService {

	private final FavoriteVerseRepository fVerseRepository;
	private final BibleService bService;
	@Transactional
	public FavoriteVerseResponseDTO makeFavoriteVerse(FavoriteVerseRequestDTO fVerseRequestDTO, User user) {
		Bible requestBible = fVerseRequestDTO.getFavoriteBible();
		Bible fBible = bService.findVerse(requestBible.getBook(), 
										  requestBible.getChapter(), 
										  requestBible.getVerse());
		FavoriteVerse fVerse = FavoriteVerse.builder()
											.user(user)
											.bible(fBible)
											.build();
		FavoriteVerse newFverse = fVerseRepository.save(fVerse);
		return new FavoriteVerseResponseDTO(newFverse);
	}
	
	@Transactional
	public void deleteFavoriteVerse(Long favoriteVerseId
			,User user) {

	    FavoriteVerse fVerse = fVerseRepository.findByUserAndId(user, favoriteVerseId)
	        .orElseThrow(() -> new IllegalArgumentException("즐겨찾기 구절이 없습니다."));
	    
	    fVerseRepository.delete(fVerse);
	}
	@Transactional(readOnly = true)
	public Page<FavoriteVerseResponseDTO> findFavoriteVerse(User user,Pageable pageable){
		Page<FavoriteVerse> fVerses = fVerseRepository.findByUser(user,pageable);
		return fVerses.map(FavoriteVerseResponseDTO :: new);
	}
	
	@Transactional(readOnly = true)
	public Page<FavoriteVerseResponseDTO> filterFavoriteVerseByBookKeyword(String book,User user,Pageable pageable){
		Page<FavoriteVerse> favoriteVerses = fVerseRepository.findByUserAndBibleBookContaining(user, book,pageable);
		return favoriteVerses.map(FavoriteVerseResponseDTO :: new);
	}
	
	@Transactional
	public FavoriteVerseResponseDTO updateFavoriteVerse(FavoriteVerseRequestDTO fRequestDTO,User user) {
		Bible fBible = fRequestDTO.getFavoriteBible();
		Bible updatedFavoriteBible = bService.findVerse(fBible.getBook(), 
											fBible.getChapter(), 
											fBible.getVerse());
		if(updatedFavoriteBible == null) throw new IllegalArgumentException("해당 구절이 존재하지 않습니다.");
		FavoriteVerse fVerse = fVerseRepository.findByUserAndId(user, fRequestDTO.getId())
									.orElseThrow(()-> new IllegalArgumentException("해당구절은 즐겨찾기에서 찾을 수 없습니다."));
		fVerse.setBible(updatedFavoriteBible);
		fVerse.setSavedDate(LocalDate.now());
		return new FavoriteVerseResponseDTO(fVerse);
	}
	
	
}
