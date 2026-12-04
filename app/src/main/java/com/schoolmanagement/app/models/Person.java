package com.schoolmanagement.app.models;

import java.io.Serializable;

/**
 * OOP Concept: Abstraction & Inheritance
 *
 * Person is an abstract base class that holds properties and behavior
 * shared by both Student and Teacher (id, firstName, lastName).
 *
 * Because it is abstract, you cannot create a raw "new Person()" object;
 * you must create a specific subclass like Student or Teacher.
 */
public abstract class Person implements Serializable {

    // OOP Concept: Encapsulation
    // Fields are private so they can only be accessed or modified through getters and setters.
    private String id;
    private String firstName;
    private String lastName;

    public Person() {
    }

    public Person(String id, String firstName, String lastName) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public Person(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Shared helper method inherited by all subclasses.
     */
    public String getFullName() {
        String first = firstName != null ? firstName.trim() : "";
        String last = lastName != null ? lastName.trim() : "";
        return (first + " " + last).trim();
    }

    /**
     * OOP Concept: Polymorphism
     * Each subclass (Student, Teacher) provides its own implementation of this method.
     */
    public abstract String getRoleDescription();
}
