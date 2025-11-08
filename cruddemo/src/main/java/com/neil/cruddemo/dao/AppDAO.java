package com.neil.cruddemo.dao;

import com.neil.cruddemo.entity.*;

import java.util.List;

public interface AppDAO {
    void saveInstructor(Instructor instructor);

    Instructor findInstructorByID(int id);

    List<Instructor> findAllInstructors();

    Instructor updateInstructor(Instructor instructor);

    String deleteInstructorById(int id);

    //methods for InstructorDetail
    InstructorDetail findInstructorDetailById(int id);

    String deleteInstructorDetailById(int id);

    //Methods for Course
    void saveCourse(Course course);

    Course findCourseById(int id);

    List<Course> findAllCourses();

    List<Course> findCoursesByInstructorId(int instructorId);

    Course updateCourse(Course course);

    String deleteCourseById(int id);

    // Reviews
    List<Review> findReviewsByCourseId(int courseId);

    void addReviewToCourse(int courseId, Review review);

    Review updateReviewComment(int reviewId, String newComment);

    void deleteReviewById(int reviewId);

//    void deleteAllReviewsForCourse(int courseId);

    //Students crud
    // --- Student CRUD ---
    Student saveStudent(Student student);

    Student findStudentById(int id);

    List<Student> findAllStudents();

    Student updateStudent(Student student);

    void deleteStudentById(int id);

    // --- Student enroll/drop + lookups ---
    void enrollStudentInCourse(int studentId, int courseId);

    void dropStudentFromCourse(int studentId, int courseId);

    List<Course> findCoursesByStudentId(int studentId);
}
