package iitu.edu.laba3.dto;

import iitu.edu.laba3.service.validation.UniqueField;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class StudentRequestDto {
    private Long id;

    @NotBlank(message = "Student name cannot be empty")
    @Size(min = 3, max = 20, message = "Student name must be between 3 and 20 characters")
    private String studentName;

    @NotBlank(message = "Email cannot be empty")
    @Email(message = "Email must be valid")
    @UniqueField(fieldName = "studentEmail", message = "Email already exists")
    private String email;

    @NotNull(message = "User ID is required")
    private Long userId;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}