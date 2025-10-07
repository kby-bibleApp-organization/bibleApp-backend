package com.example.myApp.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.myApp.dto.post.like.LikeResponseDTO;
import com.example.myApp.model.Post;
import com.example.myApp.model.PostLike;
import com.example.myApp.model.User;
import com.example.myApp.repository.PostLikeRespository;
import com.example.myApp.repository.PostRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LikeService {

	private final PostLikeRespository pLikeRespository;
	private final PostRepository pRepository;
	@Transactional
	public LikeResponseDTO toggleLike(User user, Long postId) {
		Post post = pRepository.findById(postId)
									.orElseThrow(()-> 
									new IllegalArgumentException("해당 게시글은 존재하지 않습니다."));
		Optional<PostLike> postLikeOptional = pLikeRespository.findByUserAndPost(user, post);
		boolean isLiked;
		if(postLikeOptional.isPresent()) {
			pLikeRespository.delete(postLikeOptional.get());
			isLiked = false;
		}else {
			PostLike newPostLike = PostLike.builder()
					    				   .user(user)
					    				   .post(post)
					    				   .build();
			pLikeRespository.save(newPostLike);
			isLiked = true;
		}
		long likeCount = pLikeRespository.countByPost(post);
		return new LikeResponseDTO(isLiked, likeCount);
	}
	
	
}
