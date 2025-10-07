package com.example.myApp.dto.readingoverview;

import com.example.myApp.model.BibleReadingOverView;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class BibleReadingSaveResponse {

	private String startBibleAddress;
	private String endbibleAddress;
	
	public BibleReadingSaveResponse(BibleReadingOverView bOverView) {
		this.startBibleAddress = String.format("%s %d : %d",
												bOverView.getStartVerse().getBook(),
												bOverView.getStartVerse().getChapter(),
												bOverView.getStartVerse().getVerse());
		this.endbibleAddress = String.format("%s %d : %d",
											 bOverView.getEndVerse().getBook(),
											 bOverView.getEndVerse().getChapter(),
											 bOverView.getEndVerse().getVerse());
	}
}
