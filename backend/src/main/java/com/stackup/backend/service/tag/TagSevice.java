package com.stackup.backend.service.tag;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import com.stackup.backend.dto.api.ApiDataResponse;
import com.stackup.backend.entity.Tag;
import com.stackup.backend.interfaces.PostsTags;
import com.stackup.backend.interfaces.TagCount;
import com.stackup.backend.repository.TagRepository;
import com.stackup.backend.service.tag.dto.TagCountDTO;

@Service 
public class TagSevice {
    
    private final TagRepository tagRepository;

    public TagSevice(TagRepository tagRepository){
        this.tagRepository = tagRepository;
    }

    // Top; All - Tages
    @Cacheable(cacheNames = "tags", key = "#amount")
    public ApiDataResponse<List<TagCount>> getTops(Integer amount){
        Pageable pageable = amount == 0
            ? Pageable.unpaged()
            : PageRequest.of(0, amount);
        
        Slice<TagCount> topTags = tagRepository.findTopTags(pageable);

        return new ApiDataResponse<List<TagCount>>(topTags.getContent());
    }

    // All tags in All posts
    public List<PostsTags> getPostTags(List<Long> postIds){
        return tagRepository.findAllInPostIds(postIds);
    }

    // Profile User top tags
    public ApiDataResponse<List<TagCountDTO>> getProfileTags(Long userId){
        List<TagCountDTO> tags = tagRepository.findUserTopTags(userId);
        return new ApiDataResponse<List<TagCountDTO>>(tags);
    }


    // Get all tags searching for their ids
    public Set<Tag> getAllByIds(List<Long> ids){
        return tagRepository.findAllById(ids).stream().collect(Collectors.toSet());
    }
}
