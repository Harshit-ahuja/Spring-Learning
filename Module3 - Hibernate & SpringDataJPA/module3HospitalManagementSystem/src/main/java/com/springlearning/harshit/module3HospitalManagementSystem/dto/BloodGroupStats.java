package com.springlearning.harshit.module3HospitalManagementSystem.dto;

import com.springlearning.harshit.module3HospitalManagementSystem.entity.type.BloodGroupType;
import lombok.Data;

// @Data also has @RequiredArgsConstructor built in.
@Data
public class BloodGroupStats {

    private final BloodGroupType bloodGroupType;
    private final Long count;
}
