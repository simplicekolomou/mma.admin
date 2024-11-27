package org.helmo.mma.admin.infrastructures.filestorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * This generic class manages the reading of user and room files.
 * @param <T> : Type to be defined during playback (User or Room).
 */
public abstract class CsvRepository<T> implements UserAndRoomDao<T> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String path;

    /**
     * Constructor
     * @param filePath : the file path
     * @throws InvalidPathException : may throw the InvalidPathException exception if the
     * file path is incorrect or is null
     */
    public CsvRepository(String filePath) throws InvalidPathException {
        if (filePath != null && !filePath.isEmpty() && !filePath.isBlank()){
            path = filePath;
        }else {
            LOGGER.warn("Chemin de fichier incorrect");
            throw new InvalidPathException("Chemin de fichier incorrect");
        }
    }

    /**
     * This method loads all the T elements in the file.
     * @return : returns a list of T. T will be defined according to the parameter.
     */
    @Override
    public List<T> getAll(){
        List<T> elements = new ArrayList<>();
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

    /*@Override
    public T getById(String id) {
        try(BufferedReader reader = Files.newBufferedReader(Paths.get(path))){
            reader.readLine();
            String line = reader.readLine();
            while (line  != null){
                T element = parseElement(line);
                if (element.toString().contains(id)){
                    return element;
                }
                line = reader.readLine();
            }
        } catch (IOException e) {
            LOGGER.warn("Erreur de la lecture du fichier {csv}" + e.getMessage());
            throw new RuntimeException("Erreur de lecture de fichier"+e.getMessage());
        }
        return null;
    }*/

    /**
     * This abstract method parses elements into the concrete type.
     * @param element : the element to be parsed
     * @return : returns the element with its concrete type.
     */
    public abstract T parseElement(String element);
}
