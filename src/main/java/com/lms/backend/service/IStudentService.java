package com.lms.backend.service;

import com.lms.backend.dto.request.StudentRequest;
import com.lms.backend.dto.response.StudentResponse;

import java.util.Map;

public interface IStudentService {
    String findStudentIdByAccountId(String accountId);

    // READ DETAIL
    StudentResponse getStudentDetail(String id) throws Exception;

    // UPDATE
    String updateStudent(String id, StudentRequest request) throws Exception;



}