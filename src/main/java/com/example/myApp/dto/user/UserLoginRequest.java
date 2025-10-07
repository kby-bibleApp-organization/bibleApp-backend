package com.example.myApp.dto.user;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserLoginRequest {

	private String usId;
	private String password;
}
