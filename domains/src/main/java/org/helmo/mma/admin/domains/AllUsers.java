package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.services.ICSVRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * This class loads all users.
 * It allows this list to be accessed by other objects in the application.
 */
public class AllUsers {
    private final List<User> users;

    /**
     * Constructor
     * @param repository : user repository. It loads all the users in the csv file.
     */
    public AllUsers(ICSVRepository<User> repository){
        this.users = repository.load();
    }

    /**
     * This method returns the number of users in the file.
     * @return : an integer that represent the number of users
     */
    public int usersNumbers(){
        return users.size();
    }

    /**
     * This method returns the user's email.
     * @param matricule : the user's number searched
     * @return : returns user's email if found, null otherwise.
     */
    public String getUserEmail(String matricule){
        for(User user:users){
            if(user.matricule().equals(matricule)){
                return user.email();
            }
        }
        return null;
    }

    /**
     * This method searches for an user by user number
     * @param matricule : the user's number searched
     * @return : returns the user if an user with user's number {matricule} is found in the file, null otherwise.
     */
    public User getUserByMatricule(String matricule){
        for(User user:users){
            if(user.matricule().equals(matricule)){
                return user;
            }
        }
        return null;
    }

    /**
     * @return : the list of users
     */
    public List<User> getUsers() {
        return new ArrayList<>(users);
    }
}
