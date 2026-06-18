-- 1. Core Users Table (Stores identity and profile information)
CREATE TABLE IF NOT EXISTS users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       email VARCHAR(255) UNIQUE NOT NULL,
                       daily_calories_limit INT NOT NULL DEFAULT 1000,
                       verified BOOLEAN NOT NULL DEFAULT FALSE,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 2. Local Credentials Table (Only for email/password users)
CREATE TABLE IF NOT EXISTS user_credentials (
                                  user_id BIGINT PRIMARY KEY,
                                  password_hash VARCHAR(255) NOT NULL, -- Bcrypt / Argon2 hash
                                  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

# -- 3. Social Accounts Table (For OAuth providers like Google, GitHub)
# CREATE TABLE IF NOT EXISTS user_oauth_accounts (
#                                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
#                                      user_id BIGINT NOT NULL,
#                                      provider VARCHAR(50) NOT NULL,        -- 'google', 'github', etc.
#                                      provider_user_id VARCHAR(255) NOT NULL, -- The unique ID returned by Google/GitHub
#                                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
#                                      FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
#                                      UNIQUE KEY unique_provider_user (provider, provider_user_id) -- Prevents duplicate social links
# );