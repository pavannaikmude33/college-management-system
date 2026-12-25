package com.pavan.college;
import com.pavan.college.entity.Department;
import com.pavan.college.repository.DepartmentRepository;
import com.pavan.college.service.AttendanceService;
import com.pavan.college.service.ResultService;
import com.pavan.college.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@AutoConfigureMockMvc
class CollegeApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired DepartmentRepository departments;
    @Autowired AttendanceService attendance;
    @Autowired StudentService students;

    @Test void contextLoads() { assertTrue(departments.count() >= 2); }

    @Test void loginPageIsPublic() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
    }
    @Test void unauthenticatedAdminRedirectsToLogin() throws Exception {
        mvc.perform(get("/admin/dashboard")).andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrlPattern("**/login"));
    }
    @Test @WithMockUser(username="admin", roles="ADMIN")
    void adminCanOpenDashboard() throws Exception {
        mvc.perform(get("/admin/dashboard")).andExpect(status().isOk());
        mvc.perform(get("/admin/students")).andExpect(status().isOk());
        mvc.perform(get("/api/stats")).andExpect(status().isOk())
           .andExpect(jsonPath("$.students").isNumber());
    }
    @Test @WithMockUser(username="student1", roles="STUDENT")
    void studentCannotOpenAdminPages() throws Exception {
        mvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mvc.perform(get("/student/dashboard")).andExpect(status().isOk());
        mvc.perform(get("/student/attendance")).andExpect(status().isOk());
        mvc.perform(get("/student/fees")).andExpect(status().isOk());
    }
    @Test @WithMockUser(username="faculty1", roles="FACULTY")
    void facultyCanOpenOwnPagesButNotAdmin() throws Exception {
        mvc.perform(get("/faculty/dashboard")).andExpect(status().isOk());
        mvc.perform(get("/faculty/attendance/mark")).andExpect(status().isOk());
        mvc.perform(get("/admin/students")).andExpect(status().isForbidden());
    }
    @Test void departmentCrudWorks() {
        Department d = new Department();
        d.setName("Mechanical Engineering"); d.setCode("MECH-TEST"); d.setDescription("Test dept");
        d = departments.save(d);
        assertNotNull(d.getId());
        assertEquals("Mechanical Engineering", departments.findById(d.getId()).orElseThrow().getName());
        departments.delete(d);
        assertTrue(departments.findById(d.getId()).isEmpty());
    }
    @Test void attendancePercentageAndGradeCalculation() {
        var student = students.byUsername("student1");
        // Seeded: 3 PRESENT + 1 LATE + 1 ABSENT = 80%
        assertEquals(80.0, attendance.percentage(student.getId()), 0.01);
        assertEquals("A+", ResultService.gradeFor(95, 100));
        assertEquals("A", ResultService.gradeFor(86, 100));
        assertEquals("F", ResultService.gradeFor(30, 100));
    }
}
