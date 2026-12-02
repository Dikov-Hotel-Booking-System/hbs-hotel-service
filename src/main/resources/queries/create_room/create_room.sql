insert into rooms (hotel_id, number)
values (:hotel_id, :number)
on conflict on constraint uq_rooms_hotel_number do nothing
returning id,       -- not null
          hotel_id, -- not null
          number    -- not null
