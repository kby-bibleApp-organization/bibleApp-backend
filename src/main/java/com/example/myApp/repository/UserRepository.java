package com.example.myApp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.myApp.model.User;

public interface UserRepository  extends JpaRepository<User, Long>{
	
	public Optional<User> findByUsId(String usId);
	

}
