package com.stackup.backend.service.comment;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.stackup.backend.entity.Comment;
import com.stackup.backend.entity.Post;
import com.stackup.backend.entity.User;
import com.stackup.backend.repository.CommentRepository;
import com.stackup.backend.repository.PostRepository;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.service.comment.dto.CommentDTO;
import com.stackup.backend.service.comment.dto.NewCommentDTO;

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
    public ResponseEntity<?> getPostComments(Integer offset, Integer amount, Long postId){
        
        // Define pageable params
        Pageable pageable = PageRequest.of(offset, amount,
            Sort.by(Comment::getCreatedAt).descending().and(Sort.by(Comment::getId).descending()));

        // Search for the comments and formate them
        Slice<Comment> comments = commentRepository.findAllByPostId(postId, pageable);

        List<CommentDTO> validComments = comments.getContent()
            .stream().map(CommentDTO::from).collect(Collectors.toList());

        return ResponseEntity.ok().body(Map.of(
            "success", true,
            "data", validComments,
            "hasNext", comments.hasNext() 
        ));
    }

    // Add a new Comment
    public ResponseEntity<?> insertNewPost(Long userId, NewCommentDTO newCommentDTO){
        Post post = postRepository.findById(newCommentDTO.postId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        User user = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Comment newComment = new Comment(user, post, newCommentDTO);
        
        commentRepository.save(newComment);

        return ResponseEntity.ok().body(Map.of(
            "success", true,
            "message", "Comment created successfully."
        ));
    }

}
