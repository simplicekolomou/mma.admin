package org.helmo.mma.admin.infrastructures;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.helmo.mma.admin.domains.User;
import org.helmo.mma.admin.domains.services.IUsersRepository;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class UsersRepository implements IUsersRepository {
    private static final Logger LOGGER = LogManager.getLogger();
    private String path;
    private List<User> users = new ArrayList<>();
    public UsersRepository(String filePath) throws InvalidPathException {
        if (filePath != null && !filePath.isEmpty() && !filePath.isBlank()){
            path = filePath;
        }else {
            LOGGER.warn("argument requis dir manquant ou incorrect");
            throw new InvalidPathException("argument requis dir manquant ou incorrect");
        }
    }
    @Override
    public void loadUsers() {
        try(BufferedReader reader = Files.newBufferedReader(Paths.get(path))) {
            reader.readLine();
            String line = reader.readLine();
            while (line  != null) {
                String[] valeurs = line.split(",");
                if (valeurs.length > 2) {
                    User user = new User(valeurs[0].trim(), valeurs[1].trim(), valeurs[2].trim());
                    users.add(user);
                }
                line = reader.readLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<User> getAllUsers() {
        return new ArrayList<>(users);
    }
}
