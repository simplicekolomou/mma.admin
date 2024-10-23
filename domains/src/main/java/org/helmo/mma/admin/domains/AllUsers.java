package org.helmo.mma.admin.domains;

import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.services.ICSVRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * This class load all users
 */
public class AllUsers {
    private final List<User> users;
    public AllUsers(ICSVRepository<User> repository){
        this.users = repository.load();
    }

    /**
     * This method return the number of rooms
     * @return : a number of rooms
     */
    public int usersNumbers(){
        return users.size();
    }
    public String getUserEmail(String matricule){
        for(User user:users){
            if(user.matricule().equals(matricule)){
                return user.email();
            }
        }
        return null;
    }

    public String getUserName(String matricule){
        for(User user:users){
            if(user.matricule().equals(matricule)){
                return user.name();
            }
        }
        return null;
    }

    public List<User> getUsers() {
        return new ArrayList<>(users);
    }
}
