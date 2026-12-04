package com.careertrack.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Global exception handler translating domain and infrastructure exceptions
 * into user-friendly responses without leaking internal stack traces.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(CareerTrackException.class)
    public String handleCareerTrackException(CareerTrackException ex,
                                             HttpServletRequest request,
                                             HttpServletResponse response,
                                             Model model) {
        HttpStatus status = ex.getStatus();
        response.setStatus(status.value());
        log.warn("Domain exception at {}: {} ({})", request.getRequestURI(), ex.getMessage(), status);
        model.addAttribute("statusCode", status.value());
        model.addAttribute("errorTitle", status.getReasonPhrase());
        model.addAttribute("errorMessage", ex.getMessage());
        return "error/error";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxUploadSize(MaxUploadSizeExceededException ex,
                                      RedirectAttributes redirectAttributes) {
        log.warn("File upload rejected: maximum size exceeded");
        redirectAttributes.addFlashAttribute("errorMessage",
                "The uploaded file exceeds the maximum allowed size of 5 MB.");
        return "redirect:/resumes";
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(AccessDeniedException ex,
                                     HttpServletResponse response,
                                     Model model) {
        response.setStatus(HttpStatus.FORBIDDEN.value());
        model.addAttribute("statusCode", HttpStatus.FORBIDDEN.value());
        model.addAttribute("errorTitle", "Access Denied");
        model.addAttribute("errorMessage", "You do not have permission to access this resource.");
        return "error/error";
    }

    @ExceptionHandler(Exception.class)
    public String handleUnexpectedException(Exception ex,
                                            HttpServletRequest request,
                                            HttpServletResponse response,
                                            Model model) {
        log.error("Unhandled error at {}", request.getRequestURI(), ex);
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("statusCode", HttpStatus.INTERNAL_SERVER_ERROR.value());
        model.addAttribute("errorTitle", "Something Went Wrong");
        model.addAttribute("errorMessage",
                "An unexpected error occurred while processing your request. Please try again.");
        return "error/error";
    }
}
