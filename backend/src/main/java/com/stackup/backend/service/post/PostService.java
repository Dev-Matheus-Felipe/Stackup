package com.stackup.backend.service.post;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.stackup.backend.dto.responses.PostOverviewResponse;
import com.stackup.backend.entity.Post;
import com.stackup.backend.entity.Tag;
import com.stackup.backend.entity.User;
import com.stackup.backend.interfaces.PostsTags;
import com.stackup.backend.repository.PostRepository;
import com.stackup.backend.service.post.dto.NewPostDTO;
import com.stackup.backend.service.post.dto.PostDTO;
import com.stackup.backend.service.post.dto.PostOverviewDTO;
import com.stackup.backend.service.tag.TagSevice;
import com.stackup.backend.service.tag.dto.TagSkeletonDTO;

@Service 
public class PostService {

    private final PostRepository postRepository;
    private final TagSevice tagSevice;

    public PostService(PostRepository postRepository, TagSevice tagSevice){
        this.postRepository = postRepository;
        this.tagSevice = tagSevice;
    }

    // Search for some posts, I can be used on Infinite Scroll
    // Fristly i take all post ids and their tags separated for then combine both and return to the user 
    // It was made like this to avoid N + 1 Queries

    @Transactional(readOnly = true)
    public PostOverviewResponse getXPosts(Integer amount, Integer offset, Boolean tops, Long userId){

        // Get posts and take their ids
        Slice<PostOverviewDTO> posts = postRepository.findByOrder(userId, tops ? "likes" : "createdAt", PageRequest.of(offset, amount));
        List<Long> ids = posts.getContent().stream().map(PostOverviewDTO::id).collect(Collectors.toList());
        
        // Search for all tags used in those
        Map<Long, Set<String>> tags = ids.isEmpty()
            ? Map.of()
            : tagSevice.getPostTags(ids).stream().collect(
                Collectors.groupingBy(PostsTags::getPostId, Collectors.mapping(PostsTags::getTagName, Collectors.toSet()))
            );
        

        // Combine them
        List<PostOverviewDTO> finalPosts = posts.getContent()
            .stream()
            .map(p -> p.withTags(tags.getOrDefault(p.id(), Set.of())))
            .collect(Collectors.toList());
        
        return new PostOverviewResponse(finalPosts, posts.hasNext());
    }

    //  Get some post based on its id

    @Transactional (readOnly = true)
    public ResponseEntity<?> getPost(Long id){
        Post post = postRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        PostDTO validPost = PostDTO.from(post);
        return ResponseEntity.ok().body(Map.of("success", true, "data", validPost));
    }


    // Create a new Post: I get the tags ids separated and save in the database

    @Transactional
    public ResponseEntity<?> InsertNewPost(NewPostDTO postDTO, User user) {

        // Get the post tags in the database to confirm they're valid
        List<Long> tagsIds = postDTO.tags().stream().map(TagSkeletonDTO::id).collect(Collectors.toList());
        Set<Tag> validTags = tagSevice.getAllByIds(tagsIds);
        
        // Saving it
        postRepository.save(new Post(postDTO, user, validTags));

        return ResponseEntity.ok().body(Map.of("success", true, "message", "Post created successfully."));
    }

}
