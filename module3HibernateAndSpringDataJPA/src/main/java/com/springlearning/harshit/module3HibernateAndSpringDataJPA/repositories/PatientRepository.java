package com.springlearning.harshit.module3HibernateAndSpringDataJPA.repositories;

import com.springlearning.harshit.module3HibernateAndSpringDataJPA.entities.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    List<Patient> findByEmailContaining(String d);
}
