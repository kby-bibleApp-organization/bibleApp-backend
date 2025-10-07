package com.example.myApp.controller;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.myApp.dto.readingoverview.BibleReadingSaveRequest;
import com.example.myApp.dto.readingoverview.BibleReadingSaveResponse;
import com.example.myApp.dto.readingoverview.BookProgressSummaryDto;
import com.example.myApp.dto.readingoverview.MonthlyStatsProjection;
import com.example.myApp.dto.readingoverview.WeeklyStatsProjection;
import com.example.myApp.dto.readingoverview.YearlyStatsProjection;
import com.example.myApp.model.User;
import com.example.myApp.service.BibleReadingOverViewService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/bibleApi/reading")
@RequiredArgsConstructor
@Slf4j
public class BibleReadingOverviewController {
	
	private final BibleReadingOverViewService bOverViewService;
	
	@PostMapping("/record")
	public ResponseEntity<?> saveReadingRecord(@RequestBody BibleReadingSaveRequest bRequest,
			@AuthenticationPrincipal User user){
		try {
			BibleReadingSaveResponse response = bOverViewService.saveReadingRecord(bRequest, user);
			return ResponseEntity.status(HttpStatus.CREATED).body(response);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}
	
	@GetMapping("/record")
	public ResponseEntity<?> retrieveReadingRecords(@RequestParam(value="page",defaultValue = "0") int page,
			@RequestParam(value="size",defaultValue = "6") int size,
			@AuthenticationPrincipal User user){
		try {
			Pageable pageable = PageRequest.of(page, size,Sort.by("recordedDate").descending());
			Page<BibleReadingSaveResponse> response = bOverViewService.getReadingRecords(user, pageable);
			return ResponseEntity.ok(response);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
		
	}
	
	@GetMapping("/progress/summary")
	public ResponseEntity<?> getProgressSummaryPerBible(@AuthenticationPrincipal User user,
			@PageableDefault(size = 6, sort = "bookName")Pageable pageable){
		try {
			Page<BookProgressSummaryDto> summaryPage = bOverViewService.getOverallProgessSummaryPerBible(user, pageable);
			return ResponseEntity.ok(summaryPage);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@GetMapping("/record/stats/weekly")
	public ResponseEntity<?> getWeeklyStats(Pageable pageable,
			@AuthenticationPrincipal User user){
		if (user == null) {
            log.error("[getWeeklyStats] @AuthenticationPrincipal로 주입된 User 객체가 null입니다.");
        } else {
            log.info("Controller [getWeeklyStats] 현재 인증된 사용자 ID: {}", user.getUsId());
        }
		
		try {
			Page<WeeklyStatsProjection> weeklyStats = bOverViewService.getWeekStats(pageable, user);
			return ResponseEntity.ok(weeklyStats);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@GetMapping("/record/stats/monthly")
	public ResponseEntity<?> getMonthlyStats(Pageable pageable,
			@AuthenticationPrincipal User user){
		try {
			Page<MonthlyStatsProjection> monthlyStats = bOverViewService.getMonthlyStats(pageable, user);
			return ResponseEntity.ok(monthlyStats);
		}catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@GetMapping("/record/stats/yearly")
	public ResponseEntity<?> getYearlyStats(Pageable pageble,
			@AuthenticationPrincipal User user){
		try {
			Page<YearlyStatsProjection> yearlyStats = bOverViewService.getYearlyStats(pageble, user);
			return ResponseEntity.ok(yearlyStats);
		}catch (IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}

	@GetMapping("/record/stats/weekly/debug")
	public ResponseEntity<String> getWeeklyStatsDebug(Pageable pageable) {
        // 2. System.out.println 대신 log.info() 사용
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null) {
			log.info("### 컨트롤러 시점: Authentication 객체가 null입니다.");
			return ResponseEntity.ok("Authentication is null");
		}

		log.info("======================================================");
		Object principal = authentication.getPrincipal();
		log.info("### Principal 객체: {}", principal);
		log.info("### Principal 객체의 클래스 타입: {}", principal.getClass().getName());
		log.info("======================================================");

		return ResponseEntity.ok("Debug output printed to console via Logger.");
	}
	
	

}
