package org.yaswanth.calorie_tracker_backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "diet_plan_meals")
@Getter
@Setter
public class DietPlanMeal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false)
    private DietPlan dietPlan;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false)
    private DayOfWeek dayOfWeek;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false)
    private MealType mealType;

    @Column(name = "target_calories", nullable = false)
    private int targetCalories = 0;

    @Column(name = "target_protein_g")
    private int targetProteinG = 0;

    @Column(name = "target_carbs_g")
    private int targetCarbsG = 0;

    @Column(name = "target_fats_g")
    private int targetFatsG = 0;

    @Column(name = "suggested_foods", columnDefinition = "TEXT")
    private String suggestedFoods;

    @Column(name = "created_at", updatable = false, insertable = false,
            columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;
}
