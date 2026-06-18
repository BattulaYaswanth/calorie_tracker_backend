package org.yaswanth.calorie_tracker_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.yaswanth.calorie_tracker_backend.entity.User;

public interface UserRepository extends JpaRepository<User,Long> {
    User findByEmail(String email);
}
