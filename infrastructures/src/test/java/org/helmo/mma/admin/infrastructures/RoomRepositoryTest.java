package org.helmo.mma.admin.infrastructures;

import org.helmo.mma.admin.domains.entities.Room;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
import org.helmo.mma.admin.infrastructures.filestorage.CsvRepository;
import org.helmo.mma.admin.infrastructures.filestorage.RoomRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RoomRepositoryTest {
    private CsvRepository<Room> repository;
    private List<Room> rooms;
    private final Path path = Paths.get("src/test/resources/rooms.csv");
    private final Path temporalPath = Paths.get("src/test/resources/temporalRooms.csv");
    @BeforeEach
    void setUp() throws InvalidPathException, IOException {
        Files.copy(path, temporalPath, StandardCopyOption.REPLACE_EXISTING);
        repository = new RoomRepository(temporalPath.toString());
        rooms = new ArrayList<>();
    }
    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(temporalPath);
    }

    @Test
    void sould_construct_roomRepository_whe_file_path_is_valide(){
        assertNotNull(repository);
    }

    @Test
    void should_throw_InvalidPathException_file_when_path_is_null(){
        assertThrows(InvalidPathException.class, ()->{
            new RoomRepository(null);
        });
    }
    @Test
    void should_throw_invalid_path_exception_when_path_is_empty() {
        assertThrows(InvalidPathException.class, () -> {
            new RoomRepository("");
        });
    }

    @Test
    void should_throw_invalid_path_exception_when_path_is_blank() {
        assertThrows(InvalidPathException.class, () -> {
            new RoomRepository("   ");
        });
    }

    @Test
    void shoul_load_room_from_valid_csvFile(){
        rooms = repository.getAll();
        assertNotNull(rooms);
        assertEquals(4, rooms.size());
        assertEquals("LC2", rooms.get(1).idRoom());
    }

    @Test
    void should_parse_a_line_to_room(){
        Room room = repository.parseElement("LC5,M202,50");
        assertEquals("LC5", room.idRoom());
        assertEquals("M202", room.name());
        assertEquals(50, room.capacity());
    }

    @Test
    void should_not_parse_invalid_line_to_room(){
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> {
            repository.parseElement("LC19,Mezza");
        });
    }

    @Test
    void should_parse_line_with_withesSpaces_to_room() {
        Room room = repository.parseElement(" LC6 ,  Nelson Mandela  , 10 ");
        assertEquals("LC6", room.idRoom());
        assertEquals("Nelson Mandela", room.name());
        assertEquals(10, room.capacity());
    }
}