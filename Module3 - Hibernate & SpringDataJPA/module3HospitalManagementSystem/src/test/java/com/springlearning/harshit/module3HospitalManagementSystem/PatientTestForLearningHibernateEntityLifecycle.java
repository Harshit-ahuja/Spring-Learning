package com.springlearning.harshit.module3HospitalManagementSystem;

import com.springlearning.harshit.module3HospitalManagementSystem.service.PatientService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class PatientTestForLearningHibernateEntityLifecycle {

    @Autowired
    private PatientService patientService;

    @Test
    public void test_understandingHibernateEntityLifecycle() {
        patientService.understandingHibernateEntityLifecycle();
    }

    @Test
    public void test_understandingHibernateEntityLifecycle_transactional() {
        patientService.understandingHibernateEntityLifecycle_transactional();
    }

    @Test
    public void test_understandingHibernateEntityLifecycle_transactional_fieldOtherThanID() {
      patientService.understandingHibernateEntityLifecycle_transactional_fieldOtherThanID();
    }

    @Test
    public void test_understandingHibernateEntityLifecycle_transactional_makingEntityDirty() {
        patientService.understandingHibernateEntityLifecycle_transactional_makingEntityDirty();
    }

    /*
      ================ HIBERNATE ENTITY LIFECYCLE, ENTITY MANAGER & PERSISTENCE CONTEXT ================

      IN ONE LINE :
            While an entity is inside the persistence context, Hibernate remembers it and watches it.
            Any change we make to it is saved to the DB on its own when the transaction commits.

      THE MAIN WORDS :
            1. Persistence Context : a place in memory where Hibernate keeps the entities it is watching.
                                     It stores them by type + id, like { Patient#2 -> object }.
                                     It is also called the First Level Cache.
            2. EntityManager       : the object we use to work with the persistence context
                                     (find, persist, merge, remove, flush). It is a JPA interface.
                                     Hibernate's own version of it is called Session.
                                     Spring Data JPA repositories use the EntityManager internally.
            3. Transaction         : a group of DB work that is either fully saved (commit) or
                                     fully cancelled (rollback).

            With @Transactional on a service method, all the repository calls in it share the same
            EntityManager, so they also share the same persistence context :

                 method starts -> transaction starts, persistence context is created (empty)
                 method runs   -> entities are loaded into it and watched
                 method ends   -> changes are sent to the DB (flush) -> commit -> context is closed

      ENTITY LIFECYCLE (4 STATES) :

                                        find / findById
                                    DB ────────────────┐
                                                       v
            new Patient()          persist         ┌─────────┐  method ends / detach   ┌──────────┐
            [TRANSIENT] ─────────────────────────> │ MANAGED │ ──────────────────────> │ DETACHED │
                                                   │         │ <────────────────────── │          │
                                                   └─────────┘          merge          └──────────┘
                                                       │ remove
                                                       v
                                                   [REMOVED] ──> row is deleted from the DB on flush

            1. TRANSIENT : a normal Java object made with 'new'. Hibernate does not know about it.
            2. MANAGED   : inside the persistence context. Hibernate watches it and saves its changes.
            3. DETACHED  : was managed earlier, but its context is now closed. It still has its data, but
                           changing it does nothing in the DB.
                           (merge copies its data into a managed object and returns that managed object.
                            The object we passed stays detached.)
            4. REMOVED   : marked for delete.

            repository.save() uses persist for a new entity and merge for an existing one.

      WHAT THE 4 TESTS ABOVE SHOW :

            TEST 1 - WITHOUT @Transactional  ->  2 select queries, p1 == p2 is false
                 Each findById() gets its own persistence context, which closes when the call ends.
                 The second call starts with an empty context, so it goes to the DB again and makes a new
                 object. Both p1 and p2 are DETACHED after their calls.

            TEST 2 - WITH @Transactional  ->  1 select query, p1 == p2 is true
                 Both calls share one persistence context. The first call loads Patient#2 from the DB and
                 keeps it there. The second call finds it there, so there is no second query.
                 p1 and p2 point to the same object in memory.

            TEST 3 - WITH @Transactional, FINDING BY NAME (not id)  ->  2 select queries, p1 == p2 is true
                 The context stores entities by id, so Hibernate can't search it by name. It has to ask the DB
                 both times. But when the second result comes, it sees that this id is already in the context,
                 so it returns the same object instead of making a new one.

            TEST 4 - WITH @Transactional + setName()  ->  1 select and 1 update, without calling save()
                 This is called DIRTY CHECKING :
                 (i)   When Hibernate loads the entity, it also keeps a copy of the original values.
                 (ii)  p1.setName(...) only changes the Java object. The DB is not changed yet.
                 (iii) At the end of the method, Hibernate compares the object with the original values.
                 (iv)  The name is different (the entity is "dirty"), so it runs an update query and commits.
                 If we do the same in the method of TEST 1, nothing is saved, because p1 is detached.

      FLUSH vs COMMIT :
            Flush  : Hibernate sends the pending SQL to the DB. It can still be rolled back.
            Commit : the DB makes the changes permanent. Hibernate flushes on its own before a commit.

      THINGS TO BE CAREFUL ABOUT :
            1. Calling a setter on a managed entity WILL update the DB, even if we never call save().
               So don't change a managed entity just to show different data. Use a DTO for that.
            2. The first level cache works when we find by id. A JPQL query (@Query) or findByName()
               still goes to the DB every time.
            3. An update written with @Modifying + @Query goes directly to the DB. Entities that are already
               in the persistence context are not refreshed, so they can have old data.
            4. The cache lives only as long as its persistence context. It is not shared between
               two different transactions.

      REMEMBER THIS :
            @Transactional method = one shared persistence context
                                  = same id gives the same object + changes are saved without save()
     */
}
