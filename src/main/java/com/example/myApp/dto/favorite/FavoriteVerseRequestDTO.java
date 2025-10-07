package com.example.myApp.dto.favorite;

import com.example.myApp.model.Bible;
import com.example.myApp.model.FavoriteVerse;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class FavoriteVerseRequestDTO {
	
	private Bible favoriteBible;
	private String userId;
	private Long id;
	
	public FavoriteVerseRequestDTO(FavoriteVerse fVerse) {
		this.favoriteBible = fVerse.getBible();
		this.userId = fVerse.getUser().getUsId();
		this.id = fVerse.getId();
	}
}
