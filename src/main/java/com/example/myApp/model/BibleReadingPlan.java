package com.example.myApp.model; // 패키지 경로는 실제 프로젝트에 맞게 수정하세요.

import java.time.LocalDateTime;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EntityListeners(AuditingEntityListener.class)
public class BibleReadingPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "plan_id")
    private Long id;

    @Lob
    private String description;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "start_bible_id", nullable = false)
    private Bible startVerse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "end_bible_id", nullable = false)
    private Bible endVerse;
    
    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdDate;
    
    @Column
    private LocalDateTime scheduledDate;

    private LocalDateTime modifiedDate;
    
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT false")
    private boolean isCompleted;
}