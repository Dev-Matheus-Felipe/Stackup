package com.stackup.backend.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.stackup.backend.enums.CodeType;
import com.stackup.backend.service.post.dto.NewPostDTO;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import org.hibernate.annotations.Generated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.generator.EventType;
import org.hibernate.type.SqlTypes;

@Getter 
@Setter 
@NoArgsConstructor 
@Table (name = "posts")
@Entity 
public class Post {

  @Id 
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column (nullable = false, length = 100)
  private String title;

  @Column (nullable = false, length = 300)
  private String body;

  @Generated (event = EventType.INSERT)
  @Column(name = "created_at", insertable = false, updatable = false)
  private LocalDate createdAt;

  @Column (length = 1000)
  private String code;

  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Enumerated (EnumType.STRING)
  @Column (nullable = false, name = "code_type")
  private CodeType codeType;

  @ManyToOne
  @JoinColumn (name = "author", nullable = false)
  private User author;

  @OneToMany(mappedBy = "post")
  private List<Comment> comments = new ArrayList<Comment>();

  @ManyToMany
  @JoinTable (
    name = "posts_tags",
    joinColumns = @JoinColumn(name = "post_id", nullable = false),
    inverseJoinColumns = @JoinColumn (name = "tag_id", nullable = false)
  )
  private Set<Tag> tags = new HashSet<Tag>();

  @ManyToMany
  @JoinTable (
    name = "posts_likes",
    joinColumns = @JoinColumn (name = "post_id", nullable = false),
    inverseJoinColumns = @JoinColumn(name = "user_id", nullable = false)
  )
  private Set<User> likedBy = new HashSet<User>();


  @Column(name = "likes_count")
  private Integer likesCount;
  

  public Post(NewPostDTO postDTO, User user, Set<Tag> validTags){
    this.title = postDTO.title();
    this.body = postDTO.body();
    this.code = postDTO.code();
    this.codeType = postDTO.codeType();
    this.tags = validTags;
    this.author = user;
    this.likesCount = 0;
  }

}
