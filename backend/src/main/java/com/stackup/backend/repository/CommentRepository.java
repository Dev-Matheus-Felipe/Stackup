package com.stackup.backend.repository;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.stackup.backend.entity.Comment;
import com.stackup.backend.service.comment.dto.CommentDTO;
import com.stackup.backend.service.comment.dto.ProfileCommentDTO;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    @Query ("""
        SELECT new com.stackup.backend.service.comment.dto.ProfileCommentDTO(
            c.id,
            c.body,
            c.createdAt,
            size(c.likedBy),

            'comment'
        ) 
        
        FROM Comment c WHERE c.author.id = :authorId 
        ORDER BY c.createdAt DESC, c.id DESC
    """)
    List<ProfileCommentDTO> findTopProfileComments(@Param("authorId") Long authorId, Pageable pageable);

    @Query("""
        SELECT new com.stackup.backend.service.comment.dto.CommentDTO(
            c.id,
            c.createdAt,
            EXISTS (
                SELECT 1 FROM c.likedBy u WHERE u.id = :userId
            ),
            c.body,
            new com.stackup.backend.service.user.dto.UserOverviewDTO(
                a.id, a.username, a.avatar
            )
        )
        FROM Comment c
        JOIN c.author a
        WHERE c.post.id = :postId
    """)
    Slice<CommentDTO> findCommentsByPostId(@Param("postId") Long postId, @Param("userId") Long userId, Pageable pageable);

    @Query(value = "SELECT EXISTS(SELECT 1 FROM comments_likes WHERE comment_id = :commentId AND user_id = :userId)", nativeQuery = true)
    boolean findCommentLikes(@Param("commentId") Long commentId, @Param("userId") Long userId);


    @Modifying
    @Query(value = "DELETE FROM comments_likes WHERE comments_likes.user_id = :userId AND comments_likes.comment_id = :commentId", nativeQuery = true)
    void removeLike(@Param("userId") Long userId, @Param("commentId") Long commentId);

    @Modifying
    @Query(value = "INSERT INTO comments_likes(comment_id, user_id) VALUES(:commentId, :userId)", nativeQuery = true)
    void addLike(@Param("userId") Long userId, @Param("commentId") Long commentId);
}
