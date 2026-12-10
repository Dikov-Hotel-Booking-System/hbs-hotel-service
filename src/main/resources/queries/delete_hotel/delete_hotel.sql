delete from hotels
where id = :id
  and not exists (
      select 1
      from rooms
      where hotel_id = :id
  )
