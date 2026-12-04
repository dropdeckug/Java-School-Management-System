package com.schoolmanagement.app;

import com.schoolmanagement.app.models.Parent;
import com.schoolmanagement.app.models.Person;
import com.schoolmanagement.app.models.SchoolClass;
import com.schoolmanagement.app.models.Student;
import com.schoolmanagement.app.models.Teacher;
import com.schoolmanagement.app.utils.ValidationUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests verifying OOP concepts (inheritance, encapsulation, polymorphism)
 * and form validation utilities.
 */
public class ModelOopTest {

    @Test
    public void studentTeacherAndParentDemonstrateInheritanceAndPolymorphism() {
        Person student = new Student("1", "Alice", "Walker", "ADM-1001", "class-1", "parent-1");
        Person teacher = new Teacher("2", "John", "Smith", "Mathematics");
        Person parent = new Parent("3", "Robert", "Walker", "+254712345601", "robert@example.com", "12 Oak Street");

        assertEquals("Alice Walker", student.getFullName());
        assertEquals("John Smith", teacher.getFullName());
        assertEquals("Robert Walker", parent.getFullName());

        // Polymorphism: calling getRoleDescription() on Person reference
        assertEquals("Student • Admission #ADM-1001", student.getRoleDescription());
        assertEquals("Teacher • Mathematics", teacher.getRoleDescription());
        assertEquals("Parent • +254712345601", parent.getRoleDescription());
    }

    @Test
    public void studentAndClassHelperMethodsWork() {
        Student linkedStudent = new Student("s1", "Alice", "Walker", "ADM-1001", "c1", "p1");
        assertTrue(linkedStudent.isAssignedToClass());
        assertTrue(linkedStudent.hasAssignedParent());

        SchoolClass assigned = new SchoolClass("c1", "Senior One", "t1");
        SchoolClass unassigned = new SchoolClass("c2", "Senior Two", null);

        assertTrue(assigned.hasAssignedTeacher());
        assertFalse(unassigned.hasAssignedTeacher());
        assertEquals("Senior One", assigned.toString());
    }

    @Test
    public void validationUtilsChecksInputsCorrectly() {
        assertTrue(ValidationUtils.isBlank("   "));
        assertFalse(ValidationUtils.isBlank("John"));
        assertTrue(ValidationUtils.isValidAdmissionNumber("ADM-1001"));
        assertFalse(ValidationUtils.isValidAdmissionNumber("A1"));
        assertTrue(ValidationUtils.isValidPhoneNumber("+254712345601"));
        assertFalse(ValidationUtils.isValidPhoneNumber("123"));
    }
}
