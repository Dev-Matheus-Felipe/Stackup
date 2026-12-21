package com.stackup.backend.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.Generated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.generator.EventType;
import org.hibernate.type.SqlTypes;

import com.stackup.backend.enums.ProviderType;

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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@Table(name = "users")
@Entity 
@NoArgsConstructor 
@DynamicInsert
public class User {

    @Id 
    @GeneratedValue (strategy = GenerationType.IDENTITY)
    private Long id;

    @Column (length = 50, nullable = false)
    private String name;

    @Column (unique = true, length = 20, nullable = false)
    private String username;

    @Column (unique = true, length = 250, nullable = false)
    private String email;

    @Column (name = "email_verified")
    private Boolean emailVerified;
    
    @Column (length = 250)
    private String password;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Enumerated(EnumType.STRING)
    private ProviderType provider;
    
    @Column (length = 300)
    private String portfolio_url;
    
    @Column (length = 500)
    private String bio;
    
    @Generated (event = EventType.INSERT)
    @Column (name = "created_at", updatable = false, insertable = false)
    private LocalDate createdAt;

    @Column (length = 500)
    private String avatar;

    @OneToMany(mappedBy = "author")
    private List<Post> posts = new ArrayList<>();


    @ManyToMany
    @JoinTable(
        name = "post_favorites",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "post_id")
    )
    List<Post> savedPosts;

    public User(
        String name, 
        String username, 
        String email, 
        String password
    ) {
        this.name = name;
        this.username = username;
        this.email = email;
        this.password = password;
    }
    
    public User(
        String name, 
        String username, 
        String email, 
        String password, 
        String avatar, 
        boolean emailVerified, 
        ProviderType provider
    ) {
        this.name = name;
        this.username = username;
        this.email = email;
        this.password = password;
        this.avatar = avatar;
        this.emailVerified = emailVerified;
        this.provider = provider;
    }
}
