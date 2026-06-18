ALTER TABLE calorie_logs ADD COLUMN name VARCHAR(255);
ALTER TABLE calorie_logs ADD COLUMN description VARCHAR(1048);

-- 1. Diet Plans Table
-- Holds the overarching plan details assigned to a user
CREATE TABLE IF NOT EXISTS diet_plans (
                                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                          user_id BIGINT NOT NULL,
                                          plan_name VARCHAR(150) NOT NULL,            -- e.g., "High Protein Cutting Phase"
    description TEXT,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,    -- To easily toggle plans
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
    );

-- Index to quickly find a user's active diet plan


-- 2. Diet Plan Meals Table
-- Defines the scheduled meals/targets for days of the week within that plan
CREATE TABLE IF NOT EXISTS diet_plan_meals (
                                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                               plan_id BIGINT NOT NULL,
                                               day_of_week ENUM('Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday') NOT NULL,
    meal_type ENUM('Breakfast', 'Morning_Snack', 'Lunch', 'Afternoon_Snack', 'Dinner', 'Pre_Workout', 'Post_Workout') NOT NULL,
    target_calories INT NOT NULL DEFAULT 0,
    target_protein_g INT DEFAULT 0,
    target_carbs_g INT DEFAULT 0,
    target_fats_g INT DEFAULT 0,
    suggested_foods TEXT,                       -- Text guidance or meal description
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (plan_id) REFERENCES diet_plans(id) ON DELETE CASCADE
    );

-- Index for fetching a full day's meal plan efficiently
