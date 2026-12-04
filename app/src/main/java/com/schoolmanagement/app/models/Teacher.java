package com.schoolmanagement.app.models;

/**
 * OOP Concept: Inheritance & Encapsulation
 *
 * Teacher extends Person, inheriting id, firstName, lastName, and getFullName().
 * It adds the teacher-specific property: subject.
 */
public class Teacher extends Person {

    private String subject;

    public Teacher() {
        super();
    }

    public Teacher(String id, String firstName, String lastName, String subject) {
        super(id, firstName, lastName);
        this.subject = subject;
    }

    public Teacher(String firstName, String lastName, String subject) {
        super(firstName, lastName);
        this.subject = subject;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    /**
     * OOP Concept: Polymorphism (Method Overriding)
     * Provides a Teacher-specific implementation of Person.getRoleDescription().
     */
    @Override
    public String getRoleDescription() {
        return "Teacher • " + (subject != null ? subject : "General");
    }

    @Override
    public String toString() {
        return getFullName() + " (" + subject + ")";
    }
}
