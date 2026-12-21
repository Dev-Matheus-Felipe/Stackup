package com.stackup.backend.entity;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import com.stackup.backend.service.comment.dto.NewCommentDTO;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
@Table (name = "comments")
@Entity 
public class Comment {

  @Id 
  @GeneratedValue (strategy = GenerationType.IDENTITY)
  private Long id;

  @Generated (event = EventType.INSERT)
  @Column (name = "created_at", insertable = false, updatable = false)
  private LocalDate createdAt;
  
  @Column (nullable = false, length = 250)
  private String body;

  @ManyToOne 
  @JoinColumn (name = "author", nullable = false)
  private User author;

  @ManyToOne
  @JoinColumn (name = "post_id", nullable = false)
  private Post post;


  @ManyToMany 
  @JoinTable (
    name = "comments_likes",
    joinColumns = @JoinColumn (name = "comment_id", nullable = false),
    inverseJoinColumns = @JoinColumn (name = "user_id", nullable = false)
  )
  private Set<User> likedBy = new HashSet<User>(); 

  @Column(name = "likes_count")
  private Integer likesCount;

  public Comment(User user, Post post, NewCommentDTO newCommentDTO){
    this.author = user;
    this.post = post;
    this.body = newCommentDTO.body();
    this.likesCount = 0;
  }
}
