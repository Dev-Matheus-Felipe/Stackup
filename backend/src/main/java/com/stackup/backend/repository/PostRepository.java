package com.stackup.backend.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.stackup.backend.entity.Post;
import com.stackup.backend.service.post.dto.PostOverviewDTO;
import com.stackup.backend.service.post.dto.ProfilePostDTO;


public interface PostRepository extends JpaRepository<Post, Long> {

    @Query ("""
        SELECT new com.stackup.backend.service.post.dto.PostOverviewDTO(
            p.id,
            p.title,
            p.body,
            p.createdAt,
            
            new com.stackup.backend.service.user.dto.UserOverviewDTO(
                a.id,
                a.username,
                a.avatar
            ),

            null,
            size(p.comments),
            p.likesCount,

            false
        ) 
            
        FROM Post p 
        JOIN p.author a 
    """)
    Slice<PostOverviewDTO> findByOrder(Pageable pageable);

    
    @Query(value = "SELECT post_id FROM posts_likes WHERE user_id = :userId AND post_id IN (:ids)", nativeQuery = true)
    Set<Long> findLikedPostIds(@Param("userId") Long userId, @Param("ids") List<Long> ids);


    // Get post and the author by its id
    @Query ("SELECT p FROM Post p JOIN FETCH p.author WHERE p.id = :id")
    Optional<Post> findById(@Param ("id") Long id);

    
    @Query ("""
        SELECT new com.stackup.backend.service.post.dto.ProfilePostDTO(
            p.id,
            p.title,
            p.body,
            p.createdAt,
            size(p.comments),
            
            'post'
        ) 
        
        FROM Post p WHERE p.author.id = :authorId 
        ORDER BY p.createdAt DESC, p.id DESC
    """)
    List<ProfilePostDTO> findTopProfilePosts(@Param ("authorId") Long authorId, Pageable pageable);
    
    @Query(value = "SELECT EXISTS(SELECT 1 FROM posts_likes pl WHERE pl.post_id = :postId)", nativeQuery = true)
    boolean isPostLiked(@Param("postId") Long postId);

    @Query(value = "SELECT user_id FROM posts_likes WHERE posts_likes.post_id = :id", nativeQuery = true)
    Set<Long> findPostLikes(@Param("id") Long id);

    @Modifying
    @Query(value = "DELETE FROM posts_likes where posts_likes.post_id = :postId AND posts_likes.user_id = :userId", nativeQuery = true)
    void removeLike(@Param("userId") Long userid, @Param("postId") Long postId);

    @Modifying
    @Query(value = "INSERT INTO posts_likes(post_id, user_id) VALUES(:postId, :userId)", nativeQuery = true)
    void addLike(@Param("userId") Long userid, @Param("postId") Long postId);

    @Query(value = "SELECT EXISTS(SELECT 1 FROM posts_likes WHERE post_id = :postId AND user_id = :userId)", nativeQuery = true)
    boolean existsLike(@Param("postId") Long postId, @Param("userId") Long userId);



    @Query(value = """
        SELECT new com.stackup.backend.service.post.dto.PostOverviewDTO(
            p.id,
            p.title,
            p.body,
            p.createdAt,
            
            new com.stackup.backend.service.user.dto.UserOverviewDTO(
                a.id,
                a.username,
                a.avatar
            ),

            null,
            size(p.comments),
            p.likesCount,

            CASE WHEN EXISTS (
                SELECT 1 FROM p.likedBy lu WHERE lu.id = :userId
            ) THEN true ELSE false END
        ) 
            
        FROM User u
        JOIN u.savedPosts p
        JOIN p.author a

        WHERE u.id = :userId
    """)
    Slice<PostOverviewDTO> findSavedPosts(@Param ("userId") Long userId, Pageable pageable);
}

