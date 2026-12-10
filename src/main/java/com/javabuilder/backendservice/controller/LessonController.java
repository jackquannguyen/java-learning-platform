package com.javabuilder.backendservice.controller;

import com.javabuilder.backendservice.dto.request.CreateLessonRequest;
import com.javabuilder.backendservice.dto.request.UpdateLessonRequest;
import com.javabuilder.backendservice.dto.response.ApiResponse;
import com.javabuilder.backendservice.dto.response.CreateLessonResponse;
import com.javabuilder.backendservice.dto.response.LessonDetailResponse;
import com.javabuilder.backendservice.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.swing.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/lessons")
public class LessonController {

    private final LessonService lessonService;

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/{chapterId}")
    public ApiResponse<CreateLessonResponse> createLesson(
            @PathVariable Long chapterId,
            @RequestBody CreateLessonRequest request) {
        var data = lessonService.createLesson(chapterId, request);
        return ApiResponse.<CreateLessonResponse>builder()
                .status("success")
                .message("Lesson create success")
                .data(data)
                .build();
    }

    @GetMapping("/chapter/{chapterId}")
    public ApiResponse<List<LessonDetailResponse>> getAllLessons(@PathVariable Long chapterId) {
        var data = lessonService.getAllLessonDetails(chapterId);
        return ApiResponse.<List<LessonDetailResponse>>builder()
                .status("success")
                .message("Get All Lessons success")
                .data(data)
                .build();
    }

    @GetMapping("/{lessonId}")
    public ApiResponse<LessonDetailResponse> getLesson(@PathVariable Long lessonId) {
        var data = lessonService.getLessonById(lessonId);
        return ApiResponse.<LessonDetailResponse>builder()
                .status("success")
                .message("Get Lesson success")
                .data(data)
                .build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{lessonId}")
    public void deleteLesson(@PathVariable Long lessonId) {
        lessonService.deleteLessonById(lessonId);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{lessonId}")
    public ApiResponse<LessonDetailResponse> updateLesson(
            @PathVariable Long lessonId,
            @RequestBody UpdateLessonRequest request) {
        var data = lessonService.updateLessonById(lessonId, request);
        return ApiResponse.<LessonDetailResponse>builder()
                .status("success")
                .message("Update Lesson success")
                .data(data)
                .build();
    }

}
