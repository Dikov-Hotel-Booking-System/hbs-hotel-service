# 🚀 Hbs-hotel-service

> Отели и номера гостиничной системы

---

## 📌 Описание

Сервис хранит данные об отелях и номерах. `GET /api/hotels` возвращает страницу отелей.

---

## 📘 Документация по процессам

- ### [Endpoints](docs/endpoints/index.md)
- ### [OpenAPI](docs/openapi.yaml)
- ### [GitHub Flow](docs/github_flow.md)
- ### [База данных](docs/database/index.md)

---

## 🛠️ Стек технологий

- ☕ Java 21 (язык разработки)
- 🌱 Spring Boot 4.1.2 и Spring Web MVC (основа приложения)
- 🐘 PostgreSQL, JdbcClient и Liquibase (работа с базой данных и миграции)
- 🔐 Spring Security OAuth2 Resource Server (зависимости для работы с JWT)
- ✅ Bean Validation (валидация данных)
- 🔎 Spring Cloud 2025.1.4 и Eureka Discovery Client (регистрация сервисов)
- 🐘 Gradle 9.5.1 с Kotlin DSL (сборка)
- 🧪 JUnit Jupiter и Mockito (юнит-тесты)
- 🐳 Docker и GitHub Actions (сборка образа и CI)

---

## 🚀 Локальный запуск

1. Установить JDK 21, запустить PostgreSQL на порту `5432`, создать базу `hbs_hotel` и запустить [Eureka](https://github.com/Dikov-Hotel-Booking-System/hbs-eureka-server).
2. Создать `config/application.yaml` в корне проекта и подставить пароль из таблицы.

   | Параметр | Где взять |
   |----------|-----------|
   | `<db_password>` | Пароль пользователя `postgres` |

   ```yaml
   spring:
     datasource:
       password: "<db_password>"
   ```

3. Выполнить команду из корня проекта.

   ```powershell
   .\gradlew.bat generateLocalJwtPublicKey bootRun
   ```

---

## 📄 Генерация OpenAPI

```powershell
.\gradlew.bat generateOpenApiDocs
```

---

## 🔗 Полезные ссылки

| Ссылка | Примечание |
|--------|------------|
| [Репозиторий](https://github.com/Dikov-Hotel-Booking-System/hbs-hotel-service) | Исходный код сервиса |
| [GitHub Actions](https://github.com/Dikov-Hotel-Booking-System/hbs-hotel-service/actions) | Запуски CI |

---

## 🧪 Тестирование сервиса

```powershell
.\gradlew.bat test
```
