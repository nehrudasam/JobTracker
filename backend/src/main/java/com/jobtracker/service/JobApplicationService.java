package com.jobtracker.service;

import com.jobtracker.entity.JobApplication;
import com.jobtracker.exception.ResourceNotFoundException;
import com.jobtracker.repository.JobApplicationRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class JobApplicationService {
    private final JobApplicationRepository repository;

    public JobApplicationService(JobApplicationRepository repository) {
        this.repository = repository;
    }

    public List<JobApplication> getAll() {
        return repository.findAll(Sort.by(Sort.Order.desc("appliedDate"), Sort.Order.desc("id")));
    }

    public JobApplication getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
    }

    public JobApplication create(JobApplication application) {
        application.setId(null);
        normalize(application);
        return repository.save(application);
    }

    public JobApplication update(Long id, JobApplication updated) {
        JobApplication existing = getById(id);
        normalize(updated);
        existing.setCompany(updated.getCompany());
        existing.setRole(updated.getRole());
        existing.setAppliedDate(updated.getAppliedDate());
        existing.setStatus(updated.getStatus());
        existing.setNotes(updated.getNotes());
        return repository.save(existing);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Application not found: " + id);
        }
        repository.deleteById(id);
    }

    private void normalize(JobApplication application) {
        if (application.getCompany() != null) {
            application.setCompany(application.getCompany().trim());
        }
        if (application.getRole() != null) {
            application.setRole(application.getRole().trim());
        }
        if (application.getStatus() != null) {
            application.setStatus(application.getStatus().trim().toUpperCase(Locale.ROOT));
        }
        if (application.getNotes() != null) {
            String trimmedNotes = application.getNotes().trim();
            application.setNotes(trimmedNotes.isEmpty() ? null : trimmedNotes);
        }
    }
}
