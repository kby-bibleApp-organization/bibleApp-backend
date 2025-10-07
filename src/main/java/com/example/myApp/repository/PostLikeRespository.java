package com.example.myApp.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.myApp.model.Post;
import com.example.myApp.model.PostLike;
import com.example.myApp.model.User;

public interface PostLikeRespository extends JpaRepository<PostLike, Long> {

	Optional<PostLike> findByUserAndPost(User user,Post post);
	long countByPost(Post post);
	@Query("SELECT pl.post.id, COUNT(pl.id) FROM PostLike pl WHERE pl.post IN :posts GROUP BY pl.post.id")
    List<Object[]> countLikesByPostIn(@Param("posts") List<Post> posts);
}
