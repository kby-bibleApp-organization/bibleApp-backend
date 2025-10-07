package com.example.myApp.dto.user;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserSignUpRequest {

	private String usId;
	private String password;
	private String name;
	private String gender;
	private Long age;
	private String email;
}
