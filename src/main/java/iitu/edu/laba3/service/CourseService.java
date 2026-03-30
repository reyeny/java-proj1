package iitu.edu.laba3.service;


import iitu.edu.laba3.dto.CourseRequestDto;
import iitu.edu.laba3.dto.CourseResponseDto;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface CourseService {
    CompletableFuture<List<CourseResponseDto>> getAll();
    CompletableFuture<CourseResponseDto> getById(Long id);
    CompletableFuture<CourseResponseDto> save(CourseRequestDto dto);
    CompletableFuture<Void> delete(Long id);
}