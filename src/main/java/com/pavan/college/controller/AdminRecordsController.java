package com.pavan.college.controller;
import com.pavan.college.entity.*;
import com.pavan.college.service.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller @RequestMapping("/admin")
public class AdminRecordsController {
    private final AttendanceService attendance; private final ResultService results;
    private final FeeService fees; private final StudentService students; private final AcademicService academic;
    public AdminRecordsController(AttendanceService a, ResultService r, FeeService f, StudentService s, AcademicService ac) {
        attendance=a; results=r; fees=f; students=s; academic=ac;
    }
    // Attendance records
    @GetMapping("/attendance") public String attendanceList(Model m) {
        m.addAttribute("records", attendance.findAll()); m.addAttribute("statuses", AttendanceStatus.values());
        return "admin/attendance/list";
    }
    @GetMapping("/attendance/new") public String attendanceNew(Model m) {
        Attendance a=new Attendance(); a.setStudent(new Student()); a.setSubject(new Subject()); a.setStatus(AttendanceStatus.PRESENT);
        m.addAttribute("attendance", a); m.addAttribute("students", students.findAll());
        m.addAttribute("subjects", academic.subjects()); m.addAttribute("statuses", AttendanceStatus.values());
        return "admin/attendance/form";
    }
    @GetMapping("/attendance/{id}/edit") public String attendanceEdit(@PathVariable Long id, Model m) {
        m.addAttribute("attendance", attendance.get(id)); m.addAttribute("students", students.findAll());
        m.addAttribute("subjects", academic.subjects()); m.addAttribute("statuses", AttendanceStatus.values());
        return "admin/attendance/form";
    }
    @PostMapping("/attendance/save") public String attendanceSave(@Valid @ModelAttribute Attendance a, BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) { m.addAttribute("students", students.findAll()); m.addAttribute("subjects", academic.subjects()); m.addAttribute("statuses", AttendanceStatus.values()); return "admin/attendance/form"; }
        try { attendance.save(a); ra.addFlashAttribute("success", "Attendance record saved."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/attendance";
    }
    @PostMapping("/attendance/{id}/delete") public String attendanceDelete(@PathVariable Long id, RedirectAttributes ra) {
        attendance.delete(id); ra.addFlashAttribute("success", "Attendance record deleted.");
        return "redirect:/admin/attendance";
    }
    // Results
    @GetMapping("/results") public String resultList(Model m) { m.addAttribute("results", results.findAll()); return "admin/results/list"; }
    private void resultData(Model m) { m.addAttribute("students", students.findAll()); m.addAttribute("examinations", academic.examinations()); m.addAttribute("subjects", academic.subjects()); }
    @GetMapping("/results/new") public String resultNew(Model m) {
        Result r=new Result(); r.setStudent(new Student()); r.setExamination(new Examination()); r.setSubject(new Subject());
        m.addAttribute("result", r); resultData(m); return "admin/results/form";
    }
    @GetMapping("/results/{id}/edit") public String resultEdit(@PathVariable Long id, Model m) {
        m.addAttribute("result", results.get(id)); resultData(m); return "admin/results/form";
    }
    @PostMapping("/results/save") public String resultSave(@Valid @ModelAttribute Result r, BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) { resultData(m); return "admin/results/form"; }
        try { results.save(r); ra.addFlashAttribute("success", "Result saved (grade calculated automatically)."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/results";
    }
    @PostMapping("/results/{id}/delete") public String resultDelete(@PathVariable Long id, RedirectAttributes ra) {
        results.delete(id); ra.addFlashAttribute("success", "Result deleted."); return "redirect:/admin/results";
    }
    // Fee payments
    @GetMapping("/fee-payments") public String paymentList(Model m) {
        m.addAttribute("payments", fees.payments()); m.addAttribute("feesCollected", fees.totalCollected());
        m.addAttribute("feesPending", fees.totalPendingAll()); return "admin/payments/list";
    }
    private void paymentData(Model m) { m.addAttribute("students", students.findAll()); m.addAttribute("fees", academic.fees()); }
    @GetMapping("/fee-payments/new") public String paymentNew(Model m) {
        FeePayment p=new FeePayment(); p.setStudent(new Student()); p.setFee(new Fee()); p.setStatus("PAID");
        m.addAttribute("payment", p); paymentData(m); return "admin/payments/form";
    }
    @GetMapping("/fee-payments/{id}/edit") public String paymentEdit(@PathVariable Long id, Model m) {
        m.addAttribute("payment", fees.getPayment(id)); paymentData(m); return "admin/payments/form";
    }
    @PostMapping("/fee-payments/save") public String paymentSave(@Valid @ModelAttribute("payment") FeePayment p, BindingResult br, Model m, RedirectAttributes ra) {
        if (br.hasErrors()) { paymentData(m); return "admin/payments/form"; }
        try { fees.recordPayment(p); ra.addFlashAttribute("success", "Fee payment recorded."); }
        catch (Exception e) { ra.addFlashAttribute("error", e.getMessage()); }
        return "redirect:/admin/fee-payments";
    }
    @PostMapping("/fee-payments/{id}/delete") public String paymentDelete(@PathVariable Long id, RedirectAttributes ra) {
        fees.deletePayment(id); ra.addFlashAttribute("success", "Fee payment deleted."); return "redirect:/admin/fee-payments";
    }
}
