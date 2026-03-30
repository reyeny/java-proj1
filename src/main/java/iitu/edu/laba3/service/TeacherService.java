package iitu.edu.laba3.service;

import iitu.edu.laba3.dto.TeacherRequestDto;
import iitu.edu.laba3.dto.TeacherResponseDto;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface TeacherService {
    CompletableFuture<List<TeacherResponseDto>> getAll();
    CompletableFuture<TeacherResponseDto> getById(Long id);
    CompletableFuture<TeacherResponseDto> save(TeacherRequestDto dto);
    CompletableFuture<Void> delete(Long id);
}