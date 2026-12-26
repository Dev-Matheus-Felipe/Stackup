package com.stackup.backend.service.mail.dto;

import com.stackup.backend.entity.User;

public record UserMailInfo(
    User user,
    String code
) {}
