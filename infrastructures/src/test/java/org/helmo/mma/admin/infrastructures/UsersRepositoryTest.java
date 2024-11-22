package org.helmo.mma.admin.infrastructures;

import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
import org.helmo.mma.admin.infrastructures.filestorage.CsvRepository;
import org.helmo.mma.admin.infrastructures.filestorage.UsersRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UsersRepositoryTest {
    private CsvRepository<User> repository;
    @Mock
    private List<User> users;
    private final Path path = Paths.get("src/test/resources/users.csv");
    private final Path temporalPath = Paths.get("src/test/resources/temporalUsers.csv");
    @BeforeEach
    void setUp() throws InvalidPathException, IOException {
        Files.copy(path, temporalPath, StandardCopyOption.REPLACE_EXISTING);
        repository = new UsersRepository(temporalPath.toString());
        users = new ArrayList<>();
    }
    @AfterEach
    void tearDown() throws IOException {
        Files.deleteIfExists(temporalPath);
    }

    @Test
    void sould_construct_userRepository_whe_file_path_is_valide(){
        assertNotNull(repository);
    }

    @Test
    void should_throw_InvalidPathException_file_when_path_is_null(){
        assertThrows(InvalidPathException.class, ()->{
            new UsersRepository(null);
        });
    }
    @Test
    void should_throw_invalid_path_exception_when_path_is_empty() {
        assertThrows(InvalidPathException.class, () -> {
            new UsersRepository("");
        });
    }

    @Test
    void should_throw_invalid_path_exception_when_path_is_blank() {
        assertThrows(InvalidPathException.class, () -> {
            new UsersRepository("   ");
        });
    }
    @Test
    void shoul_load_users_from_valid_csvFile(){
        users = repository.getAll();
        assertNotNull(users);
        assertEquals(10, users.size());
        assertEquals("Jean Dupont", users.get(0).name());
    }

    @Test
    void should_parse_a_line_to_user(){
        User user = repository.parseElement("P123456,John Doe,johndoe@example.com");
        assertEquals("P123456", user.matricule());
        assertEquals("John Doe", user.name());
        assertEquals("johndoe@example.com", user.email());
    }

    @Test
    void should_not_parse_invalid_line_to_user(){
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> {
            repository.parseElement("P123456,John Doe");
        });
    }

    @Test
    void should_parse_line_with_withesSpaces_to_user() {
        User user = repository.parseElement(" P123456 ,  John Doe  , johndoe@example.com ");
        assertEquals("P123456", user.matricule());
        assertEquals("John Doe", user.name());
        assertEquals("johndoe@example.com", user.email());
    }

}