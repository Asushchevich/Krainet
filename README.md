# Auth + Notification — Krainet Trainee (Java, Spring Boot)

## Что внутри
- `auth` — сервис авторизации и CRUD пользователей, JWT, Flyway (Postgres), WebClient для уведомлений.
- `notification` — сервис отправки писем через SMTP (тестируется через MailHog).

## Требования
- Docker & Docker Compose
- Java 17, Maven (для локальной сборки, но можно запускать через Docker без сборки)

## Настройка и запуск

### Локальная сборка (опционально)
Собрать jar'ы (если не используете Docker images):
mvn -f auth clean package -DskipTests
mvn -f notification clean package -DskipTests
java -jar auth/target/auth-0.0.1-SNAPSHOT.jar
java -jar notification/target/notification-0.0.1-SNAPSHOT.jar

### Переменные окружения (опционально)
Можно создать `.env` или использовать системные переменные:
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/authdb
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=postgres
JWT_SECRET=your-secret
NOTIFICATION_URL=http://localhost:8081/api/notify/send
SPRING_MAIL_HOST=localhost
SPRING_MAIL_PORT=1025

### Запуск через Docker Compose
docker-compose up -d

Сервисы, которые поднимет Docker Compose:
- PostgreSQL с базой `authdb`
- `auth` (порт 8080)
- `notification` (порт 8081)
- MailHog (SMTP 1025, Web UI 8025)

> Если порт 8025 занят, в `docker-compose.yml` можно изменить его на 8026.

### MailHog Web UI
Просмотр отправленных писем: http://localhost:8025
SMTP для Notification сервиса: localhost:1025

## Тестовые пользователи (Postgres)
Username: admin | Password: adminpass | Role: ROLE_ADMIN
Username: john | Password: userpass | Role: ROLE_USER

Пароли зашифрованы Bcrypt.

## API и тестирование (Postman)
Auth:
- POST /api/auth/register — регистрация пользователя
- POST /api/auth/login — логин → получение JWT
- GET /api/users/{username} — получить данные пользователя (требуется токен)
- PUT /api/users/{username} — обновление пользователя
- DELETE /api/users/{username} — удаление пользователя (только ADMIN)

Notification:
- POST /api/notify/send — отправка письма о действиях с пользователями (требуется JWT)

JWT авторизация:
Добавлять заголовок в защищённых эндпоинтах:
Authorization: Bearer <token>

Пример запроса в Postman для Notification:
POST http://localhost:8081/api/notify/send
Content-Type: application/json
Authorization: Bearer <token>

{
"type": "CREATED",
"username": "john",
"password": "userpass",
"email": "john@example.com",
"admins": ["admin@example.com"]
}

## Flyway
Миграции БД находятся в auth/src/main/resources/db/migration
При старте приложения Flyway создаст таблицы и вставит тестовые данные.

## Логирование
SLF4J + Logback
Настройка уровней логирования в application.yml

## Примечания
Архитектура сервисов: контроллеры → сервисы → репозитории (разделение слоёв)
JWT + роли (USER, ADMIN) обеспечивают авторизацию и разграничение доступа
Все сервисы разрабатываются с соблюдением принципов SOLID
