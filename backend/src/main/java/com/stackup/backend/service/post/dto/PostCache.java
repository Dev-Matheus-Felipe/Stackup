package com.stackup.backend.service.post.dto;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.stackup.backend.dto.api.ApiDataResponse;
import com.stackup.backend.interfaces.PostsTags;
import com.stackup.backend.repository.PostRepository;
import com.stackup.backend.service.tag.TagSevice;

@Service
public class PostCache {

    private final PostRepository postRepository;
    private  final TagSevice tagSevice;

    public PostCache(PostRepository postRepository, TagSevice tagSevice){
        this.postRepository = postRepository;
        this.tagSevice = tagSevice;
    }


    @Cacheable(
        cacheNames = "topPosts",
        condition = "#tops == true && #offset == 0 && #amount == 3",
        key = "#amount"
    )
    public ApiDataResponse<List<PostOverviewDTO>> getCachePosts(Boolean tops, Integer offset, Integer amount, boolean isLiked){
        Sort sort = Boolean.TRUE.equals(tops)
            ? Sort.by(Sort.Order.desc("likesCount"), Sort.Order.desc("createdAt"))
            : Sort.by(Sort.Order.by("createdAt"));

        // Get posts and take their ids
        Slice<PostOverviewDTO> posts = postRepository.findByOrder(PageRequest.of(offset, amount, sort));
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
}
