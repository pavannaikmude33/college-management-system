package com.pavan.college.dto;
import java.math.BigDecimal;
public final class ApiDtos {
    private ApiDtos() {}
    public record Stats(long students, long faculty, long departments, long courses, long subjects,
                        BigDecimal feesCollected, long announcements) {}
    public record StudentDto(Long id, String rollNumber, String fullName, String email,
                             String department, String course, Integer semester) {}
    public record AnnouncementDto(Long id, String title, String content, String targetRole, String createdDate) {}
    public record ErrorDto(int status, String error, String message) {}
}
