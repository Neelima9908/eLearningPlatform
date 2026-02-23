package com.elearning.course_service.model;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

//@Entity
@Document(collection = "instructors")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Instructor {
    @Id
    String id;

    public Instructor(String instructorName, String email, String password) {
        this.instructorName = instructorName;
        this.email = email;
        this.password = password;
    }

    private String instructorName;
    private String email;
    private String password;
}
