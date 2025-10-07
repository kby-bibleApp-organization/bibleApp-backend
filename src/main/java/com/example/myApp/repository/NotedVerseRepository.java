package com.example.myApp.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.myApp.model.NotedVerse;
import com.example.myApp.model.User;

public interface NotedVerseRepository extends JpaRepository<NotedVerse, Long> {

	public Page<NotedVerse> findByUser(User user,Pageable pageable);
	public Optional<NotedVerse> findByUserAndId(User user, Long id);
	public Page<NotedVerse> findByUserAndBibleBookContaining(User user,String book,Pageable pageable);
}
