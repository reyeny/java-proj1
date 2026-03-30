package iitu.edu.laba3.controller;

import iitu.edu.laba3.dto.CourseRequestDto;
import iitu.edu.laba3.dto.CourseResponseDto;
import iitu.edu.laba3.service.CourseService;
import iitu.edu.laba3.service.StudentService;
import iitu.edu.laba3.service.TeacherService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.async.DeferredResult;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Controller
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;
    private final TeacherService teacherService;
    private final StudentService studentService;

    @Autowired
    public CourseController(CourseService courseService,
                            TeacherService teacherService,
                            StudentService studentService) {
        this.courseService = courseService;
        this.teacherService = teacherService;
        this.studentService = studentService;
    }

    @GetMapping
    public DeferredResult<ModelAndView> list() {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();
        courseService.getAll()
                .thenAccept(courses -> {
                    ModelAndView mav = new ModelAndView("courses/list");
                    mav.addObject("courses", courses);
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading courses: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });
        return deferredResult;
    }

    @GetMapping("/new")
    public DeferredResult<ModelAndView> createForm() {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();

        CompletableFuture<List<Object>> teachersFuture = teacherService.getAll()
                .thenApply(teachers -> (List<Object>) (List<?>) teachers);
        CompletableFuture<List<Object>> studentsFuture = studentService.getAll()
                .thenApply(students -> (List<Object>) (List<?>) students);

        CompletableFuture.allOf(teachersFuture, studentsFuture)
                .thenRun(() -> {
                    ModelAndView mav = new ModelAndView("courses/form");
                    mav.addObject("courseRequest", new CourseRequestDto());
                    mav.addObject("teachers", teachersFuture.join());
                    mav.addObject("students", studentsFuture.join());
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading form data: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });

        return deferredResult;
    }

    @PostMapping
    public DeferredResult<String> create(@Valid @ModelAttribute("courseRequest") CourseRequestDto request,
                                         BindingResult result,
                                         Model model) {
        DeferredResult<String> deferredResult = new DeferredResult<>();

        if (result.hasErrors()) {
            CompletableFuture<List<Object>> teachersFuture = teacherService.getAll()
                    .thenApply(teachers -> (List<Object>) (List<?>) teachers);
            CompletableFuture<List<Object>> studentsFuture = studentService.getAll()
                    .thenApply(students -> (List<Object>) (List<?>) students);
            CompletableFuture.allOf(teachersFuture, studentsFuture)
                    .thenRun(() -> {
                        model.addAttribute("teachers", teachersFuture.join());
                        model.addAttribute("students", studentsFuture.join());
                        deferredResult.setResult("courses/form");
                    })
                    .exceptionally(ex -> {
                        deferredResult.setErrorResult("error");
                        return null;
                    });
            return deferredResult;
        }

        courseService.save(request)
                .thenRun(() -> deferredResult.setResult("redirect:/courses"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });

        return deferredResult;
    }

    @GetMapping("/{id}/edit")
    public DeferredResult<ModelAndView> editForm(@PathVariable Long id) {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();

        CompletableFuture<CourseResponseDto> courseFuture = courseService.getById(id);
        CompletableFuture<List<Object>> teachersFuture = teacherService.getAll()
                .thenApply(teachers -> (List<Object>) (List<?>) teachers);
        CompletableFuture<List<Object>> studentsFuture = studentService.getAll()
                .thenApply(students -> (List<Object>) (List<?>) students);

        CompletableFuture.allOf(courseFuture, teachersFuture, studentsFuture)
                .thenRun(() -> {
                    CourseResponseDto course = courseFuture.join();
                    CourseRequestDto request = new CourseRequestDto();
                    request.setId(course.getId());
                    request.setCourseName(course.getCourseName());
                    request.setTeacherId(course.getTeacher() != null ? course.getTeacher().getId() : null);
                    if (course.getStudents() != null) {
                        course.getStudents().forEach(s -> request.getStudentIds().add(s.getId()));
                    }

                    ModelAndView mav = new ModelAndView("courses/form");
                    mav.addObject("courseRequest", request);
                    mav.addObject("teachers", teachersFuture.join());
                    mav.addObject("students", studentsFuture.join());
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading course data: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });

        return deferredResult;
    }

    @PostMapping("/{id}")
    public DeferredResult<String> update(@PathVariable Long id,
                                         @Valid @ModelAttribute("courseRequest") CourseRequestDto request,
                                         BindingResult result,
                                         Model model) {
        DeferredResult<String> deferredResult = new DeferredResult<>();

        if (result.hasErrors()) {
            CompletableFuture<List<Object>> teachersFuture = teacherService.getAll()
                    .thenApply(teachers -> (List<Object>) (List<?>) teachers);
            CompletableFuture<List<Object>> studentsFuture = studentService.getAll()
                    .thenApply(students -> (List<Object>) (List<?>) students);
            CompletableFuture.allOf(teachersFuture, studentsFuture)
                    .thenRun(() -> {
                        model.addAttribute("teachers", teachersFuture.join());
                        model.addAttribute("students", studentsFuture.join());
                        deferredResult.setResult("courses/form");
                    })
                    .exceptionally(ex -> {
                        deferredResult.setErrorResult("error");
                        return null;
                    });
            return deferredResult;
        }

        request.setId(id);
        courseService.save(request)
                .thenRun(() -> deferredResult.setResult("redirect:/courses"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });

        return deferredResult;
    }

    @PostMapping("/{id}/delete")
    public DeferredResult<String> delete(@PathVariable Long id) {
        DeferredResult<String> deferredResult = new DeferredResult<>();
        courseService.delete(id)
                .thenRun(() -> deferredResult.setResult("redirect:/courses"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }
}