package ru.mephi.hbs.hotel.repository;

public interface DeleteHotelRepository {

    boolean lockHotel(long id);

    boolean deleteHotel(long id);

}
