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
