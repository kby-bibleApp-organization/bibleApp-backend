package com.example.myApp.dto.post.like;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LikeResponseDTO {

	private boolean liked;
	private long likeCount;
}
