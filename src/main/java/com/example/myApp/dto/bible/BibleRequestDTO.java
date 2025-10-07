package com.example.myApp.dto.bible;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class BibleRequestDTO {
	
	private String book;
	private Long chapter;
	private Long verse;

}
