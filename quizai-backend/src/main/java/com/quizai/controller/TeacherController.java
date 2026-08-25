package com.quizai.controller;

import com.quizai.dto.request.*;
import com.quizai.dto.response.*;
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
import java.util.Map;

@RestController
@RequestMapping("/api/teacher")
@PreAuthorize("hasAnyRole('TEACHER','ADMIN','SUPER_ADMIN')")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;
    private final UserRepository userRepository;

    // Helper to get current user from security context
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ──── CLASSROOM ────────────────────────────────────────────────

    @PostMapping("/classrooms")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<ClassroomResponse> createClassroom(
            @Valid @RequestBody ClassroomRequest request) {
        User teacher = getCurrentUser();
        return ResponseEntity.ok(teacherService.createClassroom(teacher, request));
    }

    @GetMapping("/classrooms")
    public ResponseEntity<List<ClassroomResponse>> getClassrooms() {
        User teacher = getCurrentUser();
        return ResponseEntity.ok(teacherService.getTeacherClassrooms(teacher.getId()));
    }

    @GetMapping("/classrooms/{id}")
    public ResponseEntity<ClassroomResponse> getClassroom(@PathVariable Long id) {
        return ResponseEntity.ok(teacherService.getClassroomDetail(id));
    }

    @DeleteMapping("/classrooms/{id}")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<Map<String, String>> deactivateClassroom(@PathVariable Long id) {
        User teacher = getCurrentUser();
        teacherService.deactivateClassroom(teacher.getId(), id);
        return ResponseEntity.ok(Map.of("message", "Classroom deactivated"));
    }

    // ──── TEST ASSIGNMENT ──────────────────────────────────────────

    @PostMapping("/tests")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<TestAssignmentResponse> assignTest(
            @Valid @RequestBody TestAssignmentRequest request) {
        User teacher = getCurrentUser();
        return ResponseEntity.ok(teacherService.assignTest(teacher, request));
    }

    @GetMapping("/classrooms/{id}/tests")
    @PreAuthorize("hasRole('TEACHER')")
    public ResponseEntity<List<TestAssignmentResponse>> getTests(@PathVariable Long id) {
        return ResponseEntity.ok(teacherService.getClassroomTests(id));
    }

    @GetMapping("/tests/{id}/submissions")
    public ResponseEntity<TestAssignmentResponse> getSubmissions(@PathVariable Long id) {
        return ResponseEntity.ok(teacherService.getTestSubmissionDetail(id));
    }

    // ──── LEADERBOARD ──────────────────────────────────────────────

    @GetMapping("/classrooms/{id}/leaderboard")
    public ResponseEntity<List<TeacherService.LeaderboardEntry>> getLeaderboard(@PathVariable Long id) {
        return ResponseEntity.ok(teacherService.getClassroomLeaderboard(id));
    }

    // ──── TEACHER QUESTIONS ────────────────────────────────────────

    @GetMapping("/questions")
    public ResponseEntity<List<QuestionResponse>> getMyQuestions() {
        User teacher = getCurrentUser();
        return ResponseEntity.ok(teacherService.getTeacherQuestions(teacher.getId()));
    }
}   