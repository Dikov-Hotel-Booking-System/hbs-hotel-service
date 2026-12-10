# 🌐 Статистика загруженности номеров

> Администратор получает число бронирований каждого номера.

---

## 📘 OpenAPI

```openapi
getRoomStatistics
```

---

## 🔁 Последовательность вызовов

```mermaid
sequenceDiagram
    actor Admin as Администратор
    participant API as RoomController
    participant Service as GetRoomStatisticsService
    participant DB as PostgreSQL
    Admin ->> API: GET /api/rooms/statistics
    API ->> Service: getRoomStatistics(request)
    Service ->> DB: Получить страницу номеров со счётчиками
    DB -->> Service: Строки страницы
    Service ->> DB: Подсчитать номера
    DB -->> Service: Общее число номеров
    Service -->> API: Статистика и данные пагинации
    API -->> Admin: 200 OK
```

---

## 🧠 Алгоритм

1. Hotel Service проверяет JWT и роль `ADMIN`. Сервис использует `page = 0` и `size = 20` по умолчанию, затем вычисляет `limit = size` и `offset = page * size`.
2. Репозиторий выбирает номера по возрастанию идентификатора. В ответ входят счётчики `times_booked` всех номеров, в том числе недоступных для бронирования.

   ```sql
   select id,           -- not null
          hotel_id,     -- not null
          number,       -- not null
          times_booked  -- not null
   from rooms
   order by id
   limit :limit
   offset :offset
   ```

3. Репозиторий подсчитывает номера в той же транзакции.

   ```sql
   select count(*) -- not null
   from rooms
   ```

4. Сервис делит общее число номеров на размер страницы и округляет результат вверх. Контроллер возвращает страницу со статусом `200 OK`.
