package model;

import java.time.LocalDate;

/** One student's application for one scholarship. */
public class Application {
    private int id;
    private final Student student;
    private final Scholarship scholarship;
    private final LocalDate submittedOn;
    private ApplicationStatus status = ApplicationStatus.UNDER_REVIEW;
    private Integer score;        // null until the reviewer scores it
    private Decision decision;    // null until the reviewer decides

    public Application(Student student, Scholarship scholarship, LocalDate submittedOn) {
        this.student = student;
        this.scholarship = scholarship;
        this.submittedOn = submittedOn;
    }

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }
    public Student getStudent()                 { return student; }
    public Scholarship getScholarship()         { return scholarship; }
    public LocalDate getSubmittedOn()           { return submittedOn; }
    public ApplicationStatus getStatus()        { return status; }
    public void setStatus(ApplicationStatus s)  { this.status = s; }
    public Integer getScore()                   { return score; }
    public void setScore(Integer score)         { this.score = score; }
    public Decision getDecision()               { return decision; }
    public void setDecision(Decision d)         { this.decision = d; }
}
