package com.stackup.backend.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.stackup.backend.dto.api.ApiDataResponse;
import com.stackup.backend.entity.CustomUserDetails;
import com.stackup.backend.interfaces.TagCount;
import com.stackup.backend.service.tag.TagSevice;
import com.stackup.backend.service.tag.dto.TagCountDTO;

import jakarta.validation.constraints.Min;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;

@Slf4j
@RestController
@RequestMapping("/tags") 
public class TagController {

    private final TagSevice tagSevice;

    public TagController(TagSevice tagSevice){
        this.tagSevice = tagSevice;
    }

    @GetMapping("/tops")
    public ResponseEntity<ApiDataResponse<List<TagCount>>> getTopTags(@RequestParam(defaultValue = "0") @Min(1) Integer amount) {
        ApiDataResponse<List<TagCount>> res = tagSevice.getTops(amount);
        return ResponseEntity.ok(res); 
    }

    @GetMapping("/me")
    public ResponseEntity<ApiDataResponse<List<TagCountDTO>>> getProfileTags(@AuthenticationPrincipal CustomUserDetails userDetails) {
        log.warn(Long.toString(userDetails.getId()));
        
        ApiDataResponse<List<TagCountDTO>> res = tagSevice.getProfileTags(userDetails.getId());
        return ResponseEntity.ok(res);
    }       
}
