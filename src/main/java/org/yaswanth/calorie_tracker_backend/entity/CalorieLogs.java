package org.yaswanth.calorie_tracker_backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.yaswanth.calorie_tracker_backend.dtos.FoodAnalysis;

import java.time.LocalDateTime;

@Entity
@Table(name = "calorie_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalorieLogs {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long logId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "name", length = 255, nullable = false)
    private String name;

    @Column(name = "description", length = 1048, nullable = false)
    private String description;

    @Column(name = "image_url", length = 512)
    private String imageUrl;

    @Column(name = "user_input_quantity", length = 255)
    private String userInputQuantity;

    // Direct mapping to MySQL JSON type via Hibernate 6 native support
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "llm_food_analysis", nullable = false, columnDefinition = "json")
    private FoodAnalysis llmFoodAnalysis; // Or replace String with a POJO like LlmAnalysisDto

    // Database-calculated generated column
    @Column(name = "estimated_calories", insertable = false, updatable = false)
    private Integer estimatedCalories;

    @Column(name = "logged_at", nullable = false, updatable = false, insertable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime loggedAt;
}