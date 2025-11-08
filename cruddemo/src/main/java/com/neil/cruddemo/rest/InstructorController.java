package com.neil.cruddemo.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.neil.cruddemo.entity.*;
import com.neil.cruddemo.service.InstructorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/instructors")
public class InstructorController {

    private final InstructorService service;

    public InstructorController(InstructorService service) {
        this.service = service;
    }

    // --- Request DTO ---
    public static class InstructorRequest {
         public String firstName;
         public String lastName;
         public String email;
         public String youtubeChannel;
         public String hobby;
         public String title;
    }


    // --- Response DTO (keeps response shape clean) ---
    public static class InstructorResponse {
        public Integer id;
        public String firstName;
        public String lastName;
        public String email;
        public Integer detailId;
        public String youtubeChannel;
        public String hobby;

        public static InstructorResponse from(Instructor e) {
            InstructorResponse r = new InstructorResponse();
            r.id = e.getId();
            r.firstName = e.getFirstName();
            r.lastName = e.getLastName();
            r.email = e.getEmail();
            if (e.getDetail() != null) {
                r.detailId = e.getDetail().getId();
                r.youtubeChannel = e.getDetail().getYoutubeChannel();
                r.hobby = e.getDetail().getHobby();
            }
            return r;
        }
    }

    @PostMapping
    public ResponseEntity<InstructorResponse> create( @RequestBody InstructorRequest body) {
        InstructorDetail detail = new InstructorDetail(body.youtubeChannel, body.hobby);
        Instructor instructor = new Instructor(body.firstName, body.lastName, body.email, detail);

        service.saveInstructor(instructor); // persisted; ids are set

        URI location = URI.create("/api/instructors/" + instructor.getId());
        return ResponseEntity
                .created(location) // HTTP 201
                .body(InstructorResponse.from(instructor));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Instructor> getById(@PathVariable int id) {
        Instructor found = service.findInstructorById(id);
        return (found == null) ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(found);
    }

    @GetMapping
    public ResponseEntity<List<Instructor>> getAll(){
        List<Instructor> instructors = service.findAllInstructor();
        return ResponseEntity.ok(instructors);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Instructor> update(@PathVariable int id,
                                             @RequestBody InstructorRequest body) {
        Instructor existing = service.findInstructorById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }

        // Update scalar fields only if provided
        if (body.firstName != null) existing.setFirstName(body.firstName);
        if (body.lastName  != null) existing.setLastName(body.lastName);
        if (body.email     != null) existing.setEmail(body.email);

        // Update nested detail (create if missing)
        InstructorDetail detail = existing.getDetail();
        if (detail == null) {
            detail = new InstructorDetail(
                    body.youtubeChannel != null ? body.youtubeChannel : "",
                    body.hobby != null ? body.hobby : ""
            );
            existing.setDetail(detail);
        } else {
            if (body.youtubeChannel != null) detail.setYoutubeChannel(body.youtubeChannel);
            if (body.hobby != null)          detail.setHobby(body.hobby);
        }

        Instructor saved = service.Instructor(existing);
        return ResponseEntity.ok(saved);
    }



    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteInstructorById(@PathVariable int id){
        String message = service.deleteInstructorById(id);

        return ResponseEntity.ok((message));
    }

    // ======== INSTRUCTOR DETAIL ENDPOINTS ========
    @GetMapping("/details/{id}")
    public ResponseEntity<InstructorDetail> getDetailById(@PathVariable int id) {
        InstructorDetail detail = service.findInstructorDetailById(id); // expose via service
        return (detail == null) ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(detail);
    }

    @DeleteMapping("/details/{id}")
    public ResponseEntity<String> deleteDetailById(@PathVariable int id){
        String message = service.deleteInstructorDetailById(id);
        return ResponseEntity.ok(message);
    }

    // ======== COURSE ENDPOINTS ========

    // Create a course under an instructor
    @PostMapping("/{instructorId}/courses")
    public ResponseEntity<Course> createCourseRaw(@PathVariable int instructorId,
                                                  @RequestBody String rawJson) throws Exception {
        Instructor owner = service.findInstructorById(instructorId);
        if (owner == null) return ResponseEntity.notFound().build();

        // parse manually
        ObjectMapper mapper = new ObjectMapper();
        Course body = mapper.readValue(rawJson, Course.class);

        body.setInstructor(owner);
        service.saveCourse(body);
        return ResponseEntity.ok(body);
    }

    // Get all courses (flat)
    @GetMapping("/courses-all")
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(service.findAllCourses());
    }

    // Get courses for a specific instructor
    @GetMapping("/{instructorId}/courses")
    public ResponseEntity<?> getCoursesByInstructor(@PathVariable int instructorId) {
        Instructor owner = service.findInstructorById(instructorId);
        if (owner == null) return ResponseEntity.notFound().build();
        List<Course> list = service.findCoursesByInstructorId(instructorId);
        return ResponseEntity.ok(list);
    }


    // Get one course by id
    @GetMapping("/courses/{courseId}")
    public ResponseEntity<?> getCourseById(@PathVariable int courseId) {
        Course course = service.findCourseById(courseId);
        return (course == null) ? ResponseEntity.notFound().build() : ResponseEntity.ok(course);
    }

    // Update a course (PUT = replace/merge simple)
    @PutMapping("/courses/{courseId}")
    public ResponseEntity<?> updateCourse(@PathVariable int courseId, @RequestBody Course body) {
        Course existing = service.findCourseById(courseId);
        if (existing == null) return ResponseEntity.notFound().build();

        // ensure the id is preserved
        body.setId(courseId);

        // keep current instructor unless client explicitly provided a different one
        if (body.getInstructor() == null) {
            body.setInstructor(existing.getInstructor());
        }
        Course saved = service.updateCourse(body);
        return ResponseEntity.ok(saved);
    }

    // Delete a course by id
    @DeleteMapping("/courses/{courseId}")
    public ResponseEntity<?> deleteCourse(@PathVariable int courseId) {
        Course existing = service.findCourseById(courseId);
        if (existing == null) return ResponseEntity.notFound().build();
        String message = service.deleteCourseById(courseId);
        return ResponseEntity.ok(message);
    }


    // ======== REVIEW ENDPOINTS ========

    // Create a review for a course
    @PostMapping("/courses/{courseId}/reviews")
    public ResponseEntity<Review> createReview(
            @PathVariable int courseId,
            @RequestBody Review body) {
        // Expect { "comment": "..." }
        if (body.getComment() == null || body.getComment().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        service.addReviewToCourse(courseId, new Review(body.getComment()));
        // body has no id until flush; not returning Location here—keep it simple
        return ResponseEntity.ok(body);
    }

    @GetMapping("/courses/{courseId}/reviews")
    public ResponseEntity<List<Review>> listReviews(@PathVariable int courseId) {
        return ResponseEntity.ok(service.findReviewsByCourseId(courseId));
    }

    // Update only the comment
    public static class UpdateReviewRequest {
        public String comment;
    }

    @PutMapping("/reviews/{reviewId}")
    public ResponseEntity<Review> updateReview(
            @PathVariable int reviewId,
            @RequestBody UpdateReviewRequest body) {
        if (body == null || body.comment == null || body.comment.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        Review updated = service.updateReviewComment(reviewId, body.comment);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> deleteReview(@PathVariable int reviewId) {
        service.deleteReviewById(reviewId);
        return ResponseEntity.noContent().build();
    }

    // ======== STUDENTS CRUD ========

    // Create
    public static class StudentRequest {
        public String firstName;
        public String lastName;
        public String email;
    }

    @PostMapping("/students")
    public ResponseEntity<Student> createStudent(@RequestBody StudentRequest body) {
        if (body == null) return ResponseEntity.badRequest().build();
        Student s = new Student();
        s.setFirstName(body.firstName);
        s.setLastName(body.lastName);
        s.setEmail(body.email);
        Student saved = service.saveStudent(s);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Read by id
    @GetMapping("/students/{id}")
    public ResponseEntity<Student> getStudent(@PathVariable int id) {
        Student s = service.findStudentById(id);
        return (s == null) ? ResponseEntity.notFound().build() : ResponseEntity.ok(s);
    }

    // List all
    @GetMapping("/students")
    public ResponseEntity<List<Student>> listStudents() {
        return ResponseEntity.ok(service.findAllStudents());
    }

    @PutMapping("/students/{id}")
    public ResponseEntity<Student> updateStudent(
            @PathVariable int id,
            @RequestBody StudentRequest body) {
        try {
            Student st = new Student();
            st.setId(id);
            st.setFirstName(body.firstName);
            st.setLastName(body.lastName);
            st.setEmail(body.email);
            Student updated = service.updateStudent(st);

            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete
    @DeleteMapping("/students/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable int id) {
        service.deleteStudentById(id);
        return ResponseEntity.noContent().build();
    }

    // Enroll a student in a course
    @PostMapping("/students/{studentId}/courses/{courseId}")
    public ResponseEntity<String> enroll(
            @PathVariable int studentId,
            @PathVariable int courseId) {
        try {
            service.enrollStudentInCourse(studentId, courseId);
            return ResponseEntity.ok("Enrolled student " + studentId + " in course " + courseId);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }

    // Drop a student from a course
    @DeleteMapping("/students/{studentId}/courses/{courseId}")
    public ResponseEntity<String> drop(
            @PathVariable int studentId,
            @PathVariable int courseId) {
        try {
            service.dropStudentFromCourse(studentId, courseId);
            return ResponseEntity.ok("Dropped student " + studentId + " from course " + courseId);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }

    // List a student's courses
    @GetMapping("/students/{studentId}/courses")
    public ResponseEntity<List<Course>> listStudentCourses(@PathVariable int studentId) {
        return ResponseEntity.ok(service.findCoursesByStudentId(studentId));
    }
}

