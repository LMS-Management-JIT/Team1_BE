package com.lms.backend.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProfileResponse {

    private String id;

    private String fullName;

    private LocalDateTime dayOfBirth;

    private String gender;

    private String email;

    private String phoneNumber;

    private String address;
}