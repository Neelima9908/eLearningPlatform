package com.elearning.certificate_service.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection="admins")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Admin {

    @Id
    String adminId;

    public Admin(String adminName, String email, String password) {
        this.adminName = adminName;
        this.email = email;
        this.password = password;
    }

    private String adminName;
    private String email;
    private String password;
}
