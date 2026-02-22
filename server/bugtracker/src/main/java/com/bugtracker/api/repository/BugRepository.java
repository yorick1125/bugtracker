package com.bugtracker.api.repository;

import com.bugtracker.api.enums.Status;
import com.bugtracker.api.model.Bug;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BugRepository extends JpaRepository<Bug, Long> {

    List<Bug> findByProjId(Long projId);

    List<Bug> findByProjIdAndStatus(Long projId, Status status);
}
