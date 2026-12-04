# 🌐 Добавление отеля

> Сохраняет название и адрес отеля и возвращает созданную запись.

---

## 📘 OpenAPI

```openapi status=201 errors=HOTEL_ADDRESS_ALREADY_EXISTS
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
    alt Адрес свободен
        DB -->> Service: Идентификатор, название и адрес
        Service -->> API: Созданный отель
        API -->> Admin: 201 Created
    else Адрес занят
        DB -->> Service: Запись отсутствует
        Service -->> API: Ошибка 1001
        API -->> Admin: 409 Conflict
    end
```

---

## 🧠 Алгоритм

1. Hotel Service проверяет JWT и роль `ADMIN`. Название и адрес обязательны. Каждое поле должно содержать хотя бы один непробельный символ и не превышать 255 символов.
2. Сервис выполняет вставку. PostgreSQL проверяет уникальность переданного адреса и возвращает сохранённую запись. Если адрес уже занят, вставка пропускается.

   ```sql
   insert into hotels (name, address)
   values (:name, :address)
   on conflict on constraint uq_hotels_address do nothing
   returning id,      -- not null
             name,    -- not null
             address  -- not null
   ```

3. Если запись сохранена, маппер преобразует её в ответ и контроллер возвращает `201 Created`. При занятом адресе сервис возвращает `409 Conflict` с кодом ошибки `1001`.
