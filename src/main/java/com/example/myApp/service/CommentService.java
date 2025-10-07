package com.example.myApp.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.myApp.dto.comment.CommentRequesetDTO;
import com.example.myApp.dto.comment.CommentResponseDTO;
import com.example.myApp.model.Comment;
import com.example.myApp.model.Post;
import com.example.myApp.model.User;
import com.example.myApp.repository.CommentRepository;
import com.example.myApp.repository.PostRepository;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class CommentService {

	private final CommentRepository commentRepository;
	private final PostRepository postRepository;
	
	@Transactional
	public CommentResponseDTO createComment(CommentRequesetDTO cRequesetDTO,
			User user) {
		Post post = postRepository.findById(cRequesetDTO.getPostId())
				.orElseThrow(()-> new IllegalArgumentException("게시글을 찾을 수 없습니다."));
		Comment parent = null;
		Long parentId = cRequesetDTO.getParentId(); 
		if(parentId != null) {
			parent = commentRepository.findById(parentId)
					.orElseThrow(()-> new IllegalArgumentException("부모 댓글을 찾을 수 없습니다."));
		}
		
		Comment comment = Comment.builder()
								 .user(user)
								 .post(post)
								 .parent(parent)
								 .content(cRequesetDTO.getContent())
								 .build();
		Comment newComment = commentRepository.save(comment);
		return new CommentResponseDTO(newComment);
	}
	
	@Transactional(readOnly = true)
	public List<CommentResponseDTO> retrieveCommentsByPostId(Long postId){
		List<Comment> comments = commentRepository.findByPost_Id(postId);
		
		Map<Long, CommentResponseDTO> commentDtoMap = comments.stream() 
													 .map(CommentResponseDTO :: new)
													 .collect(Collectors.toMap(CommentResponseDTO :: getId, dto -> dto));
		List<CommentResponseDTO> rootComments = new ArrayList<>();
		comments.forEach(comment ->{
			CommentResponseDTO commentDto = commentDtoMap.get(comment.getId());
			if(comment.getParent() !=null) {
				CommentResponseDTO parentDto = commentDtoMap.get(comment.getParent().getId());
				if(parentDto !=null) {
					parentDto.getChildren().add(commentDto);
				}
			}else {
				rootComments.add(commentDto);
			}
		});
		return rootComments;
	}
	
	private Comment findCommentsAndValidOwner(Long commentId,User user) {
		Comment comment = commentRepository.findById(commentId)
							.orElseThrow(()-> new IllegalArgumentException("존재하지 않는 댓글입닌다."));
		if(!comment.getUser().getUsId().equals(user.getUsId())) {
			throw new AccessDeniedException("댓글에 대한 권한이 없습니다.");
		}
		
		return comment;
	}
	
	@Transactional
	public CommentResponseDTO updateComment(Long commentId, CommentRequesetDTO cRequesetDTO, User user) {
		Comment comment = findCommentsAndValidOwner(commentId, user);
		
		comment.setModifiedDate(LocalDate.now());
		comment.setContent(cRequesetDTO.getContent());
		return new CommentResponseDTO(comment);
	}
	
	@Transactional
	public void deleteComment(Long commentId, User user) {
		Comment comment = findCommentsAndValidOwner(commentId, user);
		comment.setModifiedDate(LocalDate.now());
		comment.setContent("삭제된 댓글입니다.");
	}
}
