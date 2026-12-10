select id,           -- not null
       hotel_id,     -- not null
       number,       -- not null
       times_booked  -- not null
from rooms
order by id
limit :limit
offset :offset
