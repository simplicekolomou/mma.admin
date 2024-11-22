package org.helmo.mma.admin.domains;
import org.helmo.mma.admin.domains.entities.User;
import org.helmo.mma.admin.domains.ports.UserAndRoomDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AllUsersTest {

    @Mock
    private UserAndRoomDao<User> repository;
    private AllUsers allUsers;
    private List<User> users;

    @BeforeEach
    void setUp() {
        repository = mock(UserAndRoomDao.class);
        users = Arrays.asList(
                new User("Jon Doe", "U001", "user1@example.com"),
                new User("Laurent Dupont", "U002", "user2@example.com")
        );
    }

    @Test
    void should_load_users_from_repository(){
        List<User> users = Arrays.asList(
                new User("Jon Doe", "U001", "user1@example.com"),
                new User("Laurent Dupont", "U002", "user2@example.com")
        );
        when(repository.getAll()).thenReturn(users);

        allUsers = new AllUsers(repository);

        assertEquals(2, allUsers.usersNumbers());
    }

    @Test
    void should_return_correct_users_numbers() {
        when(repository.getAll()).thenReturn(Collections.singletonList(new User("Jon Doe", "U001", "user1@example.com")));
        allUsers = new AllUsers(repository);

        assertEquals(1, allUsers.usersNumbers());
    }


    @Test
    void should_return_user_when_correct_email_given() {
        User user = new User("Jon Doe", "U001", "user1@example.com");
        when(repository.getAll()).thenReturn(Collections.singletonList(user));
        allUsers = new AllUsers(repository);

        String email = allUsers.getUserEmail("U001");

        assertEquals("user1@example.com", email);
    }
    @Test
    void should_return_null_when_user_email_not_found() {
        when(repository.getAll()).thenReturn(Collections.emptyList());
        allUsers = new AllUsers(repository);

        String email = allUsers.getUserEmail("U999");

        assertNull(email);
    }

    @Test
    void should_get_user_by_when_correct_users_number_given() {
        User expectedUser = new User("Jon Doe", "U001", "user1@example.com");
        when(repository.getAll()).thenReturn(Collections.singletonList(expectedUser));
        allUsers = new AllUsers(repository);

        User user = allUsers.getUserByMatricule("U001");

        assertNotNull(user);
        assertEquals(expectedUser, user);
    }

    @Test
    void should_return_null_when_user_not_found() {
        when(repository.getAll()).thenReturn(Collections.emptyList());
        allUsers = new AllUsers(repository);

        User user = allUsers.getUserByMatricule("U999");

        assertNull(user);
    }

    @Test
    void should_return_users_list() {
        when(repository.getAll()).thenReturn(users);
        allUsers = new AllUsers(repository);

        List<User> returnedUsers = allUsers.getUsers();

        assertEquals(users, returnedUsers);
        assertNotSame(users, returnedUsers);
    }

    @Test
    void should_return_null_when_users_number_not_found() {
        when(repository.getAll()).thenReturn(users);
        allUsers = new AllUsers(repository);

        User result = allUsers.getUserByMatricule("U999");

        assertNull(result);
    }

    @Test
    void should_return_null_when_users_email_not_found() {
        when(repository.getAll()).thenReturn(users);
        allUsers = new AllUsers(repository);

        String email = allUsers.getUserEmail("U999");

        assertNull(email);
    }
}