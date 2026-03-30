package iitu.edu.laba3.service.impl;

import iitu.edu.laba3.dto.TeacherRequestDto;
import iitu.edu.laba3.dto.TeacherResponseDto;
import iitu.edu.laba3.dto.UserResponseDto;
import iitu.edu.laba3.entity.Teacher;
import iitu.edu.laba3.entity.User;
import iitu.edu.laba3.exception.NotFoundException;
import iitu.edu.laba3.repository.TeacherRepository;
import iitu.edu.laba3.repository.UserRepository;
import iitu.edu.laba3.service.TeacherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Transactional
public class TeacherServiceImpl implements TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;

    @Autowired
    public TeacherServiceImpl(TeacherRepository teacherRepository, UserRepository userRepository) {
        this.teacherRepository = teacherRepository;
        this.userRepository = userRepository;
    }

    private TeacherResponseDto mapToResponse(Teacher teacher) {
        TeacherResponseDto dto = new TeacherResponseDto();
        dto.setId(teacher.getId());
        dto.setTeacherName(teacher.getTeacherName());
        dto.setEmail(teacher.getEmail());

        if (teacher.getUser() != null) {
            UserResponseDto userDto = new UserResponseDto();
            userDto.setId(teacher.getUser().getId());
            userDto.setUserName(teacher.getUser().getUserName());
            userDto.setEmail(teacher.getUser().getEmail());
            dto.setUser(userDto);
        }
        return dto;
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<List<TeacherResponseDto>> getAll() {
        List<Teacher> teachers = teacherRepository.findAll();
        List<TeacherResponseDto> dtos = teachers.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return CompletableFuture.completedFuture(dtos);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<TeacherResponseDto> getById(Long id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Teacher not found: " + id));
        return CompletableFuture.completedFuture(mapToResponse(teacher));
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<TeacherResponseDto> save(TeacherRequestDto dto) {
        if (dto == null) throw new IllegalStateException("TeacherDto is null");
        if (dto.getTeacherName() == null || dto.getTeacherName().isBlank())
            throw new IllegalStateException("Teacher name cannot be empty");
        if (dto.getEmail() == null || dto.getEmail().isBlank())
            throw new IllegalStateException("Email cannot be empty");

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found: " + dto.getUserId()));

        Teacher teacher = (dto.getId() != null)
                ? teacherRepository.findById(dto.getId()).orElse(new Teacher())
                : new Teacher();

        teacher.setTeacherName(dto.getTeacherName().trim());
        teacher.setEmail(dto.getEmail().trim());
        teacher.setUser(user);

        Teacher saved = teacherRepository.save(teacher);
        return CompletableFuture.completedFuture(mapToResponse(saved));
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Void> delete(Long id) {
        if (!teacherRepository.existsById(id)) {
            throw new NotFoundException("Teacher not found: " + id);
        }
        teacherRepository.deleteById(id);
        return CompletableFuture.completedFuture(null);
    }
}