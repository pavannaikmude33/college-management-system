package com.pavan.college.controller;
import com.pavan.college.entity.*;
import com.pavan.college.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.util.List;
@Controller @RequestMapping("/faculty")
public class FacultyController {
    private final FacultyService facultyService; private final AcademicService academic;
    private final AttendanceService attendance; private final ResultService results;
    public FacultyController(FacultyService f, AcademicService a, AttendanceService at, ResultService r) {
        facultyService=f; academic=a; attendance=at; results=r;
    }
    private Faculty me(Authentication auth) { return facultyService.byUsername(auth.getName()); }
    @GetMapping("/dashboard") public String dashboard(Authentication auth, Model m) {
        Faculty f = me(auth);
        m.addAttribute("faculty", f);
        m.addAttribute("subjects", academic.subjectsByFaculty(f.getId()));
        m.addAttribute("timetable", academic.timetableForFaculty(f.getId()));
        m.addAttribute("announcements", academic.announcements());
        return "faculty/dashboard";
    }
    @GetMapping("/subjects") public String subjects(Authentication auth, Model m) {
        m.addAttribute("subjects", academic.subjectsByFaculty(me(auth).getId()));
        return "faculty/subjects";
    }
    @GetMapping("/students") public String students(Authentication auth, @RequestParam(required=false) Long subjectId, Model m) {
        var mySubjects = academic.subjectsByFaculty(me(auth).getId());
        m.addAttribute("subjects", mySubjects); m.addAttribute("subjectId", subjectId);
        if (subjectId != null) {
            m.addAttribute("students", attendance.studentsForSubject(subjectId));
            m.addAttribute("attendanceService", attendance);
        }
        return "faculty/students";
    }
    @GetMapping("/attendance/mark") public String markForm(Authentication auth, @RequestParam(required=false) Long subjectId,
            @RequestParam(required=false) LocalDate date, Model m) {
        m.addAttribute("subjects", academic.subjectsByFaculty(me(auth).getId()));
        m.addAttribute("subjectId", subjectId);
        m.addAttribute("date", date != null ? date : LocalDate.now());
        m.addAttribute("statuses", AttendanceStatus.values());
        if (subjectId != null) m.addAttribute("students", attendance.studentsForSubject(subjectId));
        return "faculty/attendance-mark";
    }
    @PostMapping("/attendance/mark") public String mark(Authentication auth, @RequestParam Long subjectId,
            @RequestParam LocalDate date, @RequestParam(required=false) List<Long> studentIds,
            @RequestParam(required=false) List<AttendanceStatus> statuses, RedirectAttributes ra) {
        if (studentIds == null || studentIds.isEmpty()) { ra.addFlashAttribute("error", "No students enrolled in this subject."); return "redirect:/faculty/attendance/mark?subjectId="+subjectId; }
        int n = attendance.markBulk(subjectId, date, studentIds, statuses, me(auth));
        ra.addFlashAttribute("success", "Attendance saved for " + n + " student(s) on " + date + ".");
        return "redirect:/faculty/attendance?subjectId=" + subjectId;
    }
    @GetMapping("/attendance") public String attendanceList(Authentication auth, @RequestParam(required=false) Long subjectId, Model m) {
        m.addAttribute("subjects", academic.subjectsByFaculty(me(auth).getId())); m.addAttribute("subjectId", subjectId);
        var records = attendance.findAll();
        if (subjectId != null) records = records.stream().filter(a -> a.getSubject().getId().equals(subjectId)).toList();
        m.addAttribute("records", records); m.addAttribute("statuses", AttendanceStatus.values());
        return "faculty/attendance-list";
    }
    @PostMapping("/attendance/{id}/update") public String attendanceUpdate(@PathVariable Long id,
            @RequestParam AttendanceStatus status, RedirectAttributes ra) {
        attendance.updateStatus(id, status);
        ra.addFlashAttribute("success", "Attendance updated to " + status + ".");
        return "redirect:/faculty/attendance";
    }
    @GetMapping("/marks") public String marksForm(Authentication auth, @RequestParam(required=false) Long subjectId,
            @RequestParam(required=false) Long examinationId, Model m) {
        m.addAttribute("subjects", academic.subjectsByFaculty(me(auth).getId()));
        m.addAttribute("examinations", academic.examinations());
        m.addAttribute("subjectId", subjectId); m.addAttribute("examinationId", examinationId);
        if (subjectId != null) m.addAttribute("students", attendance.studentsForSubject(subjectId));
        return "faculty/marks";
    }
    @PostMapping("/marks") public String marksSave(@RequestParam Long subjectId, @RequestParam Long examinationId,
            @RequestParam(required=false) List<Long> studentIds, @RequestParam(required=false) List<Double> marks,
            RedirectAttributes ra) {
        if (studentIds == null || studentIds.isEmpty()) { ra.addFlashAttribute("error", "No students to enter marks for."); return "redirect:/faculty/marks"; }
        try {
            int n = results.saveBulk(examinationId, subjectId, studentIds, marks);
            ra.addFlashAttribute("success", "Marks saved for " + n + " student(s); grades calculated automatically.");
        } catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/faculty/performance?subjectId=" + subjectId;
    }
    @GetMapping("/performance") public String performance(Authentication auth, @RequestParam(required=false) Long subjectId, Model m) {
        m.addAttribute("subjects", academic.subjectsByFaculty(me(auth).getId())); m.addAttribute("subjectId", subjectId);
        var list = results.findAll();
        if (subjectId != null) list = list.stream().filter(r -> r.getSubject().getId().equals(subjectId)).toList();
        m.addAttribute("results", list);
        return "faculty/performance";
    }
    @GetMapping("/timetable") public String timetable(Authentication auth, Model m) {
        m.addAttribute("entries", academic.timetableForFaculty(me(auth).getId())); return "faculty/timetable";
    }
    @GetMapping("/announcements") public String announcements(Model m) {
        m.addAttribute("announcements", academic.announcements()); return "faculty/announcements";
    }
}
