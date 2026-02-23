package com.elearning.student_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CertificateRequest {
    private String studentName;
    private String courseName;
    private LocalDateTime completionDate;
}
