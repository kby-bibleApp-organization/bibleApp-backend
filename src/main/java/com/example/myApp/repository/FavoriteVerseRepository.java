package com.example.myApp.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.myApp.model.Bible;
import com.example.myApp.model.FavoriteVerse;
import com.example.myApp.model.User;

public interface FavoriteVerseRepository extends JpaRepository<FavoriteVerse, Long> {
	
	public Page<FavoriteVerse> findByUser(User user,Pageable pageable);
	public Optional<FavoriteVerse> findByUserAndId(User user, Long id);
	public Optional<FavoriteVerse> findByUserAndBible(User user, Bible bible);
	public Page<FavoriteVerse> findByUserAndBibleBookContaining(User user,String book,Pageable pageable);
}
