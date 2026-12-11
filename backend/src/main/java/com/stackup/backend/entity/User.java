package com.stackup.backend.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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

    @Generated(event = EventType.INSERT)
    @Column (insertable = false, name = "email_verified")
    private Boolean emailVerified;
    
    @Column (length = 250, nullable = false)
    private String password;
    
    @Column (length = 300)
    private String portfolio_url;
    
    @Column (length = 500)
    private String bio;
    

    @Generated (event = EventType.INSERT)
    @Column (name = "created_at", updatable = false, insertable = false)
    private LocalDate createdAt;
    
    @Generated (event = EventType.INSERT)
    @Column (length = 500)
    private String avatar;

    @OneToMany(mappedBy = "author")
    private List<Post> posts = new ArrayList<>();

    public User(String name, String username, String email, String password){
        this.name = name;
        this.username = username;
        this.email = email;
        this.password = password;
    }
}
