package com.priyanathbhukta.parallelfilehub.repository;

import com.priyanathbhukta.parallelfilehub.entity.ProcessingResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProcessingResultRepository extends JpaRepository<ProcessingResult, Long> {
    List<ProcessingResult> findByFileRecordId(Long fileRecordId);
}