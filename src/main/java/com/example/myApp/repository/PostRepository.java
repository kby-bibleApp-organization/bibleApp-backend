package com.example.myApp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.myApp.model.Post;

public interface PostRepository extends JpaRepository<Post, Long> {

	public Page<Post> findByUser_NameContainingAndTitleContaining(String name,String title,Pageable pageable);
	public Page<Post> findAll(Pageable pageable);
}
