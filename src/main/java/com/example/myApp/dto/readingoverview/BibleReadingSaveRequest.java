package com.example.myApp.dto.readingoverview;

import com.example.myApp.model.Bible;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class BibleReadingSaveRequest {

	private Bible startBible;
	private Bible endBible;
}
