package com.example.myApp.dto.plan;

import java.time.LocalDateTime;

import com.example.myApp.model.BibleReadingPlan;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@AllArgsConstructor
public class BibleReadingPlanResponseDTO {
    private String description;
    private String startBook;
    private Long startChapter;
    private Long startVerse;
    private String endBook;
    private Long endChapter;
    private Long endVerse;
    private Long id;
    private LocalDateTime scheduledDate;
    
    public BibleReadingPlanResponseDTO(BibleReadingPlan plan){
    	this.id = plan.getId();
    	this.description = plan.getDescription();
    	this.startBook = plan.getStartVerse().getBook();
    	this.startChapter = plan.getStartVerse().getChapter();
    	this.startVerse = plan.getStartVerse().getVerse();
    	this.endBook = plan.getEndVerse().getBook();
    	this.endChapter = plan.getEndVerse().getChapter();
    	this.endVerse = plan.getEndVerse().getVerse();
    	this.scheduledDate = plan.getScheduledDate();
    }
}

