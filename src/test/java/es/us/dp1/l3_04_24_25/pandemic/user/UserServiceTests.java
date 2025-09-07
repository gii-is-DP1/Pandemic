package es.us.dp1.l3_04_24_25.pandemic.user;

import static org.junit.jupiter.api.Assertions.*;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Collection;

import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;

@SpringBootTest
@AutoConfigureTestDatabase
@Epic("User Management")
@Feature("User Service")
public class UserServiceTests {

	@Autowired
	private UserService userService;

	@Autowired
	private AuthoritiesService authService;
    @Test
    @Story("H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it")
    @Description("Should find the current user")
    @WithMockUser(username = "player1", password = "0wn3r")
    void shouldFindCurrentUser() {
        User user = this.userService.findCurrentUser();
        assertEquals("player1", user.getUsername());
    }

    @Test
    @Story("H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it")
    @Description("Should search users by name")
    @WithMockUser(username = "player1", password = "0wn3r")
    void shouldSearchUsersByName() {
        Collection<User> users = this.userService.searchUsersByName("player1", 1);
        assertEquals(2, users.size());
    }

    @Test
    @Story("H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it")
    @Description("Should not find the correct current user")
    @WithMockUser(username = "prueba")
    void shouldNotFindCorrectCurrentUser() {
        assertThrows(ResourceNotFoundException.class, () -> this.userService.findCurrentUser());
    }

    @Test
    @Story("H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it")
    @Description("Should not find authenticated user")
    void shouldNotFindAuthenticated() {
        assertThrows(ResourceNotFoundException.class, () -> this.userService.findCurrentUser());
    }

    @Test
    @Story("H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it")
    @Description("Should find user by username")
    void shouldFindUsersByUsername() {
        User user = this.userService.findUser("player1");
        assertEquals("player1", user.getUsername());
    }

    @Test
    @Story("H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it")
    @Description("Should not find user by incorrect username")
    void shouldNotFindUserByIncorrectUsername() {
        assertThrows(ResourceNotFoundException.class, () -> this.userService.findUser("usernotexists"));
    }

    @Test
    @Story("H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it")
    @Description("Should find a single user by ID")
    void shouldFindSingleUser() {
        User user = this.userService.findUserNotDTO(2);
        assertEquals("player1", user.getUsername());
    }

    @Test
    @Story("H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it")
    @Description("Should not find a single user with bad ID")
    void shouldNotFindSingleUserWithBadID() {
        assertThrows(ResourceNotFoundException.class, () -> this.userService.findUser(100));
    }

    @Test
    @Story("H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it")
    @Description("Should check if user exists by username")
    void shouldExistUser() {
        assertEquals(true, this.userService.existsUser("player1"));
    }

    @Test
    @Story("H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it")
    @Description("Should check if user does not exist by username")
    void shouldNotExistUser() {
        assertEquals(false, this.userService.existsUser("player10000"));
    }

    @Test
    @Transactional
    @Story("H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it")
    @Description("Should update user information")
    void shouldUpdateUser() {
        int idToUpdate = 1;
        String newName = "123456789";
        final User user = this.userService.findUserNotDTO(idToUpdate);
        User toUpdate = new User();
        toUpdate.setUsername(newName);
        toUpdate.setPassword("password");
        toUpdate.setAuthority(authService.findByAuthority("ADMIN"));

        Principal principal = new Principal() {
            @Override
            public String getName() {
                return user.getUsername();
            }
        };
        userService.updateUser(toUpdate, idToUpdate, principal);
        assertEquals(newName, user.getUsername());
    }

    @Test
    @Transactional
    @Story("H26, as an admin I want the system to find users and let them and me see their profile and update it or delete it")
    @Description("Should insert a new user")
    void shouldInsertUser() {
        int count = this.userService.findAll(0, 20).toList().size();

        User user = new User();
        user.setUsername("Sam");
        user.setPassword("password");
        user.setAuthority(authService.findByAuthority("ADMIN"));
        user.setAchievements(new ArrayList<>());
        this.userService.saveUser(user);
        assertNotEquals(0, user.getId().longValue());
        assertNotNull(user.getId());

        int finalCount = this.userService.findAll(0, 20).toList().size();
        assertEquals(count + 1, finalCount);
    }
}
