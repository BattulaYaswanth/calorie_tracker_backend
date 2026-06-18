package org.yaswanth.calorie_tracker_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.yaswanth.calorie_tracker_backend.entity.DietPlan;
import org.yaswanth.calorie_tracker_backend.entity.DietPlanMeal;

public interface DietPlanMealRepository extends JpaRepository<DietPlanMeal, Long> {
    void deleteByDietPlan(DietPlan dietPlan);
}
