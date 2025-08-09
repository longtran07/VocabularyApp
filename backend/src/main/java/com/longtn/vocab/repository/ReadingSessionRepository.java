package com.longtn.vocab.repository;

import com.longtn.vocab.model.ReadingSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReadingSessionRepository extends JpaRepository<ReadingSession,Long> {
}
