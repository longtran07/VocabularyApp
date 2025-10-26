package com.longtn.vocab.repository;

import com.longtn.vocab.dtos.response.SessionInfo;
import com.longtn.vocab.model.ReadingSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReadingSessionRepository extends JpaRepository<ReadingSession,Long> {
    @Query("""
        SELECT r FROM ReadingSession r
        WHERE (:content IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', :content, '%')))
          AND (:startDate IS NULL OR :endDate IS NULL OR r.createdAt BETWEEN :startDate AND :endDate) 
          AND (:wordCount IS NULL OR r.newWordsCount = :wordCount)
          AND (:tags IS NULL OR r.tags IN :tags)
          AND (:sourceTypes IS NULL OR r.textSource IN :sourceTypes)
    """)
    Page<ReadingSession> listReadingHistory(@Param("content") String content,
                                            @Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate,
                                            @Param("wordCount") Integer wordCount,
                                            @Param("tags") List<String> tags,
                                            @Param("sourceTypes") List<String> sourceTypes,
                                            Pageable pageable);
}
