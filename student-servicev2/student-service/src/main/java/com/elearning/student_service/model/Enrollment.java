package com.elearning.student_service.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor                     // JPA needs this
@AllArgsConstructor                    // Full-args if you ever need it
//error will come if you use @Entity + @Document together, so we will use only @Document for MongoDB
@Document(collection = "enrollments")
public class Enrollment {
    @Id
    String enrollmentId;
    private String courseName;

    private double progress;           // percent 0-100
    private boolean completed;

    // ✅ Convenience constructor used by your service: new Enrollment(courseName)
    public Enrollment(String courseName) {
        this.courseName = courseName;
        this.progress = 0.0;
        this.completed = false;
    }

}
