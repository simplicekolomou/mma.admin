package org.helmo.mma.admin.infrastructures;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.infrastructures.exceptions.InvalidPathException;

public class UsersRepository extends CsvRepository<User> {
    public UsersRepository(String filePath) throws InvalidPathException {
        super(filePath);
    }

    @Override
    protected User parseElement(String line) {
        String[] fields = line.split(",");
        String matricule = fields[0].trim();
        String name = fields[1].trim();
        String email = fields[2].trim();
        User user = new User(name, matricule, email);
        return user;
    }
}
