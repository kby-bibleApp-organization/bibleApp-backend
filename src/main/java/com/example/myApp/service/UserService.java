package com.example.myApp.service;

import java.util.Collections;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.myApp.dto.user.UserLoginRequest;
import com.example.myApp.dto.user.UserLoginResponseDTO;
import com.example.myApp.dto.user.UserSignUpRequest;
import com.example.myApp.dto.user.UserSignUpResponse;
import com.example.myApp.model.Role;
import com.example.myApp.model.User;
import com.example.myApp.repository.UserRepository;
import com.example.myApp.util.JwtUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService{
	
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;
	
	@Transactional
	public UserSignUpResponse signUp(UserSignUpRequest userRequestDTO) {
		
		String encondedPassword = passwordEncoder.encode(userRequestDTO.getPassword());
		String userName = userRequestDTO.getName();
		String gender = userRequestDTO.getGender();
		Long age = userRequestDTO.getAge();
		String email = userRequestDTO.getEmail();
		
		User user = User.builder()
					.usId(userRequestDTO.getUsId())
					.password(encondedPassword)
					.name(userName)
					.gender(gender)
					.age(age)
					.email(email)
					.roles(Collections.singleton(Role.USER))
					.build();
				
		User newUser =  save(user);
		return new UserSignUpResponse(newUser);
	}
	
	public User findUserById(String usId) {
		return userRepository.findByUsId(usId)
		        .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다. ID: " + usId));
	}
	
	public UserLoginResponseDTO login(UserLoginRequest userRequestDTO) {
		
		User user = findUserById(userRequestDTO.getUsId());
		
		if(user == null)throw new IllegalArgumentException("사용자를 찾을 수 없습니다");
		
		if(!passwordEncoder.matches(userRequestDTO.getPassword(), user.getPassword())) {
			throw new IllegalArgumentException("비밀번호 일치하지 않습니다.");
		}
		
		String token = jwtUtil.createAccessToken(user.getUsId(),user.getRoleNames(),user.isTemporaryPassword());
		if(user.isTemporaryPassword()) {
			return new UserLoginResponseDTO(token, UserLoginResponseDTO.LoginStatus.FORCE_PASSWORD_CHANGE);
		}else {
			return new UserLoginResponseDTO(token,UserLoginResponseDTO.LoginStatus.SUCCESS);
		}
	}
	
	@Transactional
	public UserSignUpResponse updateUserPassword(UserSignUpRequest uSignUpRequest,User user) {
		String password = uSignUpRequest.getPassword();
		user.setPassword(passwordEncoder.encode(password));
		user.setTemporaryPassword(false);
		return new UserSignUpResponse(user);
	}
	
	@Transactional
	public UserSignUpResponse updateUserInformation(UserSignUpRequest uSignUpRequest,User user) {
		user.setAge(uSignUpRequest.getAge());
		user.setGender(uSignUpRequest.getGender());
		user.setEmail(uSignUpRequest.getEmail());
		user.setName(uSignUpRequest.getName());
		User updatedUser = save(user);
		return new UserSignUpResponse(updatedUser);
	}
	//개인정보 변경하기 전 기존 정보 불러오는 로직 user 객체 가져온뒤 객체분해 통해 필요한 정보 표시할 예정
	@Transactional(readOnly = true)
	public UserSignUpResponse getUserForChangingInformation(User user) {
		return new UserSignUpResponse(user);
	}
	
	@Override
	public UserDetails loadUserByUsername(String usId) throws UsernameNotFoundException {
        // DB에서 사용자 정보를 조회하여 우리가 만든 User 객체를 그대로 반환합니다.
        return userRepository.findByUsId(usId)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + usId));
    }
	
    public User save(User user) {
        return userRepository.save(user);
    } 
	
}
