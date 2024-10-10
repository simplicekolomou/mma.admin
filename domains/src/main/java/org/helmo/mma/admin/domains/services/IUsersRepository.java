package org.helmo.mma.admin.domains.services;

import org.helmo.mma.admin.domains.Room;
import org.helmo.mma.admin.domains.User;

import java.util.List;

public interface IUsersRepository {
    public void loadUsers();
    public List<User> getAllUsers();
}
