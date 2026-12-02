# 🌐 Добавление отеля

> Сохраняет название и адрес отеля и возвращает созданную запись.

---

## 📘 OpenAPI

```openapi
createHotel
```

---

## 🔁 Последовательность вызовов

```mermaid
sequenceDiagram
    actor Admin as Администратор
    participant API as HotelController
    participant Service as CreateHotelService
    participant DB as PostgreSQL
    Admin ->> API: POST /api/hotels
    API ->> Service: createHotel(request)
    Service ->> DB: Вставить запись отеля
    DB -->> Service: Идентификатор, название и адрес
    Service -->> API: Созданный отель
    API -->> Admin: 200 OK
```

---

## 🧠 Алгоритм

1. Hotel Service проверяет JWT и роль `ADMIN`. Название и адрес обязательны. Каждое поле должно содержать хотя бы один непробельный символ и не превышать 255 символов.
2. Сервис передаёт поля в репозиторий. PostgreSQL назначает идентификатор и возвращает сохранённые данные.

   ```sql
   insert into hotels (name, address)
   values (:name, :address)
   returning id,      -- not null
             name,    -- not null
             address  -- not null
   ```

3. Маппер преобразует сохранённую запись в ответ. Контроллер возвращает отель со статусом `200`.
