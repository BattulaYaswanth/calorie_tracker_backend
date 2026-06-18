# Calorie Tracker Backend

A robust Spring Boot backend for a Calorie Tracking application, featuring AI-powered food detection, diet planning, and comprehensive user management.

## 🚀 Features

- **Authentication & Authorization**: Secure login and registration using JWT and OAuth2 (Google).
- **AI Food Detection**: Automatic food recognition and calorie estimation using Google Cloud Vision API.
- **AI Chatbot**: Intelligent dietary assistance powered by Spring AI and OpenAI.
- **Diet Planning**: Personalized diet plans and meal logging.
- **Email Services**: Integrated email notifications via Resend and Mailjet.
- **Storage**: Cloud storage integration with AWS S3 / Cloudflare R2.
- **Rate Limiting**: API protection using Bucket4j.
- **Database Migrations**: Reliable schema management with Flyway.
- **Infrastructure**: Ready-to-use Docker Compose and Kubernetes configurations.

## 🛠 Tech Stack

- **Framework**: Spring Boot 4.0.6
- **Language**: Java 21
- **Database**: MySQL (Relational), Redis (Caching)
- **Security**: Spring Security, JWT, OAuth2
- **AI/ML**: Spring AI (OpenAI), Google Cloud Vision
- **Migration**: Flyway
- **Cloud/Storage**: AWS SDK (S3/R2)
- **Email**: Resend, Mailjet
- **Containerization**: Docker, Kubernetes

## 📋 Prerequisites

- Java 21 or higher
- Maven 3.9+
- Docker & Docker Compose
- API Keys for:
    - OpenAI
    - Google Cloud Vision
    - Resend / Mailjet
    - Cloudflare R2 / AWS S3

## ⚙️ Local Setup

1. **Clone the repository**:
   ```bash
   git clone <repository-url>
   cd calorie_tracker_backend
   ```

2. **Spin up Infrastructure**:
   Use Docker Compose to start MySQL and Redis:
   ```bash
   docker-compose up -d
   ```

3. **Configure Environment Variables**:
   Create a `.env` file or set the following in your environment:
   - `SPRING_DATASOURCE_URL`: `SQL Server URL`
   - `SPRING_DATASOURCE_USERNAME`: `USERNAME`
   - `SPRING_DATASOURCE_PASSWORD`: `PASSWORD`
   - `SPRING_DATA_REDIS_HOST`: `HOST`
   - `SPRING_DATA_REDIS_PORT`: `PORT`
   - `SPRING_AI_OPENAI_API_KEY`: Your OpenAI API Key
   - `GOOGLE_CLOUD_VISION_CREDENTIALS`: Path to your Google Cloud JSON key

4. **Build and Run**:
   ```bash
   ./mvnw clean install
   ./mvnw spring-boot:run
   ```

## 📂 Project Structure

- `src/main/java/.../config`: Configuration for Security, CORS, Redis, R2, etc.
- `src/main/java/.../controller`: REST API Endpoints.
- `src/main/java/.../entity`: JPA Entities (User, CalorieLogs, DietPlan, etc.).
- `src/main/java/.../service`: Business logic and external service integrations.
- `src/main/resources/db/migration`: Flyway migration scripts.
- `k8s/`: Kubernetes deployment manifests.

## 🚢 Deployment

The project includes `k8s` manifests for deploying to a Kubernetes cluster, including ingress and service configurations.

## 📜 License

This project is licensed under the MIT License - see the LICENSE file for details.
