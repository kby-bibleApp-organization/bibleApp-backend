package com.example.myApp.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.myApp.model.BibleReadingPlan;
import com.example.myApp.model.User;

public interface BibleReadingPlanRepository extends JpaRepository<BibleReadingPlan, Long> {

	public Page<BibleReadingPlan> findByUser(User user,Pageable pageable);
	public Page<BibleReadingPlan> findByUserAndDescriptionContaining(User user,String description,Pageable pageable);
	public Optional<BibleReadingPlan> findById(Long id);
	public Optional<BibleReadingPlan> findByIdAndUser(Long id,User user);
	public Page<BibleReadingPlan> findByUserAndScheduledDateAfter(User user,LocalDateTime now,Pageable pageable);
	public Page<BibleReadingPlan> findByUserAndDescriptionContainingAndScheduledDateAfter(User user,
					LocalDateTime now,Pageable pageable, String description);
}
