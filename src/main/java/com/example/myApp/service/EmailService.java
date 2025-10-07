package com.example.myApp.service;

import java.util.Random;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.myApp.model.User;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {

	private final JavaMailSender javaMailSender;
	private final UserService uService;
	private final PasswordEncoder passwordEncoder;
	

	public StringBuilder generateRandomPassword() {
	    Random random = new Random();
	    StringBuilder password = new StringBuilder(15);
	    final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
	    final String LOWER = "abcdefghijklmnopqrstuvwxyz";
	    final String DIGITS = "0123456789";
	    final String SPECIAL = "~!@#$%^&*()-_=+[]{};:,.<>?";

	    String[] options = {UPPER, LOWER, DIGITS, SPECIAL};

	    for (int i = 0; i < 15; i++) {
	        String chosenOption = options[random.nextInt(options.length)];
	        password.append(chosenOption.charAt(random.nextInt(chosenOption.length())));
	    }
	    return password;
	}

	
	public void sendEmail(String userId) {
		User user = uService.findUserById(userId);
		SimpleMailMessage message = new SimpleMailMessage();
		StringBuilder password = generateRandomPassword();
		String newPassword = password.toString();
		user.setPassword(passwordEncoder.encode(newPassword));
		user.setTemporaryPassword(true);
		uService.save(user);
		
		String mailContent = user.getName() 
				+ "님의 임시비밀번호는 " + newPassword + "입니다.";
		String title = user.getName() + "님의 임시비밀번호 발급";
		message.setTo(user.getEmail());
		message.setSubject(title);
		message.setText(mailContent);
		
		javaMailSender.send(message);
	}
}
