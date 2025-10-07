package com.example.myApp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.myApp.model.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

	public List<Comment> findByPost_Id(Long postId);
}
