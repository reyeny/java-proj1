package iitu.edu.laba3.service.impl;

import iitu.edu.laba3.dto.StudentRequestDto;
import iitu.edu.laba3.dto.StudentResponseDto;
import iitu.edu.laba3.dto.UserResponseDto;
import iitu.edu.laba3.entity.Course;
import iitu.edu.laba3.entity.Student;
import iitu.edu.laba3.entity.User;
import iitu.edu.laba3.exception.NotFoundException;
import iitu.edu.laba3.repository.CourseRepository;
import iitu.edu.laba3.repository.StudentRepository;
import iitu.edu.laba3.repository.UserRepository;
import iitu.edu.laba3.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Autowired
    public StudentServiceImpl(StudentRepository studentRepository,
                              UserRepository userRepository,
                              CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    private StudentResponseDto mapToResponse(Student student) {
        StudentResponseDto dto = new StudentResponseDto();
        dto.setId(student.getId());
        dto.setStudentName(student.getStudentName());
        dto.setEmail(student.getEmail());

        if (student.getUser() != null) {
            UserResponseDto userDto = new UserResponseDto();
            userDto.setId(student.getUser().getId());
            userDto.setUserName(student.getUser().getUserName());
            userDto.setEmail(student.getUser().getEmail());
            dto.setUser(userDto);
        }
        return dto;
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<List<StudentResponseDto>> getAll() {
        List<Student> students = studentRepository.findAll();
        List<StudentResponseDto> dtos = students.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return CompletableFuture.completedFuture(dtos);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<StudentResponseDto> getById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student not found: " + id));
        return CompletableFuture.completedFuture(mapToResponse(student));
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<StudentResponseDto> save(StudentRequestDto dto) {
        if (dto == null) throw new IllegalStateException("StudentDto is null");
        if (dto.getStudentName() == null || dto.getStudentName().isBlank())
            throw new IllegalStateException("Student name cannot be empty");
        if (dto.getEmail() == null || dto.getEmail().isBlank())
            throw new IllegalStateException("Email cannot be empty");

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new NotFoundException("User not found: " + dto.getUserId()));

        Student student = (dto.getId() != null)
                ? studentRepository.findById(dto.getId()).orElse(new Student())
                : new Student();

        student.setStudentName(dto.getStudentName().trim());
        student.setEmail(dto.getEmail().trim());
        student.setUser(user);

        Student saved = studentRepository.save(student);
        return CompletableFuture.completedFuture(mapToResponse(saved));
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Void> delete(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new NotFoundException("Student not found: " + id);
        }
        studentRepository.deleteById(id);
        return CompletableFuture.completedFuture(null);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Void> enroll(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found: " + courseId));

        student.getCourses().add(course);
        studentRepository.save(student);
        return CompletableFuture.completedFuture(null);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Void> unenroll(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found: " + courseId));

        student.getCourses().remove(course);
        studentRepository.save(student);
        return CompletableFuture.completedFuture(null);
    }
}