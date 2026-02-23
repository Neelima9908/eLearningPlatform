package com.elearning.student_service.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "certificates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Certificate {

    @Id
    private String certificateId;

    private String studentName;

    private String courseName;

    private LocalDateTime issuanceDate;

    private LocalDateTime completionDate;

    private Boolean isValid;
}
