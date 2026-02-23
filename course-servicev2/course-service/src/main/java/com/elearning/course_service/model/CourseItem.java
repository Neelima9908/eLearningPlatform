package com.elearning.course_service.model;

//import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseItem {
    private String url;
    private Integer orderNumber;
}