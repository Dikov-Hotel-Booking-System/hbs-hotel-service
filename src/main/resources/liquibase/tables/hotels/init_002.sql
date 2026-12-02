alter table hotels
    add constraint uq_hotels_address unique (address);
