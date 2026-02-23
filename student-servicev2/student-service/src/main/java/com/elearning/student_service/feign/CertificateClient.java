package com.elearning.student_service.feign;

import com.elearning.student_service.dto.CertificateResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "certificate-service", url = "${certificate.service.url:http://localhost:8097}", path = "/api/certificates")
public interface CertificateClient {

    @GetMapping("/student")
    List<CertificateResponse> getCertificatesByStudent(@RequestParam("studentName") String studentName);

}
