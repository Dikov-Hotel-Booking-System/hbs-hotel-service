# 🌐 Получение списка отелей

> Возвращает страницу отелей в порядке возрастания идентификатора.

---

## 📘 OpenAPI

```openapi
getHotels
```

[Спецификация OpenAPI](../openapi.yaml)

---

## 🔁 Последовательность вызовов

```mermaid
sequenceDiagram
    actor User as Пользователь
    participant API as HotelController
    participant Service as GetHotelsService
    participant DB as PostgreSQL
    User ->> API: GET /api/hotels
    API ->> Service: getHotels(params)
    Service ->> DB: Получить страницу отелей
    DB -->> Service: Строки страницы
    Service ->> DB: Подсчитать отели
    DB -->> Service: Общее число отелей
    Service -->> API: Страница и данные пагинации
    API -->> User: 200 OK
```

---

## 🧠 Алгоритм

1. Сервис берёт `page` и `size` из запроса или использует значения по умолчанию. Для SQL рассчитывает `limit = size` и `offset = page * size`.
2. Репозиторий [выбирает страницу отелей](../../src/main/resources/queries/get_hotels/get_hotels.sql).

   ```sql
   select id,  -- not null
       name,   -- not null
       address -- not null
   from hotels
   order by id
   limit :limit
   offset :offset
   ```

3. Маппер преобразует строки в элементы ответа.
4. Репозиторий [подсчитывает отели](../../src/main/resources/queries/get_hotels/count_hotels.sql) в той же транзакции.

   ```sql
   select count(*) -- not null
   from hotels
   ```

5. Сервис вычисляет число страниц, округляя результат деления общего числа отелей на `size` вверх. Контроллер возвращает страницу и данные пагинации со статусом `200`.
