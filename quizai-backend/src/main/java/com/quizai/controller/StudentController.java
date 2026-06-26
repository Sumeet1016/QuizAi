package com.quizai.controller;

import com.quizai.dto.request.JoinClassroomRequest;
import com.quizai.dto.response.ClassroomResponse;
import com.quizai.dto.response.TestAssignmentResponse;
import com.quizai.entity.User;
import com.quizai.repository.UserRepository;
import com.quizai.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentController {

    private final TeacherService teacherService;
    private final UserRepository userRepository;

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @PostMapping("/classrooms/join")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ClassroomResponse> joinClassroom(
            @Valid @RequestBody JoinClassroomRequest request) {
        User student = getCurrentUser();
        return ResponseEntity.ok(teacherService.joinClassroom(student, request.getJoinCode()));
    }

    @GetMapping("/classrooms")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<ClassroomResponse>> getMyClassrooms() {
        User student = getCurrentUser();
        return ResponseEntity.ok(teacherService.getStudentClassrooms(student.getId()));
    }

    @GetMapping("/classrooms/{id}/tests")
    @PreAuthorize("hasAnyRole('STUDENT')")
    public ResponseEntity<List<TestAssignmentResponse>> getClassroomTests(@PathVariable Long id) {
        return ResponseEntity.ok(teacherService.getClassroomTests(id));
    }
}