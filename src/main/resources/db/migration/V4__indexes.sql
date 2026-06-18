CREATE INDEX idx_user_logged_at ON calorie_logs (user_id, logged_at);
CREATE INDEX idx_plan_day ON diet_plan_meals (plan_id, day_of_week);
CREATE INDEX idx_user_diet_active ON diet_plans (user_id, is_active);