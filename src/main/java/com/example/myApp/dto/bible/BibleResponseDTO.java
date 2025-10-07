package com.example.myApp.dto.bible;

import com.example.myApp.model.Bible;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class BibleResponseDTO {
	
	private Long id;
	private String book;
	private Long chapter;
	private Long verse;
	private String cotent;
	
	public BibleResponseDTO(Bible bible) {
		this.book = bible.getBook();
		this.chapter = bible.getChapter();
		this.verse = bible.getVerse();
		this.cotent = bible.getContent();
		this.id = bible.getId();
	}

}
