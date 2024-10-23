package org.helmo.mma.admin.infrastructures;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.services.ICSVRepository;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public abstract class CsvRepository<T> implements ICSVRepository<T> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String path;

    public CsvRepository(String filePath) throws InvalidPathException {
        if (filePath != null && !filePath.isEmpty() && !filePath.isBlank()){
            path = filePath;
        }else {
            LOGGER.warn("Chemin de fichier incorrect");
            throw new InvalidPathException("Chemin de fichier incorrect");
        }
    }
    @Override
    public List<T> load(){
        List<T> elements = new ArrayList<>();
        try(BufferedReader reader = Files.newBufferedReader(Paths.get(path))){
            reader.readLine();
            String line = reader.readLine();
            while (line  != null){
                elements.add(parseElement(line));
                line = reader.readLine();
            }
        } catch (IOException e) {
            LOGGER.warn("Erreur de la lecture du fichier {csv}", e.getMessage());
        }
        return elements;
    }
    protected abstract T parseElement(String element);
}
