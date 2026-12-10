# 🌐 Рекомендованные номера

> Возвращает страницу свободных номеров, начиная с тех, которые бронировали реже.

---

## 📘 OpenAPI

```openapi status=200 errors=INVALID_STAY_DATES
getRecommendedRooms
```

---

## 🔁 Последовательность вызовов

```mermaid
sequenceDiagram
    actor User as Пользователь
    participant API as RoomController
    participant Service as GetRecommendedRoomsService
    participant DB as PostgreSQL
    User ->> API: GET /api/rooms/recommend
    API ->> Service: getRecommendedRooms(request)
    Service ->> DB: Выбрать страницу свободных номеров по числу бронирований
    DB -->> Service: Строки страницы
    Service ->> DB: Подсчитать свободные номера
    DB -->> Service: Общее число свободных номеров
    Service -->> API: Страница и данные пагинации
    API -->> User: 200 OK
```

---

## 🧠 Алгоритм

1. Hotel Service проверяет JWT, роль `USER`, даты и параметры страницы. Если дата выезда совпадает с датой заезда или предшествует ей, ответ содержит `400 Bad Request` и код `1012`.
2. Сервис подставляет `page = 0` и `size = 20` по умолчанию. Репозиторий передаёт `sort_by_times_booked = true` и отбирает доступные номера без пересекающихся активных резервов. Перед пагинацией PostgreSQL сортирует результат по возрастанию `times_booked`, а при равенстве — по идентификатору.

   ```sql
   select r.id,       -- not null
          r.hotel_id, -- not null
          r.number    -- not null
   from rooms r
   where r.available
     and not exists (
         select 1 -- not null
         from room_reservations rr
         where rr.room_id = r.id
           and not rr.released
           and rr.start_date < :end_date
           and rr.end_date > :start_date
     )
   order by case when :sort_by_times_booked then r.times_booked end,
            r.id
   limit :limit
   offset :offset
   ```

3. Репозиторий подсчитывает свободные номера по тем же условиям в той же транзакции.

   ```sql
   select count(*) -- not null
   from rooms r
   where r.available
     and not exists (
         select 1 -- not null
         from room_reservations rr
         where rr.room_id = r.id
           and not rr.released
           and rr.start_date < :end_date
           and rr.end_date > :start_date
     )
   ```

4. Сервис вычисляет число страниц, округляя вверх. Контроллер возвращает страницу со статусом `200 OK`.
