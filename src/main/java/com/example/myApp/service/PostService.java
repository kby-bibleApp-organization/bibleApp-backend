package com.example.myApp.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.example.myApp.dto.post.PostRequestDTO;
import com.example.myApp.dto.post.PostResponseDTO;
import com.example.myApp.model.Post;
import com.example.myApp.model.User;
import com.example.myApp.repository.PostLikeRespository;
import com.example.myApp.repository.PostRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PostService {

	private final PostRepository postRepository;
	private final PostLikeRespository pLikeRespository;
	
	@Transactional
	public PostResponseDTO createPost(PostRequestDTO  pRequestDTO, User user) {
		
		String writtenContent = pRequestDTO.getContent();
		String title = pRequestDTO.getTitle();
		if(!StringUtils.hasText(writtenContent) || !StringUtils.hasText(title)) {
			throw new IllegalArgumentException("writtenContent 또는 title이 존재하지 않습니다.");
		}
		
		Post post = Post.builder()
						  .content(writtenContent)
						  .title(title)
						  .user(user)
						  .build();
		Post newPost = postRepository.save(post);
		return new PostResponseDTO(newPost);
	}
	
	@Transactional
	public PostResponseDTO updatePost(PostRequestDTO pRequestDTO, User user) {
		String updateContent = pRequestDTO.getContent();
		String updatedTitle = pRequestDTO.getTitle();
		Post selectedPost = postRepository.findById(pRequestDTO.getId())
				.orElseThrow(() -> new IllegalArgumentException("해당 게시글은 존재하지 않습니다."));
		if(!selectedPost.getUser().getUsId().equals(user.getUsId())) {
			throw new AccessDeniedException("사용자 불일치로 접근 못함");
		}
		
		selectedPost.setContent(updateContent);
		selectedPost.setTitle(updatedTitle);
		return new PostResponseDTO(selectedPost);
		
	}
	
	@Transactional
	public void deletePost(Long postId, User user) {
		Post selectedPost = postRepository.findById(postId)
				.orElseThrow(() -> new IllegalArgumentException("해당 게시글은 존재하지 않습니다."));
		
		if(!selectedPost.getUser().getUsId().equals(user.getUsId())) {
			throw new AccessDeniedException("사용자 불일치로 접근 못함");
		}
		postRepository.delete(selectedPost);
	}
	
	@Transactional(readOnly = true)
	public Page<PostResponseDTO> retrievePosts(Pageable pageable){
		Page<Post> posts = postRepository.findAll(pageable);
		if (posts.isEmpty()) {
	        return Page.empty(pageable);
	    }
		List<Post> postList = posts.getContent();
		Map<Long,Long> likeCountMap = pLikeRespository.countLikesByPostIn(postList)
													  .stream()
													  .collect(Collectors.toMap(o -> (Long) o[0], o -> (Long) o[1]));
	    return posts.map(post -> {
	        Long likeCount = likeCountMap.getOrDefault(post.getId(), 0L);
	        return new PostResponseDTO(post, likeCount);
	    });
		
	}
	
	@Transactional(readOnly = true)
	public Page<PostResponseDTO> filteredPosts(String title,User user,Pageable pageable) {
		String userName = user.getName();
		Page<Post> filteredPosts = postRepository.findByUser_NameContainingAndTitleContaining(userName, title, pageable);
		List<Post> filteredPostList = filteredPosts.getContent();
		Map<Long,Long> likeCountMap = pLikeRespository.countLikesByPostIn(filteredPostList)
													  .stream()
													  .collect(Collectors.toMap(o -> (Long) o[0], o -> (Long) o[1]));
		
		
		return filteredPosts.map(post ->{
			Long likeCount = likeCountMap.getOrDefault(post.getId(),0L);
			return new PostResponseDTO(post, likeCount);
		});
	}
}
