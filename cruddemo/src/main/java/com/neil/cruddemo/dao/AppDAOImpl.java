package com.neil.cruddemo.dao;

import com.neil.cruddemo.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AppDAOImpl implements AppDAO{

    //define entityManager

    private EntityManager entityManager;

    //inject entity manager using constructor injection
    @Autowired
    public AppDAOImpl(EntityManager theEntityManager){
        this.entityManager = theEntityManager;
    }


    @Override
    public void saveInstructor(Instructor instructor) {
        entityManager.persist(instructor);
    }

    @Override
    public Instructor findInstructorByID(int id) {
        return entityManager.find(Instructor.class, id);
    }

    @Override
    public List<Instructor> findAllInstructors() {
        return entityManager.
                createQuery("SELECT i FROM Instructor i", Instructor.class)
                .getResultList();
    }

    @Override
    public Instructor updateInstructor(Instructor instructor) {

        return entityManager.merge(instructor);
    }

    @Override
    public String deleteInstructorById(int id) {
        Instructor instructor = entityManager.find(Instructor.class, id);

        List<Course> courses = instructor.getCourses();

        //break association of all courses for instructor
        for(Course course:courses){
            course.setInstructor(null);
        }

        entityManager.remove(instructor);

        return "Instructor removed id- " + id ;
    }

    //for InstructorDetail
    @Override
    public InstructorDetail findInstructorDetailById(int id) {
        return entityManager.find(InstructorDetail.class, id);
    }

    @Override
    public String deleteInstructorDetailById(int id) {
        //retrieve Instructor detail
        InstructorDetail instructorDetail = entityManager.find(InstructorDetail.class, id);

        //remove the associated object reference
        //break bidirectional link
        instructorDetail.getInstructor().setDetail(null);

        //delete instructor detail
        entityManager.remove(instructorDetail);

        return "Instructor Detail and Instructor related to it deleted, Instructor Detail Id- " + id;
    }

    @Override
    public void saveCourse(Course course) {
        entityManager.persist(course);
    }

    @Override
    public Course findCourseById(int id) {
        return entityManager.find(Course.class, id);
    }

    @Override
    public List<Course> findAllCourses() {
        return entityManager.
                createQuery("SELECT i FROM Course i", Course.class)
                .getResultList();
    }

    @Override
    public List<Course> findCoursesByInstructorId(int instructorId) {
        Instructor instructor = entityManager.find(Instructor.class, instructorId);

        return instructor.getCourses();
    }

    @Override
    public Course updateCourse(Course course) {
       return entityManager.merge(course);
    }

    @Override
    public String deleteCourseById(int id) {
        Course course = entityManager.find(Course.class, id);

        entityManager.remove(course);

        return "Course removed id - " + id;
    }

    //Reviews

    @Override
    public List<Review> findReviewsByCourseId(int courseId) {
        TypedQuery<Review> q = entityManager.createQuery(
            "select r from Course c join c.reviews r where c.id = :cid",
            Review.class
    );
        q.setParameter("cid", courseId);
        return q.getResultList();
    }

    @Override
    public void addReviewToCourse(int courseId, Review review) {
        Course course = entityManager.find(Course.class, courseId);

        course.getReviews().add(review);
    }

    @Override
    public Review updateReviewComment(int reviewId, String newComment) {
        Review r = entityManager.find(Review.class, reviewId);
        if (r == null) {
            throw new IllegalArgumentException("Review not found: " + reviewId);
        }
        r.setComment(newComment); // dirty checking updates row
        return r;
    }

    @Override
    public void deleteReviewById(int reviewId) {
        Review r = entityManager.find(Review.class, reviewId);
        if (r != null) {
            entityManager.remove(r);
        }
    }

//    @Override
//    public void deleteAllReviewsForCourse(int courseId) {
//        entityManager.createQuery(
//                "delete from Review r where r.id in " +
//                        "(select r2.id from Course c join c.reviews r2 where c.id = :cid)"
//        ).setParameter("cid", courseId).executeUpdate();
//
//    }

    // ================= Student CRUD =================

    @Override
    public Student saveStudent(Student s) {
        entityManager.persist(s);
        return s;
    }

    @Override
    public Student findStudentById(int id) {
        return entityManager.find(Student.class, id);
    }

    @Override
    public List<Student> findAllStudents() {
        TypedQuery<Student> q = entityManager.createQuery("from Student", Student.class);
        return q.getResultList();
    }

    @Override
    public Student updateStudent(Student student) {
        return entityManager.merge(student);
    }


    @Override
    public void deleteStudentById(int id) {
        Student s = entityManager.find(Student.class, id);
        if (s != null) {
            // detach from courses to avoid constraint hiccups
            if (s.getCourses() != null) {
                s.getCourses().forEach(c -> c.getStudents().remove(s));
                s.getCourses().clear();
            }
            entityManager.remove(s);
        }
    }

    // ================= Enroll / Drop =================

    @Override
    public void enrollStudentInCourse(int studentId, int courseId) {
        Student s = entityManager.find(Student.class, studentId);
        if (s == null) throw new IllegalArgumentException("Student not found: " + studentId);

        Course c = entityManager.find(Course.class, courseId);
        if (c == null) throw new IllegalArgumentException("Course not found: " + courseId);

        // update both sides to be safe regardless of owning side
        s.getCourses().add(c);
        c.getStudents().add(s);
    }

    @Override
    public void dropStudentFromCourse(int studentId, int courseId) {
        Student s = entityManager.find(Student.class, studentId);
        if (s == null) throw new IllegalArgumentException("Student not found: " + studentId);

        Course c = entityManager.find(Course.class, courseId);
        if (c == null) throw new IllegalArgumentException("Course not found: " + courseId);

        s.getCourses().remove(c);
        c.getStudents().remove(s);
    }

    @Override
    public List<Course> findCoursesByStudentId(int studentId) {
        // works even if courses is LAZY, since we select join
        TypedQuery<Course> q = entityManager.createQuery(
                "select c from Student s join s.courses c where s.id = :sid", Course.class);
        q.setParameter("sid", studentId);
        return q.getResultList();
    }


}
