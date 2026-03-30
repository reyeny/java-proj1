package iitu.edu.laba3.service.impl;

import iitu.edu.laba3.dto.UserRequestDto;
import iitu.edu.laba3.dto.UserResponseDto;
import iitu.edu.laba3.entity.User;
import iitu.edu.laba3.exception.NotFoundException;
import iitu.edu.laba3.repository.UserRepository;
import iitu.edu.laba3.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private UserResponseDto mapToResponse(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setUserName(user.getUserName());
        dto.setEmail(user.getEmail());
        return dto;
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<List<UserResponseDto>> getAll() {
        List<User> users = userRepository.findAll();
        List<UserResponseDto> dtos = users.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return CompletableFuture.completedFuture(dtos);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<UserResponseDto> getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
        return CompletableFuture.completedFuture(mapToResponse(user));
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<UserResponseDto> save(UserRequestDto dto) {
        if (dto == null) throw new IllegalStateException("UserDto is null");
        if (dto.getUserName() == null || dto.getUserName().isBlank())
            throw new IllegalStateException("Username cannot be empty");
        if (dto.getEmail() == null || dto.getEmail().isBlank())
            throw new IllegalStateException("Email cannot be empty");

        User user = (dto.getId() != null)
                ? userRepository.findById(dto.getId()).orElse(new User())
                : new User();

        user.setUserName(dto.getUserName().trim());
        user.setEmail(dto.getEmail().trim());

        User saved = userRepository.save(user);
        return CompletableFuture.completedFuture(mapToResponse(saved));
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Void> delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException("User not found: " + id);
        }
        userRepository.deleteById(id);
        return CompletableFuture.completedFuture(null);
    }
}