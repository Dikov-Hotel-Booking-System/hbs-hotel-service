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
