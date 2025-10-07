package com.example.myApp.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Bible {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "bible_id")
	private Long id;

	@Column(length = 40)
	private String book;

	@Column
	private Long chapter;

	@Column
	private Long verse;

	@Lob
	private String content;

	@OneToMany(mappedBy = "bible", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<FavoriteVerse> favoritedByUsers = new ArrayList<>();
	
	@OneToMany(mappedBy = "bible", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<NotedVerse> notedByUsers = new ArrayList<>();
	

}
