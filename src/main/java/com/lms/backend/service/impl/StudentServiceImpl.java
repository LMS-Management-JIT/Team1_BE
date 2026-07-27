package com.lms.backend.service.impl;

import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.SetOptions;
import com.lms.backend.dto.request.ChangePasswordRequest;
import com.lms.backend.dto.request.StudentRequest;
import com.lms.backend.dto.response.StudentResponse;
import com.lms.backend.entity.*;
import com.lms.backend.exception.BadRequestException;
import com.lms.backend.exception.ResourceNotFoundException;
import com.lms.backend.mapper.StudentMapper;
import com.lms.backend.repository.*;
import com.lms.backend.service.IStudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.lms.backend.dto.request.UpdateProfileRequest;
import com.lms.backend.dto.response.ProfileResponse;
import com.lms.backend.service.IRefreshTokenService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements IStudentService {

    private final Firestore firestore;
    private final StudentRepository studentRepository;
    private final ProfileRepository profileRepository;
    private final AccountRepository accountRepository;
    private final StudentMapper studentMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final IRefreshTokenService refreshTokenService;

    private <T> T executeWithCatch(Callable<T> task, String errorMessage) {
        try {
            return task.call();
        } catch (BadRequestException | ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException(errorMessage + ": " + e.getMessage(), e);
        }
    }

    private StudentEntity checkStudentExists(String id) {
        return executeWithCatch(() -> {
            StudentEntity student = studentRepository.findById(id);
            if (student == null || Boolean.TRUE.equals(student.getDeleted())) {
                throw new ResourceNotFoundException("Không tìm thấy học viên.");
            }
            return student;
        }, "Lỗi hệ thống khi lấy thông tin học viên");
    }

    private ProfileEntity checkProfileExists(String profileId) {
        return executeWithCatch(() -> {
            ProfileEntity profile = profileRepository.findById(profileId);
            if (profile == null || Boolean.TRUE.equals(profile.getDeleted())) {
                throw new ResourceNotFoundException("Không tìm thấy hồ sơ.");
            }
            return profile;
        }, "Lỗi hệ thống khi lấy thông tin hồ sơ");
    }

    private AccountEntity checkAccountExists(String accountId) {
        return executeWithCatch(() -> {
            AccountEntity account = accountRepository.findEntityById(accountId);
            if (account == null || Boolean.TRUE.equals(account.getDeleted())) {
                throw new ResourceNotFoundException("Không tìm thấy tài khoản.");
            }
            return account;
        }, "Lỗi hệ thống khi lấy thông tin tài khoản");
    }

    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("Authentication required");
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        }
        if (principal instanceof String principalName && !"anonymousUser".equals(principalName)) {
            return principalName;
        }
        throw new IllegalStateException("Authentication required");
    }
    private ProfileEntity getMyProfileEntity() {
        String email = getCurrentUserEmail();

        AccountEntity account = accountRepository.findByUsername(email)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));

        return executeWithCatch(() -> {
            ProfileEntity profile = profileRepository.findByAccountId(account.getId());
            if (profile == null || Boolean.TRUE.equals(profile.getDeleted())) {
                throw new ResourceNotFoundException("Không tìm thấy hồ sơ cá nhân.");
            }
            return profile;
        }, "Lỗi hệ thống khi lấy thông tin hồ sơ");
    }

    private void validateUpdateStudent(StudentRequest request, StudentEntity student, ProfileEntity profile, AccountEntity account) {
        validateCommon(request);
        try {
            if (accountRepository.existsByEmailExceptId(request.getEmail(), account.getId())) {
                throw new BadRequestException("Email đã tồn tại.");
            }
            if (profileRepository.existsByPhoneNumberExceptId(request.getPhoneNumber(), profile.getId())) {
                throw new BadRequestException("Số điện thoại đã tồn tại.");
            }
            if (studentRepository.existsByIdentityNumberExceptId(request.getIdentityNumber(), student.getId())) {
                throw new BadRequestException("CCCD đã tồn tại.");
            }
        } catch (ExecutionException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private void validateCommon(StudentRequest request) {
        if (request.getIssueDate() != null && request.getIssueDate().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Ngày cấp CCCD không được lớn hơn thời điểm hiện tại.");
        }
        if (request.getDayOfBirth() != null && request.getIssueDate() != null && request.getIssueDate().isBefore(request.getDayOfBirth())) {
            throw new BadRequestException("Ngày cấp CCCD phải sau ngày sinh.");
        }
    }

    @Override
    public StudentResponse getStudentDetail(String id) {
        return executeWithCatch(() -> {
            StudentEntity student = checkStudentExists(id);
            ProfileEntity profile = checkProfileExists(student.getProfileId());
            AccountEntity account = checkAccountExists(profile.getAccountId());

            return studentMapper.toResponse(account, profile, student);
        }, "Lỗi hệ thống khi lấy thông tin học viên");
    }

    @Override
    public String updateStudent(String id, StudentRequest request) {
        String email = getCurrentUserEmail();
        StudentEntity student = checkStudentExists(id);
        ProfileEntity profile = checkProfileExists(student.getProfileId());
        AccountEntity account = checkAccountExists(profile.getAccountId());

        validateUpdateStudent(request, student, profile, account);

        return executeWithCatch(() -> {
            studentMapper.updateAccount(account, request);
            studentMapper.updateProfile(profile, request);
            studentMapper.updateStudent(student, request);

            LocalDateTime now = LocalDateTime.now();
            account.setUpdateBy(email);
            account.setUpdateDate(now);
            profile.setUpdatedBy(email);
            profile.setUpdateDate(now);
            student.setUpdatedBy(email);
            student.setUpdateDate(now);

            firestore.runTransaction(transaction -> {
                transaction.set(accountRepository.getAccountCollection().document(account.getId()), studentMapper.accountToFirestoreMap(account), SetOptions.merge());
                transaction.set(profileRepository.getProfileCollection().document(profile.getId()), studentMapper.profileToFirestoreMap(profile), SetOptions.merge());
                transaction.set(studentRepository.getStudentCollection().document(student.getId()), studentMapper.studentToFirestoreMap(student), SetOptions.merge());
                return null;
            }).get();

            return "Cập nhật học viên thành công!";
        }, "Lỗi hệ thống khi cập nhật học viên");
    }

    @Override
    public String findStudentIdByAccountId(String accountId) {
        return executeWithCatch(() -> {
            // 1. Tìm Profile trực tiếp từ DB qua hàm tối ưu trong profileRepository
            ProfileEntity profile = profileRepository.findByAccountId(accountId);
            if (profile == null) {
                throw new ResourceNotFoundException("Không tìm thấy hồ sơ cá nhân phù hợp với tài khoản này.");
            }

            // 2. Tìm Student trực tiếp từ DB qua hàm tối ưu trong studentRepository
            StudentEntity student = studentRepository.findByProfileId(profile.getId());
            if (student == null) {
                throw new ResourceNotFoundException("Tài khoản này không thuộc về học viên nào.");
            }

            // 3. Trả về đúng id của học viên (studentId)
            return student.getId();
        }, "Lỗi hệ thống khi tìm kiếm thông tin định danh học viên");
    }

    @Override
    public ProfileResponse getMyProfile() {
        return executeWithCatch(() -> {
            ProfileEntity profile = getMyProfileEntity();
            String email = getCurrentUserEmail();

            ProfileResponse response = new ProfileResponse();
            response.setId(profile.getId());
            response.setFullName(profile.getFullName());
            response.setDayOfBirth(profile.getDayOfBirth());
            response.setGender(profile.getGender());
            response.setEmail(email);
            response.setPhoneNumber(profile.getPhoneNumber());
            response.setAddress(profile.getAddress());
            return response;
        }, "Lỗi hệ thống khi lấy thông tin hồ sơ");
    }

    @Override
    public String updateMyProfile(UpdateProfileRequest request) {
        if (request.getDayOfBirth() != null && request.getDayOfBirth().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Ngày sinh không được lớn hơn thời điểm hiện tại.");
        }

        String email = getCurrentUserEmail();
        ProfileEntity profile = getMyProfileEntity();

        return executeWithCatch(() -> {
            profile.setFullName(request.getFullName());
            profile.setDayOfBirth(request.getDayOfBirth());
            profile.setGender(request.getGender());
            profile.setUpdatedBy(email);
            profile.setUpdateDate(LocalDateTime.now());

            profileRepository.update(profile);
            return "Cập nhật hồ sơ thành công!";
        }, "Lỗi hệ thống khi cập nhật hồ sơ");
    }

    @Override
    public void changeMyPassword(ChangePasswordRequest request) {

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Xác nhận mật khẩu không khớp.");
        }
        if (request.getOldPassword().equals(request.getNewPassword())) {
            throw new BadRequestException("Mật khẩu mới phải khác mật khẩu hiện tại.");
        }

        String email = getCurrentUserEmail();
        AccountEntity account = accountRepository.findByUsername(email)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản."));

        if (!passwordEncoder.matches(request.getOldPassword(), account.getPassword())) {
            throw new BadRequestException("Mật khẩu hiện tại không đúng.");
        }

        executeWithCatch(() -> {
            String encodedNewPassword = passwordEncoder.encode(request.getNewPassword());

            Map<String, Object> updates = new HashMap<>();
            updates.put("password", encodedNewPassword);
            updates.put("update_date", com.google.cloud.Timestamp.now());
            updates.put("update_by", email);

            accountRepository.update(account.getId(), updates);

            refreshTokenService.revokeAllTokens(account);
            return null;
        }, "Lỗi hệ thống khi đổi mật khẩu");
    }
}