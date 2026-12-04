package com.schoolmanagement.app.models;

/**
 * OOP Concept: Inheritance & Encapsulation
 *
 * Student extends Person, inheriting id, firstName, lastName, and getFullName().
 * It adds student-specific properties: admissionNumber, classId, and parentId.
 */
public class Student extends Person {

    private String admissionNumber;
    private String classId;
    private String parentId;

    // Optional display helpers populated when joining with school_classes and parents
    private String className;
    private String parentName;
    private String parentPhone;

    public Student() {
        super();
    }

    public Student(String id, String firstName, String lastName, String admissionNumber, String classId, String parentId) {
        super(id, firstName, lastName);
        this.admissionNumber = admissionNumber;
        this.classId = classId;
        this.parentId = parentId;
    }

    public Student(String firstName, String lastName, String admissionNumber, String classId, String parentId) {
        super(firstName, lastName);
        this.admissionNumber = admissionNumber;
        this.classId = classId;
        this.parentId = parentId;
    }

    public String getAdmissionNumber() {
        return admissionNumber;
    }

    public void setAdmissionNumber(String admissionNumber) {
        this.admissionNumber = admissionNumber;
    }

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public String getParentPhone() {
        return parentPhone;
    }

    public void setParentPhone(String parentPhone) {
        this.parentPhone = parentPhone;
    }

    public boolean isAssignedToClass() {
        return classId != null && !classId.trim().isEmpty();
    }

    public boolean hasAssignedParent() {
        return parentId != null && !parentId.trim().isEmpty();
    }

    /**
     * OOP Concept: Polymorphism (Method Overriding)
     * Provides a Student-specific implementation of Person.getRoleDescription().
     */
    @Override
    public String getRoleDescription() {
        return "Student • Admission #" + (admissionNumber != null ? admissionNumber : "N/A");
    }

    @Override
    public String toString() {
        return getFullName() + " (" + admissionNumber + ")";
    }
}
