package com.example.myApp.dto.memo;

import com.example.myApp.model.Bible;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NotedVerseRequestDTO {
	
	private String content;
	private Bible memorizedBible;
	private Long notedVerseId;
}
