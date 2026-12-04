package com.schoolmanagement.app.models;

/**
 * OOP Concept: Inheritance & Encapsulation
 *
 * Parent extends Person, inheriting id, firstName, lastName, and getFullName().
 * It adds parent/guardian contact properties: phoneNumber, email, and address.
 */
public class Parent extends Person {

    private String phoneNumber;
    private String email;
    private String address;

    public Parent() {
        super();
    }

    public Parent(String id, String firstName, String lastName, String phoneNumber, String email, String address) {
        super(id, firstName, lastName);
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
    }

    public Parent(String firstName, String lastName, String phoneNumber, String email, String address) {
        super(firstName, lastName);
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * OOP Concept: Polymorphism (Method Overriding)
     * Provides a Parent-specific implementation of Person.getRoleDescription().
     */
    @Override
    public String getRoleDescription() {
        return "Parent • " + (phoneNumber != null && !phoneNumber.isEmpty() ? phoneNumber : "No phone");
    }

    @Override
    public String toString() {
        if (getId() == null) {
            return getFirstName() != null ? getFirstName() : "-- Unassigned --";
        }
        return getFullName() + " (" + (phoneNumber != null ? phoneNumber : "No phone") + ")";
    }
}
