package com.pavan.college.controller;
import com.pavan.college.dto.ProfileForm;
import com.pavan.college.entity.Student;
import com.pavan.college.service.*;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/student")
public class StudentController {
    private final StudentService studentService; private final AcademicService academic;
    private final AttendanceService attendance; private final ResultService results; private final FeeService fees;
    public StudentController(StudentService s, AcademicService a, AttendanceService at, ResultService r, FeeService f) {
        studentService=s; academic=a; attendance=at; results=r; fees=f;
    }
    private Student me(Authentication auth) { return studentService.byUsername(auth.getName()); }
    @GetMapping("/dashboard") public String dashboard(Authentication auth, Model m) {
        Student s = me(auth);
        m.addAttribute("student", s);
        m.addAttribute("attendancePercent", attendance.percentage(s.getId()));
        m.addAttribute("pendingFee", fees.pending(s));
        m.addAttribute("results", results.forStudent(s.getId()));
        m.addAttribute("announcements", academic.announcements());
        return "student/dashboard";
    }
    @GetMapping("/profile") public String profile(Authentication auth, Model m) {
        Student s = me(auth);
        ProfileForm form = new ProfileForm(); form.setPhone(s.getPhone()); form.setAddress(s.getAddress()); form.setEmail(s.getEmail());
        m.addAttribute("student", s); m.addAttribute("profileForm", form);
        return "student/profile";
    }
    @PostMapping("/profile") public String profileUpdate(Authentication auth, @Valid @ModelAttribute ProfileForm form,
            BindingResult br, Model m, RedirectAttributes ra) {
        Student s = me(auth);
        if (br.hasErrors()) { m.addAttribute("student", s); return "student/profile"; }
        // Only permitted fields are updated here.
        s.setPhone(form.getPhone()); s.setAddress(form.getAddress()); s.setEmail(form.getEmail());
        var dto = studentService.toForm(s); dto.setPhone(form.getPhone()); dto.setAddress(form.getAddress()); dto.setEmail(form.getEmail());
        studentService.save(dto);
        ra.addFlashAttribute("success", "Profile updated successfully.");
        return "redirect:/student/profile";
    }
    @GetMapping("/attendance") public String attendance(Authentication auth, Model m) {
        Student s = me(auth);
        m.addAttribute("student", s);
        m.addAttribute("attendancePercent", attendance.percentage(s.getId()));
        m.addAttribute("subjectWise", attendance.subjectWisePercentage(s.getId()));
        m.addAttribute("records", attendance.forStudent(s.getId()));
        return "student/attendance";
    }
    @GetMapping("/results") public String results(Authentication auth, Model m) {
        Student s = me(auth);
        m.addAttribute("student", s); m.addAttribute("results", results.forStudent(s.getId()));
        return "student/results";
    }
    @GetMapping("/timetable") public String timetable(Authentication auth, Model m) {
        Student s = me(auth);
        m.addAttribute("student", s);
        m.addAttribute("entries", academic.timetableForCourse(s.getCourse().getId()));
        return "student/timetable";
    }
    @GetMapping("/fees") public String fees(Authentication auth, Model m) {
        Student s = me(auth);
        m.addAttribute("student", s);
        m.addAttribute("feeStructures", fees.applicableFees(s));
        m.addAttribute("payments", fees.paymentsForStudent(s.getId()));
        m.addAttribute("totalFee", fees.totalFee(s)); m.addAttribute("totalPaid", fees.totalPaid(s.getId()));
        m.addAttribute("pendingFee", fees.pending(s));
        return "student/fees";
    }
    @GetMapping("/announcements") public String announcements(Model m) {
        m.addAttribute("announcements", academic.announcements()); return "student/announcements";
    }
}
