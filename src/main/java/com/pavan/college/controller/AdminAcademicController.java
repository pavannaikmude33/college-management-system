package com.pavan.college.controller;
import com.pavan.college.entity.*;
import com.pavan.college.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.function.Supplier;
@Controller @RequestMapping("/admin")
public class AdminAcademicController {
    private final AcademicService academic; private final FacultyService faculty;
    public AdminAcademicController(AcademicService a, FacultyService f) { academic=a; faculty=f; }
    private String save(Supplier<Object> action, String ok, String redirect, RedirectAttributes ra) {
        try { action.get(); ra.addFlashAttribute("success", ok); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:" + redirect;
    }
    private String delete(Runnable action, String ok, String redirect, RedirectAttributes ra) {
        try { action.run(); ra.addFlashAttribute("success", ok); }
        catch (Exception e) { ra.addFlashAttribute("error", "Cannot delete: record is in use. " + e.getMessage()); }
        return "redirect:" + redirect;
    }
    // Departments
    @GetMapping("/departments") public String departments(Model m) { m.addAttribute("departments", academic.departments()); return "admin/departments/list"; }
    @GetMapping("/departments/new") public String departmentNew(Model m) { m.addAttribute("department", new Department()); return "admin/departments/form"; }
    @GetMapping("/departments/{id}/edit") public String departmentEdit(@PathVariable Long id, Model m) { m.addAttribute("department", academic.department(id)); return "admin/departments/form"; }
    @PostMapping("/departments/save") public String departmentSave(@Valid @ModelAttribute Department d, BindingResult br, RedirectAttributes ra) {
        if (br.hasErrors()) return "admin/departments/form";
        return save(() -> academic.saveDepartment(d), "Department saved.", "/admin/departments", ra);
    }
    @PostMapping("/departments/{id}/delete") public String departmentDelete(@PathVariable Long id, RedirectAttributes ra) {
        return delete(() -> academic.deleteDepartment(id), "Department deleted.", "/admin/departments", ra);
    }
    // Courses
    @GetMapping("/courses") public String courses(Model m) { m.addAttribute("courses", academic.courses()); return "admin/courses/list"; }
    private Course blankCourse() { Course c=new Course(); c.setDepartment(new Department()); return c; }
    @GetMapping("/courses/new") public String courseNew(Model m) { m.addAttribute("course", blankCourse()); m.addAttribute("departments", academic.departments()); return "admin/courses/form"; }
    @GetMapping("/courses/{id}/edit") public String courseEdit(@PathVariable Long id, Model m) { m.addAttribute("course", academic.course(id)); m.addAttribute("departments", academic.departments()); return "admin/courses/form"; }
    @PostMapping("/courses/save") public String courseSave(@Valid @ModelAttribute Course c, BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) { m.addAttribute("departments", academic.departments()); return "admin/courses/form"; }
        return save(() -> academic.saveCourse(c), "Course saved.", "/admin/courses", ra);
    }
    @PostMapping("/courses/{id}/delete") public String courseDelete(@PathVariable Long id, RedirectAttributes ra) {
        return delete(() -> academic.deleteCourse(id), "Course deleted.", "/admin/courses", ra);
    }
    // Subjects (incl. faculty assignment)
    @GetMapping("/subjects") public String subjects(Model m) { m.addAttribute("subjects", academic.subjects()); return "admin/subjects/list"; }
    private Subject blankSubject() { Subject s=new Subject(); s.setCourse(new Course()); s.setDepartment(new Department()); s.setFaculty(new Faculty()); return s; }
    private void subjectData(Model m) { m.addAttribute("courses", academic.courses()); m.addAttribute("departments", academic.departments()); m.addAttribute("facultyList", faculty.findAll()); }
    @GetMapping("/subjects/new") public String subjectNew(Model m) { m.addAttribute("subject", blankSubject()); subjectData(m); return "admin/subjects/form"; }
    @GetMapping("/subjects/{id}/edit") public String subjectEdit(@PathVariable Long id, Model m) {
        Subject s = academic.subject(id); if (s.getFaculty()==null) s.setFaculty(new Faculty());
        m.addAttribute("subject", s); subjectData(m); return "admin/subjects/form";
    }
    @PostMapping("/subjects/save") public String subjectSave(@Valid @ModelAttribute Subject s, BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) { subjectData(m); return "admin/subjects/form"; }
        return save(() -> academic.saveSubject(s), "Subject saved (faculty assignment updated).", "/admin/subjects", ra);
    }
    @PostMapping("/subjects/{id}/delete") public String subjectDelete(@PathVariable Long id, RedirectAttributes ra) {
        return delete(() -> academic.deleteSubject(id), "Subject deleted.", "/admin/subjects", ra);
    }
    // Examinations
    @GetMapping("/examinations") public String examinations(Model m) { m.addAttribute("examinations", academic.examinations()); return "admin/examinations/list"; }
    private Examination blankExam() { Examination e=new Examination(); e.setCourse(new Course()); return e; }
    @GetMapping("/examinations/new") public String examNew(Model m) { m.addAttribute("examination", blankExam()); m.addAttribute("courses", academic.courses()); return "admin/examinations/form"; }
    @GetMapping("/examinations/{id}/edit") public String examEdit(@PathVariable Long id, Model m) { m.addAttribute("examination", academic.examination(id)); m.addAttribute("courses", academic.courses()); return "admin/examinations/form"; }
    @PostMapping("/examinations/save") public String examSave(@Valid @ModelAttribute Examination e, BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) { m.addAttribute("courses", academic.courses()); return "admin/examinations/form"; }
        return save(() -> academic.saveExamination(e), "Examination saved.", "/admin/examinations", ra);
    }
    @PostMapping("/examinations/{id}/delete") public String examDelete(@PathVariable Long id, RedirectAttributes ra) {
        return delete(() -> academic.deleteExamination(id), "Examination deleted.", "/admin/examinations", ra);
    }
    // Fee structures
    @GetMapping("/fees") public String fees(Model m) { m.addAttribute("fees", academic.fees()); return "admin/fees/list"; }
    private Fee blankFee() { Fee f=new Fee(); f.setCourse(new Course()); return f; }
    @GetMapping("/fees/new") public String feeNew(Model m) { m.addAttribute("fee", blankFee()); m.addAttribute("courses", academic.courses()); return "admin/fees/form"; }
    @GetMapping("/fees/{id}/edit") public String feeEdit(@PathVariable Long id, Model m) { m.addAttribute("fee", academic.fee(id)); m.addAttribute("courses", academic.courses()); return "admin/fees/form"; }
    @PostMapping("/fees/save") public String feeSave(@Valid @ModelAttribute Fee f, BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) { m.addAttribute("courses", academic.courses()); return "admin/fees/form"; }
        return save(() -> academic.saveFee(f), "Fee structure saved.", "/admin/fees", ra);
    }
    @PostMapping("/fees/{id}/delete") public String feeDelete(@PathVariable Long id, RedirectAttributes ra) {
        return delete(() -> academic.deleteFee(id), "Fee structure deleted.", "/admin/fees", ra);
    }
    // Timetable
    @GetMapping("/timetable") public String timetable(Model m) { m.addAttribute("entries", academic.timetable()); return "admin/timetable/list"; }
    private TimetableEntry blankTimetable() { TimetableEntry t=new TimetableEntry(); t.setSubject(new Subject()); t.setFaculty(new Faculty()); t.setCourse(new Course()); return t; }
    private void timetableData(Model m) { m.addAttribute("subjects", academic.subjects()); m.addAttribute("facultyList", faculty.findAll()); m.addAttribute("courses", academic.courses()); }
    @GetMapping("/timetable/new") public String timetableNew(Model m) { m.addAttribute("entry", blankTimetable()); timetableData(m); return "admin/timetable/form"; }
    @GetMapping("/timetable/{id}/edit") public String timetableEdit(@PathVariable Long id, Model m) {
        TimetableEntry t = academic.timetableEntry(id); if (t.getFaculty()==null) t.setFaculty(new Faculty());
        m.addAttribute("entry", t); timetableData(m); return "admin/timetable/form";
    }
    @PostMapping("/timetable/save") public String timetableSave(@Valid @ModelAttribute("entry") TimetableEntry t, BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) { timetableData(m); return "admin/timetable/form"; }
        return save(() -> academic.saveTimetable(t), "Timetable entry saved.", "/admin/timetable", ra);
    }
    @PostMapping("/timetable/{id}/delete") public String timetableDelete(@PathVariable Long id, RedirectAttributes ra) {
        return delete(() -> academic.deleteTimetable(id), "Timetable entry deleted.", "/admin/timetable", ra);
    }
    // Announcements
    @GetMapping("/announcements") public String announcements(Model m) { m.addAttribute("announcements", academic.allAnnouncements()); return "admin/announcements/list"; }
    @GetMapping("/announcements/new") public String announcementNew(Model m) { Announcement a=new Announcement(); a.setActive(true); a.setTargetRole("ALL"); m.addAttribute("announcement", a); return "admin/announcements/form"; }
    @GetMapping("/announcements/{id}/edit") public String announcementEdit(@PathVariable Long id, Model m) { m.addAttribute("announcement", academic.announcement(id)); return "admin/announcements/form"; }
    @PostMapping("/announcements/save") public String announcementSave(@Valid @ModelAttribute Announcement a, BindingResult br, Authentication auth, RedirectAttributes ra) {
        if (br.hasErrors()) return "admin/announcements/form";
        return save(() -> academic.saveAnnouncement(a, auth.getName()), "Announcement saved.", "/admin/announcements", ra);
    }
    @PostMapping("/announcements/{id}/delete") public String announcementDelete(@PathVariable Long id, RedirectAttributes ra) {
        return delete(() -> academic.deleteAnnouncement(id), "Announcement deleted.", "/admin/announcements", ra);
    }
}
