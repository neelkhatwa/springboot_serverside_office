package com.neil.cruddemo.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

//annotate the class asa an entity and map to db table
@Entity
@Table(name = "instructor")
public class Instructor {

    //define fields and annotate them with db column names
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id")
    private int id;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "email")
    private String email;

    //********* set up mapping to instructorDetail entity
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "instructor_detail_id")
    @JsonManagedReference("instructor-detail")
    private InstructorDetail detail;


    //mapped by maps back to instructor property in course class
    @OneToMany(mappedBy = "instructor", cascade = {
            CascadeType.PERSIST, CascadeType.MERGE,
            CascadeType.DETACH, CascadeType.REFRESH
    })
    @JsonManagedReference("instructor-courses")
    private List<Course> courses;

    private Instructor() {}
    //create constructor
    public Instructor(String firstName, String lastName, String email, InstructorDetail detail) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.detail = detail;
    }

    //getters and setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public InstructorDetail getDetail() {
        return detail;
    }

    public void setDetail(InstructorDetail detail) {
        this.detail = detail;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public void setCourses(List<Course> courses) {
        this.courses = courses;
    }

    //add convenience method for bi-directional relationship
     public void add(Course tempCourse){
        if(courses == null){
            courses = new ArrayList<>();

            courses.add(tempCourse);

            tempCourse.setInstructor(this);
        }
     }


    @Override
    public String toString() {
        return "Instructor{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", detail=" + detail +
                '}';
    }
}
