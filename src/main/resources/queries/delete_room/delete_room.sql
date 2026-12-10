delete from rooms
where id = :id
  and not exists (
      select 1
      from room_reservations
      where room_id = :id
  )
