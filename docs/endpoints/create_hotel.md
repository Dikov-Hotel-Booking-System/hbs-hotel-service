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
    Service ->> DB: Проверить адрес
    DB -->> Service: Адрес свободен
    Service ->> DB: Вставить запись отеля
    DB -->> Service: Идентификатор, название и адрес
    Service -->> API: Созданный отель
    API -->> Admin: 200 OK
```

---

## 🧠 Алгоритм

1. Hotel Service проверяет JWT и роль `ADMIN`. Название и адрес обязательны. Каждое поле должно содержать хотя бы один непробельный символ и не превышать 255 символов.
2. Сервис ищет отель с таким же адресом. Адрес сравнивается в том виде, в котором его передали. Если адрес уже занят, сервис возвращает `409` с кодом ошибки `1001`.

   ```sql
   select exists(
       select 1
       from hotels
       where address = :address
   ) -- not null
   ```

3. Сервис сохраняет отель. PostgreSQL назначает идентификатор и возвращает сохранённые данные. Если другой запрос успел занять адрес, вставка пропускается и сервис возвращает тот же `409`.

   ```sql
   insert into hotels (name, address)
   values (:name, :address)
   on conflict on constraint uq_hotels_address do nothing
   returning id,      -- not null
             name,    -- not null
             address  -- not null
   ```

4. Маппер преобразует сохранённую запись в ответ. Контроллер возвращает отель со статусом `200`.
