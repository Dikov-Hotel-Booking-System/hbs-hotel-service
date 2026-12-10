# 🌐 Удаление номера

> Администратор удаляет номер, у которого нет связанных резервов.

---

## 📘 OpenAPI

```openapi status=204 errors=ROOM_NOT_FOUND,ROOM_HAS_RESERVATIONS
deleteRoom
```

---

## 🔁 Последовательность вызовов

```mermaid
sequenceDiagram
    actor Admin as Администратор
    participant API as RoomController
    participant Service as DeleteRoomService
    participant DB as PostgreSQL
    Admin ->> API: DELETE /api/rooms?id=…
    API ->> Service: deleteRoom(id)
    Service ->> DB: Заблокировать строку номера
    DB -->> Service: Идентификатор номера
    Service ->> DB: Удалить номер при отсутствии резервов
    DB -->> Service: Удалена одна строка
    Service -->> API: Успех
    API -->> Admin: 204 No Content
```

---

## 🧠 Алгоритм

1. Hotel Service проверяет JWT, роль `ADMIN` и положительный параметр `id`.
2. Репозиторий блокирует строку номера до конца транзакции. Если номер отсутствует, сервис возвращает `404 Not Found` с кодом `1009`.

   ```sql
   select id -- not null
   from rooms
   where id = :id
   for update
   ```

3. Репозиторий удаляет номер при отсутствии резервов. Внешний ключ `fk_room_reservations_rooms` связывает резервы с номером. Вставка нового резерва ждёт снятия блокировки строки номера.

   ```sql
   delete from rooms
   where id = :id
     and not exists (
         select 1
         from room_reservations
         where room_id = :id
     )
   ```

4. При удалении номера контроллер возвращает `204 No Content`. Если у номера есть активные или освобождённые резервы, сервис возвращает `409 Conflict` с кодом `1010`.
