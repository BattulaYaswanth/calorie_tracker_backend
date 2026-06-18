package org.yaswanth.calorie_tracker_backend.repository;

import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.yaswanth.calorie_tracker_backend.entity.DietPlan;

import java.time.LocalDate;
import java.util.List;


public interface DietPlanRepository extends JpaRepository<DietPlan, Long> {
    @Query("SELECT d FROM DietPlan d LEFT JOIN FETCH d.meals WHERE d.user.id = :userId AND d.isActive = true")
    List<DietPlan> findActivePlanWithMealsByUserId(@Param("userId") Long userId);

    boolean existsByIdAndUserId(long planId, Long id);

    void deleteByEndDateBefore(LocalDate now);
}
