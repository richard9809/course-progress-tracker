package com.courseprogress.student;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    public record StudentResponse(long id, String name) {
    }

    private final StudentRepository students;

    public StudentController(StudentRepository students) {
        this.students = students;
    }

    @GetMapping
    public List<StudentResponse> list() {
        return students.findAllByOrderByIdAsc().stream()
                .map(s -> new StudentResponse(s.getId(), s.getName()))
                .toList();
    }
}
