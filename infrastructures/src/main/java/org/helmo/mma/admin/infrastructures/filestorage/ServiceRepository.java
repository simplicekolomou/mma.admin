package org.helmo.mma.admin.infrastructures.filestorage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.entities.Service;
import org.helmo.mma.admin.domains.ports.ServiceDao;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * This class manages the services.
 */
public class ServiceRepository implements ServiceDao {
    private final String path;
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int EXPECTED_LENGTH = 2;

    /**
     * Constructor
     * @param filePath : the path of the file containing the services.
     * @throws InvalidPathException : if the path is incorrect.
     */
    public ServiceRepository(String filePath) throws InvalidPathException {
        if (filePath != null && !filePath.isEmpty() && !filePath.isBlank()){
            path = filePath;
        }else {
            LOGGER.warn("Chemin de fichier incorrect");
            throw new InvalidPathException("Chemin de fichier incorrect");
        }
    }

    /**
     * This method returns the service with the specified id.
     * @param id : the id of the service to be returned.
     * @return : the service with the specified id.
     */
    @Override
    public Service getService(int id) {
        return getAllServices().stream().filter(service -> service.idService() == id).findFirst().orElse(null);
    }

    /**
     * This method returns the list of all services.
     * @return : the list of all services.
     */
    @Override
    public List<Service> getAllServices() {
        List<Service> elements = new ArrayList<>();
        try(BufferedReader reader = Files.newBufferedReader(Paths.get(path))){
            reader.readLine();
            String line = reader.readLine();
            while (line  != null){
                elements.add(parseElement(line));
                line = reader.readLine();
            }
        } catch (IOException e) {
            LOGGER.warn("Erreur de la lecture du fichier {csv}" + e.getMessage());
            throw new RuntimeException("Erreur de lecture de fichier"+e.getMessage());
        }
        return elements;
    }

    private Service parseElement(String line) {
        String[] elements = line.split(",");
        if(elements.length == EXPECTED_LENGTH){
            return new Service(Integer.parseInt(elements[0]), elements[1]);
        }else {
            throw new ArrayIndexOutOfBoundsException("Le nombre de colonne n'est pas correct");
        }
    }
}
