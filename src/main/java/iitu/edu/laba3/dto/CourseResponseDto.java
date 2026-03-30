package iitu.edu.laba3.dto;

import java.util.ArrayList;
import java.util.List;

public class CourseResponseDto {
    private Long id;
    private String courseName;
    private TeacherResponseDto teacher;
    private List<StudentResponseDto> students = new ArrayList<>();

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public TeacherResponseDto getTeacher() { return teacher; }
    public void setTeacher(TeacherResponseDto teacher) { this.teacher = teacher; }

    public List<StudentResponseDto> getStudents() { return students; }
    public void setStudents(List<StudentResponseDto> students) { this.students = students; }
}