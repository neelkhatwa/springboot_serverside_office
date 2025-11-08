package com.neil.cruddemo.service;

import com.neil.cruddemo.dao.AppDAO;
import com.neil.cruddemo.entity.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InstructorServiceImpl implements InstructorService {
    private final AppDAO appDAO;

    // single-ctor beans are auto-wired implicitly
    public InstructorServiceImpl(AppDAO appDAO) {
        this.appDAO = appDAO;
    }

    @Override
    @Transactional
    public void saveInstructor(Instructor instructor) {
        appDAO.saveInstructor(instructor);
    }

    @Override
    public Instructor findInstructorById(int id) {
        return appDAO.findInstructorByID(id);
    }

    @Override
    public List<Instructor> findAllInstructor() {
        return appDAO.findAllInstructors();
    }

    @Override
    @Transactional
    public Instructor Instructor(Instructor instructor) {
        return appDAO.updateInstructor(instructor);
    }

    @Override
    @Transactional
    public String deleteInstructorById(int id) {
        return appDAO.deleteInstructorById(id);
    }

    @Override
    public InstructorDetail findInstructorDetailById(int id) {
        return appDAO.findInstructorDetailById(id);
    }

    @Override
    @Transactional
    public String deleteInstructorDetailById(int id) {
        return appDAO.deleteInstructorDetailById(id);
    }

    @Override
    @Transactional
    public void saveCourse(Course course) {
        appDAO.saveCourse(course);
    }

    @Override
    public Course findCourseById(int id) {
        return appDAO.findCourseById(id);
    }

    @Override
    public List<Course> findAllCourses() {
        return appDAO.findAllCourses();
    }

    @Override
    public List<Course> findCoursesByInstructorId(int instructorId) {
        return appDAO.findCoursesByInstructorId(instructorId);
    }

    @Override
    @Transactional
    public Course updateCourse(Course course) {
        return appDAO.updateCourse(course);
    }

    @Override
    @Transactional
    public String deleteCourseById(int id) {
        return appDAO.deleteCourseById(id);
    }

    @Override
    public List<Review> findReviewsByCourseId(int courseId) {
        return appDAO.findReviewsByCourseId(courseId);
    }

    @Override
    @Transactional
    public void addReviewToCourse(int courseId, Review review) {
        appDAO.addReviewToCourse(courseId, review);
    }

    @Override
    @Transactional
    public Review updateReviewComment(int reviewId, String newComment) {
        return appDAO.updateReviewComment(reviewId, newComment);
    }

    @Override
    @Transactional
    public void deleteReviewById(int reviewId) {
        appDAO.deleteReviewById(reviewId);
    }

    // ...existing methods...

    @Override
    @Transactional
    public Student saveStudent(Student s) {
        return appDAO.saveStudent(s);
    }

    @Override
    public Student findStudentById(int id) {
        return appDAO.findStudentById(id);
    }

    @Override
    public List<Student> findAllStudents() {
        return appDAO.findAllStudents();
    }


    @Override
    @Transactional
    public Student updateStudent(Student student) {
        return appDAO.updateStudent(student);
    }

    @Override
    @Transactional
    public void deleteStudentById(int id) {
        appDAO.deleteStudentById(id);
    }

    @Override
    @Transactional
    public void enrollStudentInCourse(int studentId, int courseId) {
        appDAO.enrollStudentInCourse(studentId, courseId);
    }

    @Override
    @Transactional
    public void dropStudentFromCourse(int studentId, int courseId) {
        appDAO.dropStudentFromCourse(studentId, courseId);
    }

    @Override
    public List<Course> findCoursesByStudentId(int studentId) {
        return appDAO.findCoursesByStudentId(studentId);
    }
}
