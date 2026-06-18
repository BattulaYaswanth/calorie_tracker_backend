-- 3. Calorie Logs Table (With JSON parsing and Performance Index)
CREATE TABLE IF NOT EXISTS calorie_logs (
                                            log_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                            user_id BIGINT NOT NULL,
                                            image_url VARCHAR(512),
                                            user_input_quantity VARCHAR(255),
                                            llm_food_analysis JSON NOT NULL,
                                            -- Automatically extracts calories from the LLM payload
                                            estimated_calories INT GENERATED ALWAYS AS (
                                                   CAST(JSON_UNQUOTE(JSON_EXTRACT(llm_food_analysis, '$.estimated_calories')) AS SIGNED)
                                            ) STORED,

                                            logged_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                            FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
                                            );
