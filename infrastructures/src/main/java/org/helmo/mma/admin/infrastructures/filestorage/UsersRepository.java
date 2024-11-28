package org.helmo.mma.admin.infrastructures.filestorage;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

/**
 * This class parses elements to the User type.
 */
public class UsersRepository extends CsvRepository<User> {
    /**
     * Constructor
     * @param filePath : the file path
     * @throws InvalidPathException : may throw the InvalidPathException exception if the
     * file path is incorrect or is null
     */
    public UsersRepository(String filePath) throws InvalidPathException {
        super(filePath);
    }

    /**
     * This method parses the element passed in parameter to a User.
     * @param line : the element to be parsed
     * @return : returns a user
     */
    @Override
    public User parseElement(String line) {
        User user;
        int expectedLength = 3;
        String[] fields = line.split(",");
        if (fields.length == expectedLength) {
            String matricule = fields[0].trim();
            String name = fields[1].trim();
            String email = fields[2].trim();
            user = new User(name, matricule, email);
        } else {
            throw new ArrayIndexOutOfBoundsException("Le nombre de colonne n'est pas correct");
        }
        return user;
    }

    @Override
    public User getById(String id) {
        return getAll().stream().filter(user -> user.matricule().equals(id)).findFirst().orElse(null);
    }
}
