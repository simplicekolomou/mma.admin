package org.helmo.mma.admin.infrastructures.filestorage;

import org.helmo.mma.admin.domains.entities.Service;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServiceRepositoryTest {
    private ServiceRepository serviceRepository;
    private final Path path = Paths.get("src/test/resources/services.csv");
    private final Path temp = Paths.get("src/test/resources/temp.csv");


    @BeforeEach
    void setUp() throws IOException, InvalidPathException {
        Files.copy(Paths.get(path.toUri()), Paths.get(temp.toUri()), StandardCopyOption.REPLACE_EXISTING);
        serviceRepository = new ServiceRepository(temp.toString());

    }

    @AfterEach
    void tearDown() {
        try {
            Files.delete(Paths.get(temp.toString()));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Test
    void should_throw_invalid_path_exception_when_path_is_null() {
        assertThrows(InvalidPathException.class, () -> new ServiceRepository(null));
    }

    @Test
    void should_throw_invalid_path_exception_when_path_is_empty() {
        assertThrows(InvalidPathException.class, () -> new ServiceRepository(""));
    }

    @Test
    void should_throw_invalid_path_exception_when_path_is_blank() {
        assertThrows(InvalidPathException.class, () -> new ServiceRepository(" "));
    }

    @Test
    void should_return_service_when_getService() {
        assertNotNull(serviceRepository.getService(1));
        assertEquals(1, serviceRepository.getService(1).idService());
    }

    @Test
    void should_return_null_when_getService() {
        assertNull(serviceRepository.getService(100));
    }

    @Test
    void should_return_all_service() {
        List<Service> services = serviceRepository.getAllServices();
        assertNotNull(services);
        assertEquals(4, services.size());
        assertEquals(services.get(0).description(), "Cafe et boissons");
    }

}