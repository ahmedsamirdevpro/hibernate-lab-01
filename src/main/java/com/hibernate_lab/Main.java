package com.hibernate_lab;

import com.hibernate_lab.model.Student;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

public class Main {

    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("hibernate-lab");

        EntityManager em = emf.createEntityManager();

        EntityTransaction tx = em.getTransaction();

        try {

            System.out.println("\n========== START PROGRAM ==========\n");

            tx.begin();

            Student student = new Student("Ahmed", 22);

            em.persist(student);

            System.out.println("===== STEP 1: INSERT =====");
            System.out.println(student);


            Student original = em.find(Student.class, student.getId());

            System.out.println("\n===== STEP 2: BEFORE UPDATE =====");
            System.out.println(original);

            original.setName("Ahmed Samir");
            original.setAge(27);

            System.out.println("\n===== AFTER UPDATE =====");
            System.out.println(original);

            tx.commit();

            System.out.println("\n===== INITIAL TRANSACTION COMMITTED =====");

            em.detach(original);

            System.out.println("\n===== STEP 3: DETACH =====");

            System.out.println("Original managed before merge? " + em.contains(original));

            original.setName("Ahmed via merge");
            original.setAge(28);

            tx.begin();

            Student mergedStudent = em.merge(original);

            System.out.println("\n===== AFTER MERGE =====");

            System.out.println("Original managed after merge? " + em.contains(original));

            System.out.println("Merged entity managed? " + em.contains(mergedStudent));

            System.out.println(mergedStudent);

            em.flush();

            tx.commit();

            System.out.println("\n===== MERGE TRANSACTION COMMITTED =====");

            tx.begin();

            Student studentToUpdate = em.find(Student.class, mergedStudent.getId());

            System.out.println("\n===== STEP 4: FLUSH AND CLEAR =====");

            studentToUpdate.setAge(29);

            em.flush();

            System.out.println("Managed before clear? " + em.contains(studentToUpdate));

            em.clear();

            System.out.println("Managed after clear? " + em.contains(studentToUpdate));

            studentToUpdate.setName("This change should not be saved");

            tx.commit();

            System.out.println("\n===== FLUSH AND CLEAR COMPLETED =====");

            System.out.println("\n========== END PROGRAM ==========\n");


        } catch (Exception e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            e.printStackTrace();

        } finally {

            em.close();
            emf.close();

            System.out.println("EntityManager and EntityManagerFactory closed.");
        }
    }
}