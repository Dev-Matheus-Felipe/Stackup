package com.stackup.backend.service.comment;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.stackup.backend.dto.api.ApiDataResponse;
import com.stackup.backend.dto.api.ApiDataUpdateResponse;
import com.stackup.backend.dto.api.ApiGeneralResponse;
import com.stackup.backend.entity.Comment;
import com.stackup.backend.entity.Post;
import com.stackup.backend.entity.User;
import com.stackup.backend.exception.ApiException;
import com.stackup.backend.repository.CommentRepository;
import com.stackup.backend.repository.PostRepository;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.service.comment.dto.CommentDTO;
import com.stackup.backend.service.comment.dto.NewCommentDTO;

import jakarta.transaction.Transactional;

@Service 
public class CommentService {

    public final CommentRepository commentRepository;
    public final PostRepository postRepository;
    public final UserRepository userRepository;

    public CommentService(CommentRepository commentRepository, UserRepository userRepository, PostRepository postRepository){
        this.commentRepository = commentRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    // Get all Comments of a Post
    public ApiDataResponse<List<CommentDTO>> getPostComments(Integer offset, Integer amount, Long postId, Long userId){
        
        // Define pageable params
        Pageable pageable = PageRequest.of(offset, amount,
            Sort.by(Comment::getCreatedAt).descending().and(Sort.by(Comment::getId).descending()));

        // Search for the comments and formate them
        Slice<CommentDTO> comments = commentRepository.findCommentsByPostId(postId, userId, pageable);


        return new ApiDataResponse<List<CommentDTO>>(comments.getContent(), comments.hasNext());
    }

    // Add a new Comment
    public ApiGeneralResponse insertNewPost(Long userId, Long postId, NewCommentDTO newCommentDTO){
        Post post = postRepository.findById(postId).orElseThrow(() -> 
            new ApiException(HttpStatus.NOT_FOUND, "Post not found!")
        );

        User user = userRepository.findById(userId).orElseThrow(() -> 
            new ApiException(HttpStatus.NOT_FOUND, "User not found!")
        );

        Comment newComment = new Comment(user, post, newCommentDTO);
        
        commentRepository.save(newComment);

        return new ApiGeneralResponse("Comment created successfully.");
    }

    @Transactional
    public ApiDataUpdateResponse<Boolean> like(Long userId, Long postId){
        Boolean likedBy = commentRepository.findCommentLikes(postId, userId);
         
        if(likedBy){
            commentRepository.removeLike(userId, postId);

        } else {
            commentRepository.addLike(userId, postId);
        }
        
        return new ApiDataUpdateResponse<Boolean>(!likedBy);
    }

}
