package com.lms.backend.service;

import com.lms.backend.dto.request.ChangePasswordRequest;
import com.lms.backend.dto.request.StudentRequest;
import com.lms.backend.dto.request.UpdateProfileRequest;
import com.lms.backend.dto.response.ProfileResponse;
import com.lms.backend.dto.response.StudentResponse;

import java.util.Map;

public interface IStudentService {
    String findStudentIdByAccountId(String accountId);

    // READ DETAIL
    StudentResponse getStudentDetail(String id) throws Exception;

    // UPDATE
    String updateStudent(String id, StudentRequest request) throws Exception;

    ProfileResponse getMyProfile();

    String updateMyProfile(UpdateProfileRequest request);
    void changeMyPassword(ChangePasswordRequest request);
}