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
