insert into hotels (name, address)
values (:name, :address)
returning id,      -- not null
          name,    -- not null
          address  -- not null
