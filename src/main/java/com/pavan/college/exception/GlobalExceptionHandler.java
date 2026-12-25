package com.pavan.college.exception;
import com.pavan.college.dto.ApiDtos;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public Object handleNotFound(ResourceNotFoundException ex, jakarta.servlet.http.HttpServletRequest req) {
        if (req.getRequestURI().startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiDtos.ErrorDto(404, "Not Found", ex.getMessage()));
        }
        ModelAndView mv = new ModelAndView("error");
        mv.setStatus(HttpStatus.NOT_FOUND);
        mv.addObject("message", ex.getMessage());
        return mv;
    }
    @ExceptionHandler(Exception.class)
    public Object handleGeneric(Exception ex, jakarta.servlet.http.HttpServletRequest req) {
        if (req.getRequestURI().startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiDtos.ErrorDto(500, "Internal Server Error", ex.getMessage()));
        }
        ModelAndView mv = new ModelAndView("error");
        mv.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        mv.addObject("message", "Something went wrong. Please try again.");
        return mv;
    }
}
