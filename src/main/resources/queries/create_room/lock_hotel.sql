select exists(
    select 1
    from hotels
    where id = :hotel_id
    for key share
) -- not null
