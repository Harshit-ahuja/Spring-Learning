package com.springlearning.harshit.module3HospitalManagementSystem.dto;

/*
  Record: A short way to write a class that only holds data.
          Values can't be changed after the object is made.
  From this one line, Java itself makes private final fields, a constructor with all the fields,
  getters (named id(), name(), email() - without "get"), toString(), equals() & hashCode().
  So it does the same job as CPatientInfo, but without Lombok's @Data.
*/
public record RPatientInfo(Long id, String name, String email) {

}
