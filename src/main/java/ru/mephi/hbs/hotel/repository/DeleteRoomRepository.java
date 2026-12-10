package ru.mephi.hbs.hotel.repository;

public interface DeleteRoomRepository {

    boolean lockRoom(long id);

    boolean deleteRoom(long id);

}
