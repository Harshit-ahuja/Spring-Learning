package com.springlearning.harshit.module3DemoPatientProject.dto;

import com.springlearning.harshit.module3DemoPatientProject.entity.type.BloodGroupType;
import lombok.Data;

// @Data also has @RequiredArgsConstructor built in.
@Data
public class BloodGroupStats {

    private final BloodGroupType bloodGroupType;
    private final Long count;
}
