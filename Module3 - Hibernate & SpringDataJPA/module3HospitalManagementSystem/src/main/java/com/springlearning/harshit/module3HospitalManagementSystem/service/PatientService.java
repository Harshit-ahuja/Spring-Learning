package com.springlearning.harshit.module3HospitalManagementSystem.service;

import com.springlearning.harshit.module3HospitalManagementSystem.entity.Patient;
import com.springlearning.harshit.module3HospitalManagementSystem.repository.PatientRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;

    public void understandingHibernateEntityLifecycle() {
        Patient p1 = patientRepository.findById(2L).orElseThrow();
        Patient p2 = patientRepository.findById(2L).orElseThrow();

        System.out.println(p1 + "  " + p2);
        System.out.println(p1 == p2);
    }

    @Transactional
    public void understandingHibernateEntityLifecycle_transactional() {
        Patient p1 = patientRepository.findById(2L).orElseThrow();
        Patient p2 = patientRepository.findById(2L).orElseThrow();

        System.out.println(p1 + "  " + p2);
        System.out.println(p1 == p2);
    }

    @Transactional
    public void understandingHibernateEntityLifecycle_transactional_fieldOtherThanID() {
        Patient p1 = patientRepository.findPatientByName("Aarav Sharma");
        Patient p2 = patientRepository.findPatientByName("Aarav Sharma");

        System.out.println(p1 + "  " + p2);
        System.out.println(p1 == p2);
    }



    @Transactional
    public void understandingHibernateEntityLifecycle_transactional_makingEntityDirty() {
        Patient p1 = patientRepository.findById(2L).orElseThrow();
        Patient p2 = patientRepository.findById(2L).orElseThrow();

        System.out.println(p1 + "  " + p2);
        System.out.println(p1 == p2);

        p1.setName("Random Dirty Name");
    }

}
