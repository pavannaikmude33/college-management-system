package com.pavan.college.service;
import com.pavan.college.dto.FacultyForm;
import com.pavan.college.entity.*;
import com.pavan.college.exception.ResourceNotFoundException;
import com.pavan.college.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
@Service @Transactional
public class FacultyService {
    private final FacultyRepository faculty; private final UserRepository users;
    private final DepartmentRepository departments; private final PasswordEncoder encoder;
    public FacultyService(FacultyRepository f, UserRepository u, DepartmentRepository d, PasswordEncoder e) {
        faculty=f; users=u; departments=d; encoder=e;
    }
    public List<Faculty> findAll() { return faculty.findAll(); }
    public Faculty get(Long id) { return faculty.findById(id).orElseThrow(() -> new ResourceNotFoundException("Faculty not found: "+id)); }
    public Faculty byUsername(String username) { return faculty.findByUserUsername(username)
        .orElseThrow(() -> new ResourceNotFoundException("Faculty profile not found for "+username)); }
    public long count() { return faculty.count(); }
    public Faculty save(FacultyForm f) {
        Faculty fac = f.getId()!=null ? get(f.getId()) : new Faculty();
        User user = fac.getUser();
        if (user == null) {
            if (users.existsByUsername(f.getUsername())) throw new IllegalArgumentException("Username already exists: "+f.getUsername());
            if (f.getPassword()==null || f.getPassword().length()<6) throw new IllegalArgumentException("Password must be at least 6 characters for new faculty");
            user=new User(); user.setUsername(f.getUsername()); user.setPassword(encoder.encode(f.getPassword()));
            user.setRole(Role.FACULTY); user.setEnabled(true);
        } else {
            user.setUsername(f.getUsername());
            if (f.getPassword()!=null && !f.getPassword().isBlank()) {
                if (f.getPassword().length()<6) throw new IllegalArgumentException("Password must be at least 6 characters");
                user.setPassword(encoder.encode(f.getPassword()));
            }
        }
        user.setFullName(f.getFirstName()+" "+f.getLastName()); user.setEmail(f.getEmail());
        fac.setUser(users.save(user));
        fac.setEmployeeId(f.getEmployeeId()); fac.setFirstName(f.getFirstName()); fac.setLastName(f.getLastName());
        fac.setEmail(f.getEmail()); fac.setPhone(f.getPhone()); fac.setDesignation(f.getDesignation());
        fac.setQualification(f.getQualification());
        fac.setJoiningDate(f.getJoiningDate()!=null ? f.getJoiningDate() : LocalDate.now());
        fac.setDepartment(departments.findById(f.getDepartmentId()).orElseThrow(() -> new ResourceNotFoundException("Department not found")));
        return faculty.save(fac);
    }
    public void delete(Long id) { Faculty f=get(id); User u=f.getUser(); faculty.delete(f); if(u!=null) users.delete(u); }
    public FacultyForm toForm(Faculty fac) {
        FacultyForm f=new FacultyForm(); f.setId(fac.getId());
        if (fac.getUser()!=null) f.setUsername(fac.getUser().getUsername());
        f.setEmployeeId(fac.getEmployeeId()); f.setFirstName(fac.getFirstName()); f.setLastName(fac.getLastName());
        f.setEmail(fac.getEmail()); f.setPhone(fac.getPhone()); f.setDesignation(fac.getDesignation());
        f.setQualification(fac.getQualification()); f.setJoiningDate(fac.getJoiningDate());
        f.setDepartmentId(fac.getDepartment().getId());
        return f;
    }
}
