package iitu.edu.laba3.service;

import iitu.edu.laba3.dto.UserRequestDto;
import iitu.edu.laba3.dto.UserResponseDto;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface UserService {
    CompletableFuture<List<UserResponseDto>> getAll();
    CompletableFuture<UserResponseDto> getById(Long id);
    CompletableFuture<UserResponseDto> save(UserRequestDto dto);
    CompletableFuture<Void> delete(Long id);
}