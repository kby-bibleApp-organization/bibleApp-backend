package com.example.myApp.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.myApp.dto.user.UserLoginRequest;
import com.example.myApp.dto.user.UserLoginResponseDTO;
import com.example.myApp.dto.user.UserSignUpRequest;
import com.example.myApp.dto.user.UserSignUpResponse;
import com.example.myApp.model.User;
import com.example.myApp.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/bibleApi/auth")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;
	
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody UserLoginRequest userLoginRequest){
		try {
			UserLoginResponseDTO userLoginResponseDTO = userService.login(userLoginRequest);
			return ResponseEntity.ok(userLoginResponseDTO);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}
	
	@PostMapping("/signUp")
	public ResponseEntity<?> signUp(@RequestBody UserSignUpRequest userSignUpRequest){
		try {
			UserSignUpResponse user = userService.signUp(userSignUpRequest);
			return ResponseEntity.ok(user);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}
	
	@GetMapping("/find")
	public ResponseEntity<?> getUserForChangingInformation(@AuthenticationPrincipal User user){
		try {
			UserSignUpResponse response = userService.getUserForChangingInformation(user);
			return ResponseEntity.ok(response);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@PutMapping("/update/information")
	public ResponseEntity<?> updateUserInformation(@RequestBody UserSignUpRequest uSignUpRequest
			,@AuthenticationPrincipal User user){
		try {
			UserSignUpResponse updateUser = userService.updateUserInformation(uSignUpRequest,user);
			return ResponseEntity.ok(updateUser);
		}catch(IllegalArgumentException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
		}
	}
	
	@PutMapping("/update/password")
	public ResponseEntity<?> updateUserPassword(@RequestBody UserSignUpRequest uSignUpRequest,User user){
		try {
			UserSignUpResponse updatedUser = userService.updateUserPassword(uSignUpRequest,user);
			return ResponseEntity.ok(updatedUser);
		}catch (Exception e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage()); 
		}
	}
	
	
	
		
}
