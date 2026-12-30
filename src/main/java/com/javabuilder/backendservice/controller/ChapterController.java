package com.javabuilder.backendservice.controller;

import com.javabuilder.backendservice.dto.request.CreateChapterRequest;
import com.javabuilder.backendservice.dto.request.UpdateChapterRequest;
import com.javabuilder.backendservice.dto.response.ApiResponse;
import com.javabuilder.backendservice.dto.response.ChapterDetailResponse;
import com.javabuilder.backendservice.dto.response.CreateChapterResponse;
import com.javabuilder.backendservice.service.ChapterService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/chapters")
public class ChapterController {

    private final ChapterService chapterService;

    @PreAuthorize("hasAuthority('ADMIN')")
    @PostMapping("/{courseId}")
    public ApiResponse<CreateChapterResponse> createChapter(@PathVariable Long courseId,
                                                            @RequestBody CreateChapterRequest request) {
        var data = chapterService.createChapter(courseId, request);
        return ApiResponse
                .<CreateChapterResponse>builder()
                .status("success")
                .message("Chapter create successfully")
                .data(data)
                .build();
    }

    @GetMapping("/course/{courseId}")
    public ApiResponse<List<ChapterDetailResponse>> getAllChapter(@PathVariable Long courseId) {
        var data = chapterService.getAllChapterDetails(courseId);
        return ApiResponse
                .<List<ChapterDetailResponse>>builder()
                .status("success")
                .message("Get All Chapters success")
                .data(data)
                .build();
    }

    @GetMapping("/{chapterId}")
    public ApiResponse<ChapterDetailResponse> getChapter(@PathVariable Long chapterId) {
        var data = chapterService.getChapterById(chapterId);
        return ApiResponse
                .<ChapterDetailResponse>builder()
                .status("success")
                .message("Get Chapter By ID")
                .data(data)
                .build();
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @DeleteMapping("/{chapterId}")
    public void deleteChapter(@PathVariable Long chapterId) {
        chapterService.deleteChapterById(chapterId);
    }

    @PreAuthorize("hasAuthority('ADMIN')")
    @PutMapping("/{chapterId}")
    public ApiResponse<ChapterDetailResponse> updateChapter(@PathVariable Long chapterId,
                                                            @RequestBody UpdateChapterRequest request) {
        var data = chapterService.updateChapterById(chapterId, request);
        return ApiResponse
                .<ChapterDetailResponse>builder()
                .status("success")
                .message("Update Chapter success")
                .data(data)
                .build();
    }
}
