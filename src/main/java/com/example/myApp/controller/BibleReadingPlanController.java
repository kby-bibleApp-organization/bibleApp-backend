package com.example.myApp.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.myApp.dto.plan.BibleReadingPlanResponseDTO;
import com.example.myApp.dto.plan.ReadingPlanRequestDTO;
import com.example.myApp.model.User;
import com.example.myApp.service.BibleReadingPlanService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/bibleApi/reading_bible_plan")
@RequiredArgsConstructor
public class BibleReadingPlanController {

	private final BibleReadingPlanService bibleReadingPlanService;
	
	@PostMapping
	public ResponseEntity<?> makeBibleReadingPlan(@RequestBody ReadingPlanRequestDTO rPlanRequestDTO,
			@AuthenticationPrincipal User user){
		try {
			 BibleReadingPlanResponseDTO rPlan = bibleReadingPlanService.makeReadingPlan(rPlanRequestDTO,user);
			 return ResponseEntity.status(HttpStatus.CREATED).body(rPlan);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}
	
	@GetMapping
	public ResponseEntity<?> getUserReadingPlan(@AuthenticationPrincipal User user,
			@RequestParam(value="page",defaultValue = "0") int page,
			@RequestParam(value="size",defaultValue = "6") int size){
		try {
			Pageable pageable = PageRequest.of(page, size,Sort.by("createdDate").descending());
			Page<BibleReadingPlanResponseDTO> plans = bibleReadingPlanService.getUserReadingPlan(user,pageable);
			return ResponseEntity.ok(plans);			
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@GetMapping("/filter")
	public ResponseEntity<?> filteredUserReadingPlan(@AuthenticationPrincipal User user,
			@RequestParam(value="page",defaultValue = "0") int page,
			@RequestParam(value="size",defaultValue = "6") int size,
			@RequestParam("description") String description){
		try {
			Pageable pageable = PageRequest.of(page, size,Sort.by("createdDate").descending());
			Page<BibleReadingPlanResponseDTO> filterdPlans = 
					bibleReadingPlanService.filteredReadingPlan(user, pageable, description);
			return ResponseEntity.ok(filterdPlans);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@DeleteMapping("/{planId}")
	public ResponseEntity<?> deleteReadingPlan(@PathVariable("planId") Long planId,
			@AuthenticationPrincipal User user){
		try {
			bibleReadingPlanService.deleteBibleReadingPlan(planId,user);
			return ResponseEntity.noContent().build();
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}	
	
	@PutMapping
	public ResponseEntity<?> updateReadingPlan(@RequestBody ReadingPlanRequestDTO rPlanRequestDTO,
			@AuthenticationPrincipal User user){
		try {
			BibleReadingPlanResponseDTO planResponseDTO = bibleReadingPlanService.updateReadingPlan(rPlanRequestDTO,user);
			return ResponseEntity.ok(planResponseDTO);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("데이터 형식 오류");
		}
	}
	
	@GetMapping("/scheuduledReadingPlan")
	public ResponseEntity<?> getScheduledReadingPlan(@AuthenticationPrincipal User user,
			@RequestParam(value="page",defaultValue = "0") int page,
			@RequestParam(value="size",defaultValue = "6") int size){
		try {
			Pageable pageable = PageRequest.of(page, size,Sort.by("createdDate").descending());
			Page<BibleReadingPlanResponseDTO> scheduledReadingPlan
				 = bibleReadingPlanService.getReadingPlanStatus(user,pageable);
			return ResponseEntity.ok(scheduledReadingPlan);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@GetMapping("/scheuduledReadingPlan/filter")
	public ResponseEntity<?> filteredScheduledReadingPlan(@AuthenticationPrincipal User user,
			@RequestParam(value="page",defaultValue = "0")int page,
			@RequestParam(value="size",defaultValue = "6")int size,
			@RequestParam("description")String description){
		try {
			Pageable pageable = PageRequest.of(page, size,Sort.by("createdDate").descending());
			Page<BibleReadingPlanResponseDTO> filteredReadingStatus = 
					bibleReadingPlanService.filteredReadingPlanStatus(user, pageable, description);
			return ResponseEntity.ok(filteredReadingStatus);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	
}
