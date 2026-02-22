package com.bugtracker.api.controller;

import com.bugtracker.api.model.Project;
import com.bugtracker.api.repository.ProjectRepository;
import com.bugtracker.api.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectController(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Project project) {
        if (project.getUserId() == null) {
            return ResponseEntity.badRequest().body("userId is required");
        }
        if (!userRepository.existsById(project.getUserId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User not found");
        }
        if (project.getName() == null) {
            project.setName("Untitled Project");
        }
        Project saved = projectRepository.save(project);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return projectRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<Project> getAll(@RequestParam(required = false) Long userId) {
        if (userId != null) {
            return projectRepository.findByUserId(userId);
        }
        return projectRepository.findAll();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Project project) {
        return projectRepository.findById(id)
                .map(existing -> {
                    if (project.getUserId() != null) {
                        if (!userRepository.existsById(project.getUserId())) {
                            return ResponseEntity.<Project>status(HttpStatus.NOT_FOUND).build();
                        }
                        existing.setUserId(project.getUserId());
                    }
                    if (project.getName() != null) {
                        existing.setName(project.getName());
                    }
                    return ResponseEntity.ok(projectRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!projectRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        projectRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
