package com.stackup.backend.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;

import com.stackup.backend.dto.tagDTOs.TagCountDTO;
import com.stackup.backend.entity.Tag;
import com.stackup.backend.interfaces.PostsTags;
import com.stackup.backend.interfaces.TagCount;
import com.stackup.backend.repository.TagRepository;

@Service 
public class TagSevice {
    
    private final TagRepository tagRepository;

    public TagSevice(TagRepository tagRepository){
        this.tagRepository = tagRepository;
    }

    public List<TagCount> getTops(Integer amount){
        Pageable pageable = amount == 0
            ? Pageable.unpaged()
            : PageRequest.of(0, amount);
        
        Slice<TagCount> topTags = tagRepository.findTopTags(pageable);

        return topTags.getContent();
    }

    public List<PostsTags> getPostTags(List<Long> postIds){
        return tagRepository.findAllInPostIds(postIds);
    }

    public List<TagCountDTO> getProfileTags(Long userId){
        return tagRepository.findUserTopTags(userId);
    }

    public Set<Tag> getAllByIds(List<Long> ids){
        return tagRepository.findAllById(ids).stream().collect(Collectors.toSet());
    }
}
