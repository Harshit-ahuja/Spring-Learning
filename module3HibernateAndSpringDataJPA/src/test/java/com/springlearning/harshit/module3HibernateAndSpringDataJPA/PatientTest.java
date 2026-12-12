package com.springlearning.harshit.module3HibernateAndSpringDataJPA;

import com.springlearning.harshit.module3HibernateAndSpringDataJPA.entities.Patient;
import com.springlearning.harshit.module3HibernateAndSpringDataJPA.repositories.PatientRepository;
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

        for(Patient p : patientList) {
            System.out.println(p);
        }
    }
}
