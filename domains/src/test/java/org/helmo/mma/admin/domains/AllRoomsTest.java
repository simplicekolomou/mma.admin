package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AllRoomsTest {
    @Mock
    private UserAndRoomDao<Room> repository;
    private AllRooms allRooms;
    @BeforeEach
    void setUp() {
        repository = mock(UserAndRoomDao.class);
    }

    @Test
    public void should_return_correct_rooms_number() {
        // Simuler le chargement de plusieurs salles
        Room room1 = new Room("R1", "Room 1", 10);
        Room room2 = new Room("R2", "Room 2", 20);
        when(repository.getAll()).thenReturn(Arrays.asList(room1, room2));

        allRooms = new AllRooms(repository);

        // Vérifier que les salles ont été chargées correctement
        assertEquals(2, allRooms.roomsNumbers());
        assertEquals(Arrays.asList(room1, room2), allRooms.getRooms());
    }

    @Test
    public void should_construct_empty_list_when_repository_is_null() {
        // Simuler un fichier vide
        when(repository.getAll()).thenReturn(Collections.emptyList());

        allRooms = new AllRooms(repository);

        // Vérifier que la liste des salles est vide
        assertEquals(0, allRooms.roomsNumbers());
        assertTrue(allRooms.getRooms().isEmpty());
    }
    @Test
    public void should_return_null_when_room_id_found() {
        // Simuler le chargement de plusieurs salles
        Room room1 = new Room("R1", "Room 1", 10);
        Room room2 = new Room("R2", "Room 2", 20);
        when(repository.getAll()).thenReturn(Arrays.asList(room1, room2));

        allRooms = new AllRooms(repository);

        // Vérifier que la recherche par ID retourne la salle correcte
        Room foundRoom = allRooms.getRoomById("R1");
        assertNotNull(foundRoom);
        assertEquals("Room 1", foundRoom.name());
    }

    @Test
    public void should_return_null_when_room_id_not_found() {
        // Simuler le chargement de plusieurs salles
        Room room1 = new Room("R1", "Room 1", 10);
        Room room2 = new Room("R2", "Room 2", 20);
        when(repository.getAll()).thenReturn(Arrays.asList(room1, room2));

        allRooms = new AllRooms(repository);

        // Vérifier que la recherche par ID ne trouve pas une salle non existante
        Room foundRoom = allRooms.getRoomById("R3");
        assertNull(foundRoom);
    }

    @Test
    public void should_return_room_when_room_name_found() {
        // Simuler le chargement de plusieurs salles
        Room room1 = new Room("R1", "Room 1", 10);
        Room room2 = new Room("R2", "Room 2", 20);
        when(repository.getAll()).thenReturn(Arrays.asList(room1, room2));

        allRooms = new AllRooms(repository);

        // Vérifier que la recherche par nom retourne la salle correcte
        Room foundRoom = allRooms.getRoomByName("Room 2");
        assertNotNull(foundRoom);
        assertEquals("R2", foundRoom.idRoom());
    }

    @Test
    public void should_return_null_when_room_name_not_found() {
        // Simuler le chargement de plusieurs salles
        Room room1 = new Room("R1", "Room 1", 10);
        Room room2 = new Room("R2", "Room 2", 20);
        when(repository.getAll()).thenReturn(Arrays.asList(room1, room2));

        allRooms = new AllRooms(repository);

        // Vérifier que la recherche par nom ne trouve pas une salle non existante
        Room foundRoom = allRooms.getRoomByName("Room 3");
        assertNull(foundRoom);
    }
}