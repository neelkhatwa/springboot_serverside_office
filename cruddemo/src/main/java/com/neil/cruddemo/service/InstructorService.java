package com.neil.cruddemo.service;

import com.neil.cruddemo.entity.*;

import java.util.List;

public interface InstructorService {
    // --- Instructor METHODS ---
    void saveInstructor(Instructor instructor);
    Instructor findInstructorById(int id);
    List<Instructor> findAllInstructor();
    Instructor Instructor(Instructor instructor);
    String deleteInstructorById(int id);

    // --- InstructorDetail METHODS ---
    InstructorDetail findInstructorDetailById(int id);
    String deleteInstructorDetailById(int id);

    // --- COURSE METHODS ---
    void saveCourse(Course course);
    Course findCourseById(int id);
    List<Course> findAllCourses();
    List<Course> findCoursesByInstructorId(int instructorId);
    Course updateCourse(Course course);
    String deleteCourseById(int id);

    // ---- REVIEW METHODS ----
    List<Review> findReviewsByCourseId(int courseId);
    void addReviewToCourse(int courseId, Review review);
    Review updateReviewComment(int reviewId, String newComment);
    void deleteReviewById(int reviewId);

    // Students
    Student saveStudent(Student s);
    Student findStudentById(int id);
    List<Student> findAllStudents();
    Student updateStudent(Student student);
    void deleteStudentById(int id);

    // Enroll / Drop / List courses for a student
    void enrollStudentInCourse(int studentId, int courseId);
    void dropStudentFromCourse(int studentId, int courseId);
    List<Course> findCoursesByStudentId(int studentId);
}
