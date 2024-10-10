package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.Room;

import java.util.List;

public interface IRoomRepository {
    public void loadRooms();
    public List<Room> getAllRooms();
}
