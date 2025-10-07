package com.example.myApp.dto.favorite;

import java.time.LocalDate;

import com.example.myApp.model.FavoriteVerse;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FavoriteVerseResponseDTO {

	private String bibleAddress;
	private LocalDate recordedDate;
	private Long id;
	
	public FavoriteVerseResponseDTO(FavoriteVerse fVerse) {
		this.bibleAddress = String.format("%s %d:%d", 
										 fVerse.getBible().getBook(),
										 fVerse.getBible().getChapter(),
										 fVerse.getBible().getVerse());
		this.recordedDate = fVerse.getSavedDate();
		this.id=fVerse.getId();
	}
}
