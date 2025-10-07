package com.example.myApp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.myApp.service.EmailService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bibleApi/email")
public class EmailController {

	private final EmailService emailService;
	
	@PostMapping("/send/{userId}")
	public ResponseEntity<?> sendEmail(@PathVariable("userId") String userId){
		try {
			emailService.sendEmail(userId);
			return ResponseEntity.ok("메일성공적으로 보냄");
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
	}
}
