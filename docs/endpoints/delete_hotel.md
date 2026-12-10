# 🌐 Удаление отеля

> Администратор удаляет отель без номеров.

---

## 📘 OpenAPI

```openapi status=204 errors=HOTEL_NOT_FOUND,HOTEL_HAS_ROOMS
deleteHotel
```

---

## 🔁 Последовательность вызовов

```mermaid
sequenceDiagram
    actor Admin as Администратор
    participant API as HotelController
    participant Service as DeleteHotelService
    participant DB as PostgreSQL
    Admin ->> API: DELETE /api/hotels?id=…
    API ->> Service: deleteHotel(id)
    Service ->> DB: Заблокировать строку отеля
    DB -->> Service: Идентификатор отеля
    Service ->> DB: Удалить отель при отсутствии номеров
    DB -->> Service: Удалена одна строка
    Service -->> API: Успех
    API -->> Admin: 204 No Content
```

---

## 🧠 Алгоритм

1. Hotel Service проверяет JWT, роль `ADMIN` и положительный параметр `id`.
2. Репозиторий блокирует строку отеля до конца транзакции. Если отель отсутствует, сервис возвращает `404 Not Found` с кодом `1003`.

   ```sql
   select id -- not null
   from hotels
   where id = :id
   for update
   ```

3. Репозиторий удаляет отель при отсутствии номеров. Параллельное создание номера для этого отеля согласуется через блокировку его строки.

   ```sql
   delete from hotels
   where id = :id
     and not exists (
         select 1
         from rooms
         where hotel_id = :id
     )
   ```

4. При удалении отеля контроллер возвращает `204 No Content`. Если в отеле есть номера, сервис возвращает `409 Conflict` с кодом `1011`.
