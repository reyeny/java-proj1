package iitu.edu.laba3.service.impl;

import iitu.edu.laba3.dto.CourseRequestDto;
import iitu.edu.laba3.dto.CourseResponseDto;
import iitu.edu.laba3.dto.StudentResponseDto;
import iitu.edu.laba3.dto.TeacherResponseDto;
import iitu.edu.laba3.entity.Course;
import iitu.edu.laba3.entity.Student;
import iitu.edu.laba3.entity.Teacher;
import iitu.edu.laba3.exception.NotFoundException;
import iitu.edu.laba3.repository.CourseRepository;
import iitu.edu.laba3.repository.StudentRepository;
import iitu.edu.laba3.repository.TeacherRepository;
import iitu.edu.laba3.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;

    @Autowired
    public CourseServiceImpl(CourseRepository courseRepository,
                             TeacherRepository teacherRepository,
                             StudentRepository studentRepository) {
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
    }

    // Helper methods to map entity to response
    private CourseResponseDto mapToResponse(Course course) {
        CourseResponseDto dto = new CourseResponseDto();
        dto.setId(course.getId());
        dto.setCourseName(course.getCourseName());

        if (course.getTeacher() != null) {
            dto.setTeacher(mapTeacherToResponse(course.getTeacher()));
        }

        if (course.getStudents() != null && !course.getStudents().isEmpty()) {
            List<StudentResponseDto> studentDtos = course.getStudents().stream()
                    .map(this::mapStudentToResponse)
                    .collect(Collectors.toList());
            dto.setStudents(studentDtos);
        }

        return dto;
    }

    private TeacherResponseDto mapTeacherToResponse(Teacher teacher) {
        TeacherResponseDto dto = new TeacherResponseDto();
        dto.setId(teacher.getId());
        dto.setTeacherName(teacher.getTeacherName());
        dto.setEmail(teacher.getEmail());
        // user mapping можно добавить при необходимости
        return dto;
    }

    private StudentResponseDto mapStudentToResponse(Student student) {
        StudentResponseDto dto = new StudentResponseDto();
        dto.setId(student.getId());
        dto.setStudentName(student.getStudentName());
        dto.setEmail(student.getEmail());
        // user mapping можно добавить
        return dto;
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<List<CourseResponseDto>> getAll() {
        List<Course> courses = courseRepository.findAll();
        List<CourseResponseDto> dtos = courses.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return CompletableFuture.completedFuture(dtos);
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<CourseResponseDto> getById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Course not found: " + id));
        return CompletableFuture.completedFuture(mapToResponse(course));
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<CourseResponseDto> save(CourseRequestDto dto) {
        Course course = (dto.getId() != null)
                ? courseRepository.findById(dto.getId()).orElse(new Course())
                : new Course();

        course.setCourseName(dto.getCourseName().trim());

        Teacher teacher = teacherRepository.findById(dto.getTeacherId())
                .orElseThrow(() -> new NotFoundException("Teacher not found: " + dto.getTeacherId()));
        course.setTeacher(teacher);

        if (dto.getStudentIds() != null) {
            List<Student> newStudents = dto.getStudentIds().stream()
                    .map(sid -> studentRepository.findById(sid)
                            .orElseThrow(() -> new NotFoundException("Student not found: " + sid)))
                    .collect(Collectors.toList());
            course.getStudents().clear();
            course.getStudents().addAll(newStudents);
        }

        Course saved = courseRepository.save(course);
        return CompletableFuture.completedFuture(mapToResponse(saved));
    }

    @Async("asyncExecutor")
    @Override
    public CompletableFuture<Void> delete(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new NotFoundException("Course not found: " + id);
        }
        courseRepository.deleteById(id);
        return CompletableFuture.completedFuture(null);
    }
}