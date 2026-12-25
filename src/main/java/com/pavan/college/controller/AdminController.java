package com.pavan.college.controller;
import com.pavan.college.dto.*;
import com.pavan.college.entity.Student;
import com.pavan.college.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/admin")
public class AdminController {
    private final StudentService students; private final FacultyService faculty;
    private final AcademicService academic; private final FeeService fees;
    private final AttendanceService attendance; private final ResultService results;
    public AdminController(StudentService s, FacultyService f, AcademicService a, FeeService fe,
                           AttendanceService at, ResultService r) {
        students=s; faculty=f; academic=a; fees=fe; attendance=at; results=r;
    }
    @GetMapping("/dashboard") public String dashboard(Model m) {
        m.addAttribute("studentCount", students.count());
        m.addAttribute("facultyCount", faculty.count());
        m.addAttribute("departmentCount", academic.departmentCount());
        m.addAttribute("courseCount", academic.courseCount());
        m.addAttribute("subjectCount", academic.subjectCount());
        m.addAttribute("feesCollected", fees.totalCollected());
        m.addAttribute("feesPending", fees.totalPendingAll());
        m.addAttribute("announcements", academic.announcements());
        return "admin/dashboard";
    }
    @GetMapping("/reports") public String reports(Model m) {
        m.addAttribute("studentCount", students.count());
        m.addAttribute("facultyCount", faculty.count());
        m.addAttribute("departmentCount", academic.departmentCount());
        m.addAttribute("courseCount", academic.courseCount());
        m.addAttribute("feesCollected", fees.totalCollected());
        m.addAttribute("feesPending", fees.totalPendingAll());
        m.addAttribute("students", students.findAll());
        m.addAttribute("attendanceService", attendance);
        m.addAttribute("feeService", fees);
        return "admin/reports";
    }
    // ---- Students ----
    @GetMapping("/students") public String studentList(@RequestParam(required=false) String q,
            @RequestParam(required=false) Long departmentId, Model m) {
        var list = students.search(q);
        if (departmentId != null) list = list.stream().filter(s -> s.getDepartment().getId().equals(departmentId)).toList();
        m.addAttribute("students", list); m.addAttribute("q", q);
        m.addAttribute("departments", academic.departments()); m.addAttribute("departmentId", departmentId);
        return "admin/students/list";
    }
    private void studentFormData(Model m) {
        m.addAttribute("departments", academic.departments()); m.addAttribute("courses", academic.courses());
    }
    @GetMapping("/students/new") public String studentNew(Model m) {
        m.addAttribute("studentForm", new StudentForm()); studentFormData(m); return "admin/students/form";
    }
    @GetMapping("/students/{id}/edit") public String studentEdit(@PathVariable Long id, Model m) {
        m.addAttribute("studentForm", students.toForm(students.get(id))); studentFormData(m); return "admin/students/form";
    }
    @PostMapping("/students/save") public String studentSave(@Valid @ModelAttribute StudentForm form,
            BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) { studentFormData(m); return "admin/students/form"; }
        try { students.save(form); ra.addFlashAttribute("success", "Student saved successfully (admission + subject enrollment done for new students)."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); return "redirect:/admin/students"; }
        return "redirect:/admin/students";
    }
    @PostMapping("/students/{id}/delete") public String studentDelete(@PathVariable Long id, RedirectAttributes ra) {
        try { students.delete(id); ra.addFlashAttribute("success", "Student deleted."); }
        catch (Exception e) { ra.addFlashAttribute("error", "Cannot delete student with existing records: " + e.getMessage()); }
        return "redirect:/admin/students";
    }
    @GetMapping("/students/{id}/report") public String studentReport(@PathVariable Long id, Model m) {
        Student s = students.get(id);
        m.addAttribute("student", s);
        m.addAttribute("attendancePercent", attendance.percentage(id));
        m.addAttribute("subjectWise", attendance.subjectWisePercentage(id));
        m.addAttribute("results", results.forStudent(id));
        m.addAttribute("totalFee", fees.totalFee(s)); m.addAttribute("totalPaid", fees.totalPaid(id));
        m.addAttribute("pendingFee", fees.pending(s)); m.addAttribute("payments", fees.paymentsForStudent(id));
        return "admin/students/report";
    }
    // ---- Faculty ----
    @GetMapping("/faculty") public String facultyList(Model m) {
        m.addAttribute("facultyList", faculty.findAll()); return "admin/faculty/list";
    }
    @GetMapping("/faculty/new") public String facultyNew(Model m) {
        m.addAttribute("facultyForm", new FacultyForm()); m.addAttribute("departments", academic.departments());
        return "admin/faculty/form";
    }
    @GetMapping("/faculty/{id}/edit") public String facultyEdit(@PathVariable Long id, Model m) {
        m.addAttribute("facultyForm", faculty.toForm(faculty.get(id)));
        m.addAttribute("departments", academic.departments()); return "admin/faculty/form";
    }
    @PostMapping("/faculty/save") public String facultySave(@Valid @ModelAttribute FacultyForm form,
            BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) { m.addAttribute("departments", academic.departments()); return "admin/faculty/form"; }
        try { faculty.save(form); ra.addFlashAttribute("success", "Faculty saved successfully."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/faculty";
    }
    @PostMapping("/faculty/{id}/delete") public String facultyDelete(@PathVariable Long id, RedirectAttributes ra) {
        try { faculty.delete(id); ra.addFlashAttribute("success", "Faculty deleted."); }
        catch (Exception e) { ra.addFlashAttribute("error", "Cannot delete faculty with existing records: " + e.getMessage()); }
        return "redirect:/admin/faculty";
    }
}
