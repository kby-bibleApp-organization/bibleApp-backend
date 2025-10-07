package com.example.myApp.dto.user;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserLoginResponseDTO {

	private String accessToken;
	private LoginStatus status;	
	
	 public enum LoginStatus {
        SUCCESS,               
        FORCE_PASSWORD_CHANGE
    }
}
