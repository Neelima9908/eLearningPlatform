package com.elearning.student_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CertificateResponse {

    @Id
    private String certificateId;

    private String studentName;

    private String courseName;

    private LocalDateTime issuanceDate;

    private LocalDateTime completionDate;

    private Boolean isValid;
}
