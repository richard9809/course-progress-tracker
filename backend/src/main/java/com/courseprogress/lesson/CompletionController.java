package com.courseprogress.lesson;

import com.courseprogress.lesson.CompletionService.CompletionResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students/{studentId}/lessons/{lessonId}/completion")
public class CompletionController {

    private final CompletionService completion;

    public CompletionController(CompletionService completion) {
        this.completion = completion;
    }

    @PutMapping
    public CompletionResult complete(@PathVariable long studentId, @PathVariable long lessonId) {
        return completion.complete(studentId, lessonId);
    }

    @DeleteMapping
    public CompletionResult uncomplete(@PathVariable long studentId, @PathVariable long lessonId) {
        return completion.uncomplete(studentId, lessonId);
    }
}
