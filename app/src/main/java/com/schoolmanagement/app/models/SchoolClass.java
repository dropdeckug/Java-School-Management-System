package com.schoolmanagement.app.models;

import java.io.Serializable;

/**
 * OOP Concept: Encapsulation & Object Modeling
 *
 * Represents a school class (e.g., "Senior One") and links to its
 * responsible teacher through teacherId (foreign key).
 */
public class SchoolClass implements Serializable {

    private String id;
    private String className;
    private String teacherId;

    // Optional display helper populated when joining with teachers
    private String teacherName;

    public SchoolClass() {
    }

    public SchoolClass(String id, String className, String teacherId) {
        this.id = id;
        this.className = className;
        this.teacherId = teacherId;
    }

    public SchoolClass(String className, String teacherId) {
        this.className = className;
        this.teacherId = teacherId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public boolean hasAssignedTeacher() {
        return teacherId != null && !teacherId.trim().isEmpty();
    }

    @Override
    public String toString() {
        return className != null ? className : "";
    }
}
