package com.springlearning.harshit.module3HospitalManagementSystem.repository;

import com.springlearning.harshit.module3HospitalManagementSystem.dto.BloodGroupStats;
import com.springlearning.harshit.module3HospitalManagementSystem.dto.CPatientInfo;
import com.springlearning.harshit.module3HospitalManagementSystem.dto.IPatientInfo;
import com.springlearning.harshit.module3HospitalManagementSystem.dto.RPatientInfo;
import com.springlearning.harshit.module3HospitalManagementSystem.entity.Patient;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    // ----- Learning Spring Data JPA Projections -----

    /*
      PROJECTION :
             Used when we only want to fetch only some specific data instead of the entire entity.
             Example -  fetching only the required columns (e.g. id, name, email) instead of
                        all the columns of the entity.

      HOW TO IMPLEMENT :
            1. Custom SpringDataJPA method names (like 'findNameById(2)' won't work because
               spring ignores stuff written between 'find' & 'By' inside the method name.
               So, even 'findNameById(2)' will bring complete entity having the id '2'.
            2. We can control what all columns we desire by writing custom JPQL using '@Query'.
            3. But the custom JPQL can only control what data we'll be bringing from the DB.
               It doesn't control how we receive that data in Java.
            4. We can receive it inside List<Object[]>.
               But then we have to take care of all positions and would also need to
               take care of casting the data into relevant data types.
            5. The better way is to receive it in an interface (IPatientInfo) that has one getter for
               each column we select : getId(), getName(), getEmail().
               The query decides what data comes from the DB; the interface decides the type in which
               we receive it in Java.
               In this way, we just consume the data by reading values from those getters (Example - 'pi.getName()')
               & we don't have the overhead of remembering positions & type casting.
               It only has getters because a projection is meant for reading data, not changing it.

               HOW THE INTERFACE WAY WORKS :
                   (i)   The query runs and we get rows from the DB.
                   (ii)  Spring keeps each row as name-value pairs, like a Map.
                         The names come from the aliases in the query.
                         Example - { "id" -> 1, "name" -> "Aarav Sharma", "email" -> "aarav.sharma@example.com" }
                   (iii) Spring puts each Map inside an IPatientInfo object. Spring makes this object
                         by itself, so we don't write any class for it. This object is called a proxy.
                   (iv)  When we call pi.getEmail(), the proxy finds "email" in the Map and gives us its value.
                         The values are already in the Map, so we don't need setters.

                   ┌─────────────────────────────────────────────────────────────────────────────────────┐
                   │ DUMMY IMPLEMENTATION (only to understand the idea, Spring's real code is different) │
                   ├─────────────────────────────────────────────────────────────────────────────────────┤
                   │ class PatientInfoProxy implements IPatientInfo {                                    │
                   │                                                                                     │
                   │     // One row from the DB. There are no separate id, name, email fields.           │
                   │     private final Map<String, Object> row;                                          │
                   │                                                                                     │
                   │     // Spring gives the whole row at once, when it makes the object.                │
                   │     // This is why setId(), setName(), setEmail() are not needed.                   │
                   │     PatientInfoProxy(Map<String, Object> row) {                                     │
                   │         this.row = row;                                                             │
                   │     }                                                                               │
                   │                                                                                     │
                   │     // Each getter just finds its value in the Map by name.                         │
                   │     public Long getId()      { return (Long) row.get("id"); }                       │
                   │     public String getName()  { return (String) row.get("name"); }                   │
                   │     public String getEmail() { return (String) row.get("email"); }                  │
                   │ }                                                                                   │
                   │                                                                                     │
                   │ What Spring does when we call patientRepository.getAllPatientsInfo() :              │
                   │     List<IPatientInfo> list = new ArrayList<>();                                    │
                   │     for (Map<String, Object> row : rowsFromDB) {                                    │
                   │         list.add(new PatientInfoProxy(row));   // one proxy for each row            │
                   │     }                                                                               │
                   │     return list;                                                                    │
                   │                                                                                     │
                   │ What we do in the test :                                                            │
                   │     List<IPatientInfo> patientInfoList = patientRepository.getAllPatientsInfo();    │
                   │     for (IPatientInfo pi : patientInfoList) {                                       │
                   │         pi.getName();   // row.get("name") -> "Aarav Sharma"                        │
                   │     }                                                                               │
                   │                                                                                     │
                   │ The type of the list is List<IPatientInfo>, but the objects inside it are proxies.  │
                   │ This works because the proxy implements IPatientInfo.                               │
                   └─────────────────────────────────────────────────────────────────────────────────────┘

               WHY ALIAS ('as') IS NECESSARY IN THE QUERY WHEN WE WORK WITH SUCH INTERFACES:
                   (i)   The proxy finds a value by its name. pi.getEmail() means : "give me the value named email".
                   (ii)  This name comes from the alias. 'p.email as email' means : "name this value email".
                   (iii) If we don't write the alias, the data still comes from the DB, but it has no name.
                         So the proxy can't find "email" and getEmail() returns null. We don't get any error,
                         so this mistake is easy to miss.
                   (iv)  The alias must match the getter name, not the column name.
                         Remove "get" and make the first letter small : getEmail() -> email
                   (v)   List<Object[]> does not need an alias because there we get values by position (row[2]).

                   ┌──────────────────────────────────────────────────────────────────────────────────────────┐
                   │ EXAMPLE (row is the Map inside the proxy)                                                │
                   ├──────────────────────────────────────────────────────────────────────────────────────────┤
                   │ WITH ALIAS :  select p.id as id, p.name as name, p.email as email from Patient p         │
                   │     row = { "id" -> 1, "name" -> "Aarav Sharma", "email" -> "aarav.sharma@example.com" } │
                   │     pi.getEmail()  ->  row.get("email")  ->  "aarav.sharma@example.com"                  │
                   │                                                                                          │
                   │ WITHOUT ALIAS :  select p.id, p.name, p.email from Patient p                             │
                   │     row = { no name -> 1, no name -> "Aarav Sharma", no name -> "aarav.sharma@..." }     │
                   │     pi.getEmail()  ->  row.get("email")  ->  null   (nothing is named "email")           │
                   │                                                                                          │
                   │ WRONG ALIAS :  select p.id as id, p.name as name, p.email as mail from Patient p         │
                   │     row = { "id" -> 1, "name" -> "Aarav Sharma", "mail" -> "aarav.sharma@example.com" }  │
                   │     pi.getEmail()  ->  row.get("email")  ->  null   (the name is "mail", not "email")    │
                   └──────────────────────────────────────────────────────────────────────────────────────────┘

            6. Another way is to create a concrete class (like CPatientInfo). Here we write the class
               ourselves, so there is no proxy. We can also make the data modifiable if our business logic
               needs it (by using non-final fields with setters).
               That's an important edge of using a concrete java class.
            7. A java record (introduced in java 16) is another way to hold your projections data in a concrete java class.
               It's just that you can hold data in a concrete class but you can't modify
               it. The only difference is that record provides a very easy and a short syntax for it.
            8. RECOMMENDATION FOR PROD :
                    - Record, as the default choice for projections.
                         (i)  Mistakes are caught early : a wrong number or type of fields in 'select new' gives an error
                              at app startup. In an interface, a wrong alias silently returns null.
                         (ii) It is short, read-only, prints its data, and needs no Lombok or proxy.
                    - Interface is also fine for simple read-only queries.
                    - Use a class if the data needs to be modified for some use case.
                    - Avoid Object[].
     */

    @Query("select p.id, p.name, p.email from Patient p")
    List<Object[]> getAllPatientsInfoAsAnObjectArray();


    // Using alias inside the @Query
    @Query("select p.id as id, p.name as name, p.email as email from Patient p")
    List<IPatientInfo> getAllPatientsInfo();


    @Query("select new com.springlearning.harshit.module3HospitalManagementSystem.dto.CPatientInfo(p.id, p.name) from Patient p")
    List<CPatientInfo> getAllPatientsInfoInAConcreteClass();


    // Using a record. 'new' calls the record's constructor for each row, just like CPatientInfo.
    // Values are matched by position, so no alias is needed, but the order must be same as in the record.
    @Query("select new com.springlearning.harshit.module3HospitalManagementSystem.dto.RPatientInfo(p.id, p.name, p.email) from Patient p")
    List<RPatientInfo> getAllPatientsInfoInARecord();


    // Using Aggregate function inside the @Query
    @Query("select new com.springlearning.harshit.module3HospitalManagementSystem.dto.BloodGroupStats(p.bloodGroup, COUNT(p)) from Patient p group by p.bloodGroup order by COUNT(p) DESC")
    List<BloodGroupStats> getBloodGroupStats();


    // ---------- Modifying Queries --------------

    /* Updates the name directly in the DB with one query, without loading the Patient first.
       @Modifying     : Tells Spring this query changes data (update/delete).
                        Without it, Spring expects rows back (like a select) and it fails,
                        because an update only returns the count of changed rows.
       @Transactional : an update must run inside a transaction.
                        If something fails, the change is rolled back.
       @Param("name") : puts this parameter's value in :name of the query.
       Returns int    : number of rows updated (0 means no patient has this id).
    */
    @Modifying
    @Transactional
    @Query("update Patient p set p.name = :name where p.id = :id")
    int updatePatientNameWithID(@Param("name") String name, @Param("id") Long id);


    // -------- Other Queries used in Project --------------

    Patient findPatientByName(String name);
}
