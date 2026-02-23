package com.eLearning.student_service.controller;
import com.elearning.student_service.controller.ProgressController;
import com.elearning.student_service.service.ProgressService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProgressController.class)
class ProgressControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProgressService progressService;

    /* ---------------- RECORD CONSUMPTION ---------------- */

    @Test
    void recordConsumption_shouldReturnProgressMap() throws Exception {

        Mockito.when(progressService.recordConsumption(
                        "John", "Java", "VIDEO", "video1"))
                .thenReturn("50%");

        mockMvc.perform(patch("/api/students/progress/John/Java/consume")
                        .param("itemType", "VIDEO")
                        .param("itemKey", "video1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("John"))
                .andExpect(jsonPath("$.courseName").value("Java"))
                .andExpect(jsonPath("$.progressPercent").value("50%"));
    }

    /* ---------------- GET PROGRESS ---------------- */

    @Test
    void getProgress_shouldReturnProgressMap() throws Exception {

        Mockito.when(progressService.getProgressPercent("John", "Java"))
                .thenReturn("75%");

        mockMvc.perform(get("/api/students/progress/John/Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("John"))
                .andExpect(jsonPath("$.courseName").value("Java"))
                .andExpect(jsonPath("$.progressPercent").value("75%"));
    }
}
