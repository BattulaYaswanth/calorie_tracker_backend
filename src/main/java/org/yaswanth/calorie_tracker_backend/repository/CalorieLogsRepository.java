package org.yaswanth.calorie_tracker_backend.repository;

import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.yaswanth.calorie_tracker_backend.dtos.CalorieSummaryDto;
import org.yaswanth.calorie_tracker_backend.entity.CalorieLogs;

import java.util.List;

public interface CalorieLogsRepository extends JpaRepository<CalorieLogs, Long> {

    List<CalorieLogs> findAllByUserId(Long id);
    @Query(value = """
        SELECT 
          DATE(logged_at) AS date, 
          SUM(estimated_calories) AS calories 
        FROM calorie_logs 
        WHERE user_id = :userId 
        GROUP BY DATE(logged_at) 
        ORDER BY date
        """, nativeQuery = true)
    List<CalorieSummaryDto> getDailyCalorieSummary(@Param("userId") Long userId);
}
