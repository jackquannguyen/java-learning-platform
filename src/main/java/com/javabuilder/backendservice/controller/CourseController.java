package com.javabuilder.backendservice.controller;

import com.javabuilder.backendservice.dto.request.CreateCourseRequest;
import com.javabuilder.backendservice.dto.request.UpdateCourseRequest;
import com.javabuilder.backendservice.dto.response.ApiResponse;
import com.javabuilder.backendservice.dto.response.CourseDetailResponse;
import com.javabuilder.backendservice.dto.response.CreateCourseResponse;
import com.javabuilder.backendservice.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping
    public ApiResponse<CreateCourseResponse> createCourse(@RequestBody CreateCourseRequest request) {
        var data = courseService.createCourse(request);
        return ApiResponse.<CreateCourseResponse>builder()
                .status("success")
                .message("Course create success")
                .data(data)
                .build();
    }

    @GetMapping("/{id}")
    public ApiResponse<CourseDetailResponse> findById(@PathVariable Long id) {
        var data = courseService.findById(id);
        return ApiResponse.<CourseDetailResponse>builder()
                .status("success")
                .message("Find Course success")
                .data(data)
                .build();
    }

    @GetMapping
    public ApiResponse<List<CourseDetailResponse>> getCourses() {
        var data = courseService.getCourses();
        return ApiResponse.<List<CourseDetailResponse>>builder()
                .status("success")
                .message("Get All Courses success")
                .data(data)
                .build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) {
        courseService.deleteById(id);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{id}")
    public ApiResponse<CourseDetailResponse> updateCourse(@PathVariable Long id,
                                                          @RequestBody UpdateCourseRequest request) {
        var data = courseService.updateCourseById(id, request);
        return ApiResponse.<CourseDetailResponse>builder()
                .status("success")
                .message("Update Course success")
                .data(data)
                .build();
    }

    @GetMapping("/search")
    public ApiResponse<List<CourseDetailResponse>> searchCourse(@RequestParam String keyword) {
        var data = courseService.searchCourse(keyword);
        return ApiResponse.<List<CourseDetailResponse>>builder()
                .status("success")
                .message("Search Course success")
                .data(data)
                .build();
    }
}
