package com.jobtracker.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

@Entity
@Table(name = "applications")
public class JobApplication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Company name is required.")
    @Size(max = 150, message = "Company name must be 150 characters or fewer.")
    @Column(nullable = false, length = 150)
    private String company;

    @NotBlank(message = "Job role is required.")
    @Size(max = 150, message = "Job role must be 150 characters or fewer.")
    @Column(nullable = false, length = 150)
    private String role;

    @NotNull(message = "Applied date is required.")
    @Column(name = "applied_date", nullable = false)
    private LocalDate appliedDate;

    @NotBlank(message = "Status is required.")
    @Pattern(regexp = "(?i)APPLIED|INTERVIEW|REJECTED|OFFER", message = "Status must be one of: APPLIED, INTERVIEW, REJECTED, OFFER.")
    @Column(nullable = false, length = 30)
    private String status;

    @Column(columnDefinition = "TEXT")
    private String notes;

    public JobApplication() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public LocalDate getAppliedDate() { return appliedDate; }
    public void setAppliedDate(LocalDate appliedDate) { this.appliedDate = appliedDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
