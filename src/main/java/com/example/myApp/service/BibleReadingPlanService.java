package com.example.myApp.service;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.myApp.dto.plan.BibleReadingPlanResponseDTO;
import com.example.myApp.dto.plan.ReadingPlanRequestDTO;
import com.example.myApp.model.Bible;
import com.example.myApp.model.BibleReadingPlan;
import com.example.myApp.model.User;
import com.example.myApp.repository.BibleReadingPlanRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BibleReadingPlanService {
	
	private final BibleReadingPlanRepository bibleReadingPlanRepository;
	private final BibleService bibleService;
	
	@Transactional
	public BibleReadingPlanResponseDTO makeReadingPlan(ReadingPlanRequestDTO readingPlanRequest,
			User user) {
		
		Bible startVerse = bibleService.findVerse(readingPlanRequest.getStartBibleVerse().getBook(),
												 readingPlanRequest.getStartBibleVerse().getChapter(),
												 readingPlanRequest.getStartBibleVerse().getVerse());
		if(startVerse == null) throw new IllegalArgumentException("시작 성경 구절을 찾을 수 없습니다.");
		Bible endVerse = bibleService.findVerse(readingPlanRequest.getEndBibleVerse().getBook(), 
												readingPlanRequest.getEndBibleVerse().getChapter(), 
												readingPlanRequest.getEndBibleVerse().getVerse());
		if(endVerse == null) throw new IllegalArgumentException("마지막 성경 구절을 찾을 수 없습니다.");
		String description = readingPlanRequest.getDescription();
		LocalDateTime scheduledDate = readingPlanRequest.getScheduledDate();
		BibleReadingPlan plan = BibleReadingPlan.builder().
												description(description).
												startVerse(startVerse).
												endVerse(endVerse).
												scheduledDate(scheduledDate).
												user(user).build();
		BibleReadingPlan savedPlan =  bibleReadingPlanRepository.save(plan);
		return new BibleReadingPlanResponseDTO(savedPlan);
	}
	
	public Page<BibleReadingPlanResponseDTO> getUserReadingPlan(User user,Pageable pageable) {
	    
	    Page<BibleReadingPlan> plans = bibleReadingPlanRepository.findByUser(user,pageable);
	    
	    return plans.map(BibleReadingPlanResponseDTO :: new);
	}
	//description으로 필터링
	public Page<BibleReadingPlanResponseDTO> filteredReadingPlan(User user,
			Pageable pageable,
			String description) {
		Page<BibleReadingPlan> filteredPlans = bibleReadingPlanRepository.findByUserAndDescriptionContaining(user, 
				description,pageable);
		return filteredPlans.map(BibleReadingPlanResponseDTO :: new);
	}
	
	
	@Transactional
	public BibleReadingPlanResponseDTO updateReadingPlan(ReadingPlanRequestDTO rPlanRequestDTO
		,User user) {
		Bible updatedStartVerse = bibleService.findVerse(rPlanRequestDTO.getStartBibleVerse().getBook(), 
												rPlanRequestDTO.getStartBibleVerse().getChapter(),
												rPlanRequestDTO.getStartBibleVerse().getVerse());
		if(updatedStartVerse == null) throw new IllegalArgumentException("해당 구절은 존재하지 않습니다.");
		Bible updatedEndVerse = bibleService.findVerse(rPlanRequestDTO.getEndBibleVerse().getBook(),
											rPlanRequestDTO.getEndBibleVerse().getChapter()
											, rPlanRequestDTO.getEndBibleVerse().getVerse());
		if(updatedEndVerse == null) throw new IllegalArgumentException("해당 구절은 존재하지 않습니다.");
		
		BibleReadingPlan plan = bibleReadingPlanRepository.findById(rPlanRequestDTO.getPlanId()).
				orElseThrow(()->new IllegalArgumentException("해당계획이 존재하지 않습니다."));
		plan.setModifiedDate(LocalDateTime.now());
		plan.setStartVerse(updatedStartVerse);
		plan.setDescription(rPlanRequestDTO.getDescription());
		plan.setScheduledDate(rPlanRequestDTO.getScheduledDate());
		plan.setEndVerse(updatedEndVerse);
		
		return new BibleReadingPlanResponseDTO(plan);
	}
	
	@Transactional
	public void deleteBibleReadingPlan(Long planId,User user) {
		BibleReadingPlan plan = bibleReadingPlanRepository.findByIdAndUser(planId, user)
								.orElseThrow(()-> new IllegalArgumentException("삭제할려고 하는 계획이 존재하지 않습니다."));
		bibleReadingPlanRepository.delete(plan);
	}
	
	@Transactional(readOnly = true)
	public Page<BibleReadingPlanResponseDTO> getReadingPlanStatus(User user,Pageable pageable) {
		Page<BibleReadingPlan> readingPlanStatus 
			= bibleReadingPlanRepository.findByUserAndScheduledDateAfter(user, LocalDateTime.now(),pageable);
		return readingPlanStatus.map(BibleReadingPlanResponseDTO :: new);
	}
	//description으로 필터링
	public Page<BibleReadingPlanResponseDTO> filteredReadingPlanStatus(User user,Pageable pageable,
			String description) {
		Page<BibleReadingPlan> filteredPlanStatus = 
				bibleReadingPlanRepository.findByUserAndDescriptionContainingAndScheduledDateAfter(
						user, 
						LocalDateTime.now(), 
						pageable, 
						description);
		return filteredPlanStatus.map(BibleReadingPlanResponseDTO :: new);
	}
	


}
