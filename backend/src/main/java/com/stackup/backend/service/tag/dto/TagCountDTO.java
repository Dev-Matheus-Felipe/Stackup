package com.stackup.backend.service.tag.dto;

public record TagCountDTO(
    Long id,
    String name,
    Long count,
    
    String description,
    String css_color,
    String css_bg
) {}
