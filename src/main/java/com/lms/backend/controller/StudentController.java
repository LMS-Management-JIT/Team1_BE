package com.lms.backend.controller;

import com.lms.backend.dto.request.ChangePasswordRequest;
import com.lms.backend.dto.request.UpdateProfileRequest;
import com.lms.backend.dto.response.ProfileResponse;
import com.lms.backend.service.IStudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentController {

    private final IStudentService studentService;

    @GetMapping("/me")
    public ResponseEntity<ProfileResponse> getMyProfile() {
        return ResponseEntity.ok(studentService.getMyProfile());
    }

    @PutMapping("/me")
    public ResponseEntity<String> updateMyProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(studentService.updateMyProfile(request));
    }

    @PutMapping("/me/password")
    public ResponseEntity<String> changeMyPassword(@Valid @RequestBody ChangePasswordRequest request) {
        studentService.changeMyPassword(request);
        return ResponseEntity.ok("Đổi mật khẩu thành công!");
    }
}