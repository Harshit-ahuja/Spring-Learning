package com.springlearning.harshit.module3HospitalManagementSystem;

import com.springlearning.harshit.module3HospitalManagementSystem.dto.BloodGroupStats;
import com.springlearning.harshit.module3HospitalManagementSystem.dto.CPatientInfo;
import com.springlearning.harshit.module3HospitalManagementSystem.dto.IPatientInfo;
import com.springlearning.harshit.module3HospitalManagementSystem.dto.RPatientInfo;
import com.springlearning.harshit.module3HospitalManagementSystem.entity.Patient;
import com.springlearning.harshit.module3HospitalManagementSystem.entity.type.BloodGroupType;
import com.springlearning.harshit.module3HospitalManagementSystem.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class PatientTest {

    @Autowired
    private PatientRepository patientRepository;

    @Test
    public void testPatient() {
        List<Patient> patientList = patientRepository.findAll();

        // We have @ToString annotation added on 'Patient' entity so can straight away print it
        for(Patient p : patientList) {
            System.out.println(p);
        }
    }

    @Test
    public void testPatientProjectionWithObjectArray() {
        List<Object[]> dataRows = patientRepository.getAllPatientsInfoAsAnObjectArray();

        for(Object[] dataRow : dataRows) {
            Long id = (Long) dataRow[0];  // 1st column of query
            String name = (String) dataRow[1]; // 2nd column of query
            String email = (String) dataRow[2]; // 3rd column of query

            System.out.println("id = " + id + " | " + "name = " + name + " | " + "email = " + email);
        }

    }

    @Test
    public void testPatientProjectionWithInterface() {
        List<IPatientInfo> patientInfoList = patientRepository.getAllPatientsInfo();

        for(IPatientInfo pi : patientInfoList) {
            System.out.println("id = " + pi.getId() + " | " + "name = " + pi.getName() + " | " + "email = " + pi.getEmail());
        }
    }

    @Test
    public void testPatientProjectionWithConcreteDTOClass() {
        List<CPatientInfo> patientInfoList = patientRepository.getAllPatientsInfoInAConcreteClass();

        for(CPatientInfo pi : patientInfoList) {
            System.out.println(pi);
        }
    }

    @Test
    public void testPatientProjectionWithRecord() {
        List<RPatientInfo> patientInfoList = patientRepository.getAllPatientsInfoInARecord();

        for(RPatientInfo pi : patientInfoList) {
            // A record already has toString(), so we can straight away print it
            System.out.println(pi);
        }
    }

    @Test
    public void testPatientProjectionWhileUsingAggregateFunction() {
        List<BloodGroupStats> patientsBloodGroupStats = patientRepository.getBloodGroupStats();

        for(BloodGroupStats bloodGroupStat : patientsBloodGroupStats) {
            System.out.println(bloodGroupStat);
        }
    }


    @Test
    public void testModifyingQuery() {
        int rowsAffected = patientRepository.updatePatientNameWithID("Harshit", 1L);

        System.out.println("Total Rows Affected : " + rowsAffected);
    }

}
