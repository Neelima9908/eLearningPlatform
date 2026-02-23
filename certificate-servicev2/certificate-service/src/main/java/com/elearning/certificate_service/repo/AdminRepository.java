package com.elearning.certificate_service.repo;

import com.elearning.certificate_service.model.Admin;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends MongoRepository<Admin,String> {
    Optional<Admin> findByAdminName(String adminName);
    boolean existsByAdminName(String adminName);
}
