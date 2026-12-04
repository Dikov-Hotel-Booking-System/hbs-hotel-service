# 🌐 Добавление номера

> Добавляет номер в существующий отель и возвращает его идентификатор.

---

## 📘 OpenAPI

```openapi status=201 errors=HOTEL_NOT_FOUND,ROOM_NUMBER_ALREADY_EXISTS
createRoom
```

---

## 🔁 Последовательность вызовов

```mermaid
sequenceDiagram
    actor Admin as Администратор
    participant API as RoomController
    participant Service as CreateRoomService
    participant DB as PostgreSQL
    Admin ->> API: POST /api/rooms
    API ->> Service: createRoom(request)
    Service ->> DB: Найти и заблокировать строку отеля
    DB -->> Service: Отель найден
    Service ->> DB: Вставить номер
    DB -->> Service: Сохранённый номер
    Service -->> API: Идентификаторы номера и отеля, обозначение
    API -->> Admin: 201 Created
```

---

## 🧠 Алгоритм

1. Hotel Service проверяет JWT и роль `ADMIN`. Идентификатор отеля должен быть положительным, обозначение номера — содержать непробельный символ и быть не длиннее 50 символов.
2. Сервис проверяет существование отеля и блокирует его строку от удаления до конца транзакции. Для отсутствующего отеля возвращается `404 Not Found`.

   ```sql
   select exists(
       select 1
       from hotels
       where id = :hotel_id
       for key share
   ) -- not null
   ```

3. Сервис сохраняет номер. PostgreSQL устанавливает `available = true` и `times_booked = 0`. Если обозначение уже занято в этом отеле, PostgreSQL пропускает вставку и сервис возвращает `409 Conflict`.

   ```sql
   insert into rooms (hotel_id, number)
   values (:hotel_id, :number)
   on conflict on constraint uq_rooms_hotel_number do nothing
   returning id,       -- not null
             hotel_id, -- not null
             number    -- not null
   ```

4. Контроллер возвращает идентификаторы номера и отеля и обозначение со статусом `201 Created`.
