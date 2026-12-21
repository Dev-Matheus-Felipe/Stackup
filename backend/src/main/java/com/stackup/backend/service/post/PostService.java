package com.stackup.backend.service.post;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stackup.backend.dto.api.ApiDataResponse;
import com.stackup.backend.dto.api.ApiGeneralResponse;
import com.stackup.backend.dto.api.ApiDataUpdateResponse;
import com.stackup.backend.entity.Post;
import com.stackup.backend.entity.Tag;
import com.stackup.backend.entity.User;
import com.stackup.backend.exception.ApiException;
import com.stackup.backend.interfaces.PostsTags;
import com.stackup.backend.repository.PostRepository;
import com.stackup.backend.repository.UserRepository;
import com.stackup.backend.service.post.dto.NewPostDTO;
import com.stackup.backend.service.post.dto.PostDTO;
import com.stackup.backend.service.post.dto.PostOverviewDTO;
import com.stackup.backend.service.tag.TagSevice;
import com.stackup.backend.service.tag.dto.TagSkeletonDTO;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service 
public class PostService {

    private final PostRepository postRepository;
    private final TagSevice tagSevice;
    private final UserRepository userRepository;

    public PostService(PostRepository postRepository, TagSevice tagSevice, UserRepository userRepository){
        this.postRepository = postRepository;
        this.tagSevice = tagSevice;
        this.userRepository = userRepository;
    }

    // Search for some posts, I can be used on Infinite Scroll
    // Fristly i take all post ids and their tags separated for then combine both and return to the user 
    // It was made like this to avoid N + 1 Queries
    @Transactional(readOnly = true)
    public ApiDataResponse<List<PostOverviewDTO>> getXPosts(Integer amount, Integer offset, Boolean tops, Long userId){
        Sort sort = tops
            ? Sort.by(Sort.Order.desc("likesCount"), Sort.Order.desc("createdAt"))
            : Sort.by(Sort.Order.by("createdAt"));

        // Get posts and take their ids
        Slice<PostOverviewDTO> posts = postRepository.findByOrder(userId, PageRequest.of(offset, amount, sort));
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

        return new ApiDataResponse<List<PostOverviewDTO>>(finalPosts, posts.hasNext());
    }

    //  Get some post based on its id
    @Transactional (readOnly = true)
    public ApiDataResponse<PostDTO> getPost(Long id){
        Post post = postRepository.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Post not found!"));

        Set<Long> likedBy = postRepository.findPostLikes(id);

        PostDTO validPost = PostDTO.from(post, likedBy);
        return new ApiDataResponse<PostDTO>(validPost);
    }


    // Create a new Post: I get the tags ids separated and save in the database
    public ApiGeneralResponse insertNewPost(NewPostDTO postDTO, Long userId) {
        
        User user = userRepository
            .findById(userId)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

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