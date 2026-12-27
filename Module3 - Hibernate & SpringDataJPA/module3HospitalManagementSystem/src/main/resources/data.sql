INSERT INTO patient (name, gender, birth_date, email, blood_group, created_at)
VALUES
    ('Aarav Sharma', 'MALE', '1990-05-10', 'aarav.sharma@example.com', 'O_POSITIVE', NOW()),
    ('Diya Patel', 'FEMALE', '1995-08-20', 'diya.patel@example.com', 'A_POSITIVE', NOW()),
    ('Dishant Verma', 'MALE', '1988-03-15', 'dishant.verma@example.com', 'A_POSITIVE', NOW()),
    ('Neha Iyer', 'FEMALE', '1992-12-01', 'neha.iyer@example.com', 'AB_POSITIVE', NOW()),
    ('Kabir Singh', 'MALE', '1993-07-11', 'kabir.singh@example.com', 'O_POSITIVE', NOW());


--    Why data.sql has to set 'created_at' itself using NOW():
--           1. On startup, Hibernate creates the patient table from 'Patient' entity (spring.jpa.hibernate.ddl-auto=create).
--              Because of @CreationTimestamp annotation used on 'created_at' field,
--              Hibernate 7.4.18 (used here) also makes the 'created_at' column NOT NULL
--              (Hibernate 6.6 did not do this).
--           2. spring.jpa.defer-datasource-initialization=true makes Spring run data.sql only after Hibernate has
--              created the table. By default, Spring runs it before Hibernate, when the table may not exist yet.
--           3. Spring sends data.sql directly to the database: data.sql -> Spring -> JDBC (PostgreSQL driver) -> PostgreSQL.
--              Hibernate is bypassed, so @CreationTimestamp does not fill 'created_at' for these rows.
--              It only works when Hibernate saves the entity, e.g. patientRepository.save(patient).
--           4. The NOT NULL constraint is part of the table in PostgreSQL because Hibernate 7.4.18 added the constraint
--              when it was used to create the table. So it applies to every further insert, including
--              data.sql.
--              Hence, without a value, 'created_at' would be null and the insert would fail, so we use NOW() there.
--           5. NOW() is a built-in PostgreSQL function that returns the current date and time,
--              calculated by PostgreSQL at runtime when the SQL executes.


--    ID isn't set in this script, still it would be populated in DB, even though Hibernate is bypassed. WHY:
--           1. The entity uses GenerationType.IDENTITY, which means the database generates the id, not Hibernate.
--           2. Hibernate only defines id as an identity column when it creates the table.
--           3. After that, PostgreSQL assigns the next number (1, 2, 3...) to every insert that does not provide an id,
--              whether the insert comes from data.sql, DBeaver or Hibernate.

