insert into hotels (name, address)
values (:name, :address)
on conflict on constraint uq_hotels_address do nothing
returning id,      -- not null
          name,    -- not null
          address  -- not null
