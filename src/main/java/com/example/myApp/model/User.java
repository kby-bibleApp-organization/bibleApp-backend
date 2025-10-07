package com.example.myApp.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;


@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@ToString(exclude = {"roles", "posts", "comments", "favoriteVerses", "notedVerses", "readingPlans", "readingOverViews", "postLikes"})
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class User implements UserDetails {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="user_id")
	private Long id;
	
	@Column(unique = true,length = 100)
	private String usId;
	
	@Column(length = 100)
	private String password;
	
	@Column
	private String name;
	
	@Column
	private String gender;
	
	@Column
	private Long age;
	
	@Column(nullable=false,unique=true)
	@Email(message="이메일 형식이 아닙니다.")
	private String email;
	
	@CreatedDate
	private LocalDate regdate;
	
	@Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT false")
	private boolean isTemporaryPassword;
	
    // 사용자의 역할을 저장하는 필드
    @ElementCollection(fetch = FetchType.EAGER) // 이 User에 속한 Role 컬렉션임을 명시
    @Enumerated(EnumType.STRING) // DB에 Enum 이름을 문자열로 저장 (매우 중요!)
    private Set<Role> roles = new HashSet<>();
    
    // JWT 생성을 위해 Set<Role>을 List<String>으로 변환해주는 편의 메서드
    public List<String> getRoleNames() {
        return this.roles.stream()
                .map(Role::name) // Enum의 이름을(String) 추출
                .collect(Collectors.toList());
    }
	
	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL,orphanRemoval = true)
	private List<Post> posts = new ArrayList<>();
	
	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Comment> comments = new ArrayList<>();
	
	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<FavoriteVerse> favoriteVerses = new ArrayList<>();
	
	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<NotedVerse> notedVerses = new ArrayList<>();
	
	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<BibleReadingPlan> readingPlans = new ArrayList<>();
	
	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<BibleReadingOverView> readingOverViews = new ArrayList<>();

	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default // Builder 사용 시 초기화 보장
    private List<PostLike> postLikes = new ArrayList<>();

	
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // 'roles' 필드를 기반으로 권한 목록 생성 (이전 답변 참고)
        return this.roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .collect(Collectors.toList());
    }
    

	@Override
	public String getUsername() {
		return this.usId;
	}
	
	@Override
	public String getPassword() {
		return this.password;
	}


}
