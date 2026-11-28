package com.financetracker.error;

import com.financetracker.util.WebResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CustomErrorRouteController implements ErrorController {

    @RequestMapping("/error")
    public ResponseEntity<WebResponse<String>> handleError(HttpServletRequest request, HttpServletResponse response) {
        HttpStatus status = HttpStatus.valueOf(response.getStatus());
        String message = status.getReasonPhrase();
        
        // You can read javax.servlet.error.message or similar if needed
        Object exceptionMessage = request.getAttribute("jakarta.servlet.error.message");
        if (exceptionMessage != null && !exceptionMessage.toString().isEmpty()) {
            message = exceptionMessage.toString();
        } else {
            if (status == HttpStatus.NOT_FOUND) {
                message = "The requested endpoint was not found.";
            } else if (status == HttpStatus.UNAUTHORIZED) {
                message = "You are not authorized to access this resource.";
            } else if (status == HttpStatus.FORBIDDEN) {
                message = "Access to this resource is forbidden.";
            }
        }

        return ResponseEntity.status(status)
                .body(WebResponse.<String>builder()
                        .errors(status.value() + " " + status.name() + ": " + message)
                        .build());
    }
}
