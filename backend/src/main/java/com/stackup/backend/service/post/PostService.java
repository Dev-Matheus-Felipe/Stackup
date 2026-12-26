package com.stackup.backend.service.post;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stackup.backend.dto.api.ApiDataResponse;
import com.stackup.backend.dto.api.ApiGeneralResponse;
import com.stackup.backend.dto.api.ApiDataUpdateResponse;
import com.stackup.backend.entity.Post;
import com.stackup.backend.entity.Tag;
import com.stackup.backend.entity.User;
import com.stackup.backend.exception.ResourceNotFoundException;
import com.stackup.backend.repository.PostRepository;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.service.post.dto.NewPostDTO;
import com.stackup.backend.service.post.dto.PostCache;
import com.stackup.backend.service.post.dto.PostDTO;
import com.stackup.backend.service.post.dto.PostOverviewDTO;
import com.stackup.backend.service.tag.TagSevice;
import com.stackup.backend.service.tag.dto.TagSkeletonDTO;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service 
public class PostService {

    private final PostRepository postRepository;
    private final PostCache postCache;
    
    private final UserRepository userRepository;
    private final TagSevice tagSevice;

    public PostService(PostRepository postRepository, TagSevice tagSevice, UserRepository userRepository, PostCache postCache){
        this.postRepository = postRepository;
        this.postCache = postCache;

        this.userRepository = userRepository;
        this.tagSevice = tagSevice;
    }

    // Search for some posts, I can be used on Infinite Scroll
    // Fristly i take all post ids and their tags separated for then combine both and return to the user 
    // It was made like this to avoid N + 1 Queries
    
    @Transactional(readOnly = true)
    public ApiDataResponse<List<PostOverviewDTO>> getXPosts(Integer amount, Integer offset, Boolean tops, Long userId){

        // get the cache of the post
        ApiDataResponse<List<PostOverviewDTO>> cached = postCache.getCachePosts(tops, offset, amount, false);
        List<PostOverviewDTO> posts = cached.data();

        // search all posts the user liked
        List<Long> ids = posts.stream().map(PostOverviewDTO::id).collect(Collectors.toList());
        Set<Long> likes = postRepository.findLikedPostIds(userId, ids);

        List<PostOverviewDTO> finalPosts = posts.stream().map(p -> p.withLike(likes.contains(p.id())))
            .collect(Collectors.toList());

        return new ApiDataResponse<List<PostOverviewDTO>>(finalPosts, cached.hasNext());
    }

    //  Get some post based on its id
    @Transactional (readOnly = true)
    public ApiDataResponse<PostDTO> getPost(Long id){
        Post post = postRepository.findById(id).orElseThrow(() -> 
            new ResourceNotFoundException("Post not found.")
        );

        Set<Long> likedBy = postRepository.findPostLikes(id);

        PostDTO validPost = PostDTO.from(post, likedBy);
        return new ApiDataResponse<PostDTO>(validPost);
    }


    // Create a new Post: I get the tags ids separated and save in the database
    public ApiGeneralResponse insertNewPost(NewPostDTO postDTO, Long userId) {
        
        User user = userRepository.findById(userId).orElseThrow(() -> 
            new ResourceNotFoundException("User not found.")
        );

        // Get the post tags in the database to confirm they're valid
        List<Long> tagsIds = postDTO.tags().stream().map(TagSkeletonDTO::id).collect(Collectors.toList());
        Set<Tag> validTags = tagSevice.getAllByIds(tagsIds);
        
        postRepository.save(new Post(postDTO, user, validTags));

        return new ApiGeneralResponse("Post created successfully.");
    }


    // like or dislike a post
    @Transactional
    public ApiDataUpdateResponse<Set<Long>> like(Long userId, Long postId){
        Set<Long> likedBy = postRepository.findPostLikes(postId);
         
        if(likedBy.contains(userId)){
            postRepository.removeLike(userId, postId);
            likedBy.remove(userId);

        } else {
            postRepository.addLike(userId, postId);
            likedBy.add(userId);
        }
        
        return new ApiDataUpdateResponse<Set<Long>>(likedBy);
    }


    public ApiDataResponse<List<PostOverviewDTO>> getSavedPosts(Integer amount, Integer offset, Long userId){
        Sort sort = Sort.by(Sort.Order.by("createdAt"));
        Slice<PostOverviewDTO> posts = postRepository.findSavedPosts(userId, PageRequest.of(offset, amount, sort));

        return new ApiDataResponse<List<PostOverviewDTO>>(posts.getContent(), posts.hasNext());
    }
}