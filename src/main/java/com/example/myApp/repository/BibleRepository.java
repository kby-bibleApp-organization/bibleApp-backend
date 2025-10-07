package com.example.myApp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.myApp.model.Bible;

public interface BibleRepository extends JpaRepository<Bible, Long> {

	public Bible findByBookAndChapterAndVerse(String book,Long chapter,Long verse);
	public List<Bible> findByBookAndChapter(String book,Long chapter);
	 
	@Query("SELECT COUNT(DISTINCT b.chapter) FROM Bible b WHERE b.book = :book")
	long countDistinctChapterByBook(@Param("book") String book);
	
	long countByBook(String book);
	
	@Query("SELECT b.id FROM Bible b WHERE b.book = :book AND b.id BETWEEN :startId AND :endId")
    List<Long> findIdsByBookAndIdBetween(@Param("book") String book, @Param("startId") Long startId, @Param("endId") Long endId);
	
	@Query("SELECT DISTINCT b.book FROM Bible b")
    List<String> findAllDistinctBookNames();
}
