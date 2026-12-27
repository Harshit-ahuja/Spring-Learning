package com.springlearning.harshit.module3HospitalManagementSystem.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// @Data by default has @ToString built in
@Data
@AllArgsConstructor
public class CPatientInfo {

    private Long id;
    private String name;
}
