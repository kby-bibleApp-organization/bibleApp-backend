package com.example.myApp.dto.readingoverview;

public record WeeklyStatsProjection(
	    Long year,
	    Long month,
	    Long weekOfMonth,
	    Long totalCount
	) {}
