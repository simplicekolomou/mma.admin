package org.helmo.mma.admin.domains.entities;

/**
 * This class manages rooms
 */
public record Room(String idRoom, String name, int capacity) {
    @Override
    public String toString() {
        return "Room{" +
                "id='" + idRoom + '\'' +
                ", name='" + name + '\'' +
                ", capacity=" + capacity +
                '}';
    }
}
