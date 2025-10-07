package com.example.myApp.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.myApp.dto.readingoverview.BibleReadingSaveRequest;
import com.example.myApp.dto.readingoverview.BibleReadingSaveResponse;
import com.example.myApp.dto.readingoverview.BookProgressSummaryDto;
import com.example.myApp.dto.readingoverview.MonthlyStatsProjection;
import com.example.myApp.dto.readingoverview.WeeklyStatsProjection;
import com.example.myApp.dto.readingoverview.YearlyStatsProjection;
import com.example.myApp.model.Bible;
import com.example.myApp.model.BibleReadingOverView;
import com.example.myApp.model.User;
import com.example.myApp.repository.BibleReadingOverviewRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class BibleReadingOverViewService {

	private final BibleService bibleService;
	private final BibleReadingOverviewRepository bReadingOverviewRepository;
	
	@Transactional
	public BibleReadingSaveResponse saveReadingRecord(BibleReadingSaveRequest bibleReadingSaveRequest,
			User user) {
		Bible startBible = bibleService.findVerse(bibleReadingSaveRequest.getStartBible().getBook(), 
									bibleReadingSaveRequest.getStartBible().getChapter(),
									bibleReadingSaveRequest.getStartBible().getVerse());
		if(startBible == null) throw new IllegalArgumentException("찾으시는 시작 구절 존재"
				+ "하지 않습니다.");
		Bible endBible = bibleService.findVerse(bibleReadingSaveRequest.getEndBible().getBook(), 
									  bibleReadingSaveRequest.getEndBible().getChapter(), 
									  bibleReadingSaveRequest.getEndBible().getVerse());
		if(endBible == null) throw new IllegalArgumentException("찾으시는 마지막 구절이 존재하지 않습니다.");
		
		BibleReadingOverView readingRecord = BibleReadingOverView.builder()
																 .startVerse(startBible)
																 .endVerse(endBible)
																 .user(user)
																 .build();
		BibleReadingOverView newRecord = bReadingOverviewRepository.save(readingRecord);
		return new BibleReadingSaveResponse(newRecord);
	}
	
	@Transactional(readOnly = true)
	public Page<BibleReadingSaveResponse> getReadingRecords(User user, Pageable pageable){
		Page<BibleReadingOverView> records = bReadingOverviewRepository.findByUser(user,pageable);
		  return records.map(BibleReadingSaveResponse::new);
	}
	
	@Transactional(readOnly = true)
	public float calculateReadingProgess(User user,String book) {
		long totalVersesInBook = bibleService.countByBook(book);
		
		if(totalVersesInBook == 0) {
			return 0.0f;
		}
		
		List<BibleReadingOverView> overviews = 
				bReadingOverviewRepository.findAllByUserAndStartVerse_Book(user, book);
		
		Set<Long> readVerseIds = new HashSet<>();
		
		overviews.forEach(overview ->{
			Long startId = overview.getStartVerse().getId();
			Long endId = overview.getEndVerse().getId();
			List<Long> idsInRange = bibleService.findIdsByBookAndIdBetween(book, startId, endId);
			readVerseIds.addAll(idsInRange);
		});
		
		int uniqueReadVerseCount = readVerseIds.size();
		float percent = ((float) uniqueReadVerseCount / totalVersesInBook) * 100.0f;
		return Math.round(percent * 100) / 100.0f;
	}
	
	public Map<String, Float> getUserProgress(User user){
		List<String> readBookNames = bReadingOverviewRepository.findDistinctBooksByUser(user);
		Map<String,Float> progressMap = new HashMap<>();
		readBookNames.forEach(bookName ->{
			float percentage = calculateReadingProgess(user, bookName);
			progressMap.put(bookName, percentage);
		});
		return progressMap;
	}
	
	@Transactional(readOnly = true)
	public Page<BookProgressSummaryDto> getOverallProgessSummaryPerBible(User user, Pageable pageable){
		List<String> allBookNames = bibleService.findAllDistinctBookNames();
		Map<String,Float> userProgressMap = getUserProgress(user);
		
		List<BookProgressSummaryDto> summaryList = new ArrayList<>();
		allBookNames.forEach(bookName ->{
			float percentage = userProgressMap.getOrDefault(bookName, 0.0f);
			summaryList.add(new BookProgressSummaryDto(percentage, bookName));
		});
		
		int start = (int) pageable.getOffset();
		int end = Math.min((start + pageable.getPageSize()), summaryList.size());
		
		if (summaryList.isEmpty() || start > end) {
	        return new PageImpl<>(Collections.emptyList(), pageable, summaryList.size());
	    }
		
		List<BookProgressSummaryDto> pagedList = summaryList.subList(start, end);
        return new PageImpl<>(pagedList, pageable, summaryList.size());
	}
	
	@Transactional(readOnly = true)
    public Page<WeeklyStatsProjection> getWeekStats(Pageable pageable, User user) {
        if (user == null || user.getRegdate() == null) {
            // 예외 처리 또는 비어있는 페이지 반환
            log.error("[getWeekStats] User 또는 사용자의 가입일(regdate)이 null입니다.");
            return Page.empty(pageable);
        }
        // findWeeklyStatsWithZeros 메서드를 호출하며 regdate를 추가로 전달합니다.
        return bReadingOverviewRepository.findWeeklyStatsWithZeros(pageable, user.getUsId(), user.getRegdate());
    }

    /**
     * 월별 통계를 조회합니다. (활동 없는 월 포함)
     */
    @Transactional(readOnly = true)
    public Page<MonthlyStatsProjection> getMonthlyStats(Pageable pageable, User user) {
        if (user == null || user.getRegdate() == null) {
            log.error("[getMonthlyStats] User 또는 사용자의 가입일(regdate)이 null입니다.");
            return Page.empty(pageable);
        }
        // findMonthlyStatsWithZeros 메서드를 호출하며 regdate를 추가로 전달합니다.
        return bReadingOverviewRepository.findMonthlyStatsWithZeros(pageable, user.getUsId(), user.getRegdate());
    }

    @Transactional(readOnly = true)
    public Page<YearlyStatsProjection> getYearlyStats(Pageable pageable, User user) {
        if (user == null || user.getRegdate() == null) {
            log.error("[getYearlyStats] User 또는 사용자의 가입일(regdate)이 null입니다.");
            return Page.empty(pageable);
        }
        // findYearlyStatsWithZeros 메서드를 호출하며 regdate를 추가로 전달합니다.
        return bReadingOverviewRepository.findYearlyStatsWithZeros(pageable, user.getUsId(), user.getRegdate());
    }

}
