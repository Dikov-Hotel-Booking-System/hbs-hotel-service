# 🌐 Освобождение резерва номера

> Booking Service освобождает номер на даты указанной брони.

---

## 📘 OpenAPI

```openapi status=204 errors=INVALID_STAY_DATES
releaseRoom
```

---

## 🔁 Последовательность вызовов

```mermaid
sequenceDiagram
    participant Booking as Booking Service
    participant API as RoomController
    participant Service as ReleaseRoomService
    participant DB as PostgreSQL
    Booking ->> API: POST /api/rooms/{id}/release
    API ->> Service: releaseRoom(id, request)
    Service ->> DB: Сохранить отметку об освобождении
    DB -->> Service: Запрос выполнен
    Service -->> API: Успех
    API -->> Booking: 204 No Content
```

---

## 🧠 Алгоритм

1. Booking Service обращается к Hotel Service напрямую и передаёт `Authorization: Basic <base64>`. Логин учётной записи — `hbs-booking-service`. При запуске вне локального стенда настройте HTTPS между сервисами. Gateway закрывает этот маршрут.
2. Hotel Service проверяет идентификаторы и даты. Если выезд приходится на день заезда или раньше, ответ содержит `400 Bad Request` и код `1012`.
3. Репозиторий выставляет `released = true` для нужной брони. Если подтверждение ещё не записало резерв, репозиторий сохраняет отметку об освобождении с датами из запроса. Отметка сохраняется по `booking_id` для проверки при позднем подтверждении.

   ```sql
   insert into room_reservations (booking_id, room_id, start_date, end_date, released)
   select :booking_id, -- not null
          room.id,     -- not null
          :start_date, -- not null
          :end_date,   -- not null
          true         -- not null
   from rooms room
   where room.id = :room_id
   for key share of room
   on conflict (booking_id) do update
   set released = true
   where room_reservations.room_id = excluded.room_id
     and not room_reservations.released;
   ```

4. Контроллер возвращает `204 No Content`. Повторный запрос, отсутствующий номер и бронь, привязанная к другому номеру, дают тот же ответ. Счётчик бронирований остаётся прежним.
