# 🚀 Hbs-hotel-service

> Отели и номера гостиничной системы

---

## 📌 Описание

Сервис хранит данные об отелях и номерах.

---

## 📘 Документация по процессам

- ### [Endpoints](docs/endpoints/index.md)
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

1. Установить JDK 21, запустить PostgreSQL и создать базу для отелей. Запустить [Eureka](https://github.com/Dikov-Hotel-Booking-System/hbs-eureka-server).
2. Создать `config/application.yaml` в корне проекта и подставить свои параметры подключения.

   | Параметр | Где взять |
   |----------|-----------|
   | `<db_url>` | JDBC-адрес базы PostgreSQL, например `jdbc:postgresql://localhost:5432/hbs_hotel` |
   | `<db_username>` | Имя пользователя PostgreSQL с доступом к базе |
   | `<db_password>` | Пароль этого пользователя PostgreSQL |
   | `<interservice_password>` | Случайный пароль, например 64 шестнадцатеричных символа. Указать тот же пароль в конфиге Booking Service |

   ```yaml
   spring:
     datasource:
       url: "<db_url>"
       username: "<db_username>"
       password: "<db_password>"
   hbs:
     interservice:
       password: "<interservice_password>"
   ```

3. Для проверки выданных JWT сохранить публичный ключ сервиса, который подписывает токены, в `config/jwt-public.pem`. Если файла ещё нет, команда запуска создаст локальный публичный ключ RSA.
4. Для запуска сервиса выполнить команду в PowerShell из корня `hbs-hotel-service`.

   ```powershell
   .\gradlew.bat generateLocalJwtPublicKey bootRun
   ```

---

## 📄 Генерация OpenAPI

После настройки PostgreSQL выполнить команду в PowerShell из корня `hbs-hotel-service`, чтобы обновить `docs/openapi.yaml`.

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

Чтобы запустить юнит-тесты, выполнить команду в PowerShell из корня `hbs-hotel-service`.

```powershell
.\gradlew.bat test
```
