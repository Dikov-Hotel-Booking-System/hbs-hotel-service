select exists(
    select 1
    from hotels
    where address = :address
) -- not null
