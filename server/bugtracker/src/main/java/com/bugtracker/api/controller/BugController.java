package com.bugtracker.api.controller;

import com.bugtracker.api.enums.Status;
import com.bugtracker.api.model.Bug;
import com.bugtracker.api.repository.BugRepository;
import com.bugtracker.api.repository.ProjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bugs")
public class BugController {

    private final BugRepository bugRepository;
    private final ProjectRepository projectRepository;

    public BugController(BugRepository bugRepository, ProjectRepository projectRepository) {
        this.bugRepository = bugRepository;
        this.projectRepository = projectRepository;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Bug bug) {
        if (bug.getProjId() == null) {
            return ResponseEntity.badRequest().body("projId is required");
        }
        if (!projectRepository.existsById(bug.getProjId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Project not found");
        }
        if (bug.getStatus() == null) {
            bug.setStatus(Status.BACKLOG);
        }
        Bug saved = bugRepository.save(bug);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        return bugRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<Bug> getAll(@RequestParam(required = false) Long projId) {
        if (projId != null) {
            return bugRepository.findByProjId(projId);
        }
        return bugRepository.findAll();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Bug bug) {
        return bugRepository.findById(id)
                .map(existing -> {
                    if (bug.getProjId() != null) {
                        if (!projectRepository.existsById(bug.getProjId())) {
                            return ResponseEntity.<Bug>status(HttpStatus.NOT_FOUND).build();
                        }
                        existing.setProjId(bug.getProjId());
                    }
                    if (bug.getStatus() != null) {
                        existing.setStatus(bug.getStatus());
                    }
                    if (bug.getTitle() != null) {
                        existing.setTitle(bug.getTitle());
                    }
                    if (bug.getDescription() != null) {
                        existing.setDescription(bug.getDescription());
                    }
                    return ResponseEntity.ok(bugRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!bugRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        bugRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
