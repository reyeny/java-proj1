package iitu.edu.laba3.service;


import iitu.edu.laba3.dto.StudentRequestDto;
import iitu.edu.laba3.dto.StudentResponseDto;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface StudentService {
    CompletableFuture<List<StudentResponseDto>> getAll();
    CompletableFuture<StudentResponseDto> getById(Long id);
    CompletableFuture<StudentResponseDto> save(StudentRequestDto dto);
    CompletableFuture<Void> delete(Long id);
    CompletableFuture<Void> enroll(Long studentId, Long courseId);
    CompletableFuture<Void> unenroll(Long studentId, Long courseId);
}