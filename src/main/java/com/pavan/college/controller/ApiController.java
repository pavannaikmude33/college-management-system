package com.pavan.college.controller;
import com.pavan.college.dto.ApiDtos;
import com.pavan.college.service.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
/** Secured REST APIs (session-authenticated). See docs/PROJECT_DOCUMENTATION.md. */
@RestController @RequestMapping("/api")
public class ApiController {
    private final StudentService students; private final FacultyService faculty;
    private final AcademicService academic; private final FeeService fees;
    public ApiController(StudentService s, FacultyService f, AcademicService a, FeeService fe) {
        students=s; faculty=f; academic=a; fees=fe;
    }
    @GetMapping("/stats") public ApiDtos.Stats stats() {
        return new ApiDtos.Stats(students.count(), faculty.count(), academic.departmentCount(),
            academic.courseCount(), academic.subjectCount(), fees.totalCollected(), academic.announcements().size());
    }
    @GetMapping("/students") public List<ApiDtos.StudentDto> students(@RequestParam(required=false) String q) {
        return students.search(q).stream().map(s -> new ApiDtos.StudentDto(s.getId(), s.getRollNumber(),
            s.getFullName(), s.getEmail(), s.getDepartment().getName(), s.getCourse().getName(), s.getSemester())).toList();
    }
    @GetMapping("/announcements") public List<ApiDtos.AnnouncementDto> announcements() {
        return academic.announcements().stream().map(a -> new ApiDtos.AnnouncementDto(a.getId(), a.getTitle(),
            a.getContent(), a.getTargetRole(), String.valueOf(a.getCreatedDate()))).toList();
    }
}
