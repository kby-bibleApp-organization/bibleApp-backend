package com.example.myApp.dto.readingoverview;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookProgressSummaryDto {
	private float progressRate;
	private String book;
}
