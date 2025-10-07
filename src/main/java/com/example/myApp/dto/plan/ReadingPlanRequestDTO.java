package com.example.myApp.dto.plan;

import java.time.LocalDateTime;

import com.example.myApp.model.Bible;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReadingPlanRequestDTO {
    //private String usId;
    private Bible startBibleVerse;
    private Bible endBibleVerse;
    private String description;
    //private LocalDate createdDate;
    private Long planId;
    private LocalDateTime scheduledDate;
}
