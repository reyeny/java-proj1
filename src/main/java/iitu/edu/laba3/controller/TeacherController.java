package iitu.edu.laba3.controller;

import iitu.edu.laba3.dto.TeacherRequestDto;
import iitu.edu.laba3.dto.TeacherResponseDto;
import iitu.edu.laba3.service.TeacherService;
import iitu.edu.laba3.service.UserService;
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
@RequestMapping("/teachers")
public class TeacherController {

    private final TeacherService teacherService;
    private final UserService userService;

    @Autowired
    public TeacherController(TeacherService teacherService, UserService userService) {
        this.teacherService = teacherService;
        this.userService = userService;
    }

    @GetMapping
    public DeferredResult<ModelAndView> list() {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();
        teacherService.getAll()
                .thenAccept(teachers -> {
                    ModelAndView mav = new ModelAndView("teachers/list");
                    mav.addObject("teachers", teachers);
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading teachers: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });
        return deferredResult;
    }

    @GetMapping("/new")
    public DeferredResult<ModelAndView> createForm() {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();
        userService.getAll()
                .thenAccept(users -> {
                    ModelAndView mav = new ModelAndView("teachers/form");
                    mav.addObject("teacherRequest", new TeacherRequestDto());
                    mav.addObject("users", users);
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading users: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });
        return deferredResult;
    }

    @PostMapping
    public DeferredResult<String> create(@Valid @ModelAttribute("teacherRequest") TeacherRequestDto request,
                                         BindingResult result,
                                         Model model) {
        DeferredResult<String> deferredResult = new DeferredResult<>();

        if (result.hasErrors()) {
            userService.getAll()
                    .thenAccept(users -> {
                        model.addAttribute("users", users);
                        deferredResult.setResult("teachers/form");
                    })
                    .exceptionally(ex -> {
                        deferredResult.setErrorResult("error");
                        return null;
                    });
            return deferredResult;
        }

        teacherService.save(request)
                .thenRun(() -> deferredResult.setResult("redirect:/teachers"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }

    @GetMapping("/{id}/edit")
    public DeferredResult<ModelAndView> editForm(@PathVariable Long id) {
        DeferredResult<ModelAndView> deferredResult = new DeferredResult<>();

        CompletableFuture<TeacherResponseDto> teacherFuture = teacherService.getById(id);
        CompletableFuture<List<Object>> usersFuture = userService.getAll()
                .thenApply(users -> (List<Object>) (List<?>) users);

        CompletableFuture.allOf(teacherFuture, usersFuture)
                .thenRun(() -> {
                    TeacherResponseDto teacher = teacherFuture.join();
                    TeacherRequestDto request = new TeacherRequestDto();
                    request.setId(teacher.getId());
                    request.setTeacherName(teacher.getTeacherName());
                    request.setEmail(teacher.getEmail());
                    if (teacher.getUser() != null) {
                        request.setUserId(teacher.getUser().getId());
                    }

                    ModelAndView mav = new ModelAndView("teachers/form");
                    mav.addObject("teacherRequest", request);
                    mav.addObject("users", usersFuture.join());
                    deferredResult.setResult(mav);
                })
                .exceptionally(ex -> {
                    ModelAndView errorMav = new ModelAndView("error");
                    errorMav.addObject("message", "Error loading teacher data: " + ex.getMessage());
                    deferredResult.setErrorResult(errorMav);
                    return null;
                });
        return deferredResult;
    }

    @PostMapping("/{id}")
    public DeferredResult<String> update(@PathVariable Long id,
                                         @Valid @ModelAttribute("teacherRequest") TeacherRequestDto request,
                                         BindingResult result,
                                         Model model) {
        DeferredResult<String> deferredResult = new DeferredResult<>();

        if (result.hasErrors()) {
            userService.getAll()
                    .thenAccept(users -> {
                        model.addAttribute("users", users);
                        deferredResult.setResult("teachers/form");
                    })
                    .exceptionally(ex -> {
                        deferredResult.setErrorResult("error");
                        return null;
                    });
            return deferredResult;
        }

        request.setId(id);
        teacherService.save(request)
                .thenRun(() -> deferredResult.setResult("redirect:/teachers"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }

    @PostMapping("/{id}/delete")
    public DeferredResult<String> delete(@PathVariable Long id) {
        DeferredResult<String> deferredResult = new DeferredResult<>();
        teacherService.delete(id)
                .thenRun(() -> deferredResult.setResult("redirect:/teachers"))
                .exceptionally(ex -> {
                    deferredResult.setErrorResult("error");
                    return null;
                });
        return deferredResult;
    }
}