package com.example.myApp.dto.user;

import java.util.List;

import com.example.myApp.model.User;

import lombok.Getter;

@Getter
public class UserSignUpResponse {

	String usId;
	String password;
	String name;
	String gender;
	Long age;
	String email;
	List<String> roles;
	public UserSignUpResponse(User  user){
		this.usId = user.getUsId();
		this.password = user.getPassword();
		this.name = user.getName();
		this.gender = user.getGender();
		this.email = user.getEmail();
		this.roles = user.getRoleNames();
		this.age = user.getAge();
	}
}
