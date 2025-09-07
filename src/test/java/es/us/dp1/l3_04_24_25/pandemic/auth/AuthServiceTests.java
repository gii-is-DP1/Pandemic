package es.us.dp1.l3_04_24_25.pandemic.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Collection;
import java.util.List;

import es.us.dp1.l3_04_24_25.pandemic.model.user.UserDTO;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import es.us.dp1.l3_04_24_25.pandemic.auth.payload.request.SignupRequest;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;

@SpringBootTest
@Epic("Authorities Management")
@Feature("Auth Service Tests")
public class AuthServiceTests {

	@Autowired
	protected AuthService authService;
	@Autowired
	protected UserService userService;
	@Autowired
	protected AuthoritiesService authoritiesService;

	@Test
	@Transactional
    @Story("H01, as a new user I want to create an account")
    @Description("Should create a new user with admin capabilities")
	public void shouldCreateAdminUser() {
		SignupRequest request = createRequest("ADMIN", "admin2");
		int userFirstCount = this.userService.findAll(0,20).toList().size();
		this.authService.createUser(request);

		int userLastCount = this.userService.findAll(0,20).toList().size();
		assertEquals(userFirstCount + 1, userLastCount);
	}



	@Test
	@Transactional
    @Story("H01, as a new user I want to create an account")
    @Description("Should create a new user with admin capabilities")
    public void shouldCreatePlayerUser() {
		SignupRequest request = createRequest("PLAYER", "playertest");
		int userFirstCount = this.userService.findAll(0,20).toList().size();
		//int playerFirstCount = ((Collection<Player>) this.playerService.findAll()).size();
		this.authService.createUser(request);
		int userLastCount =  this.userService.findAll(0,20).toList().size();
		//int playerLastCount = ((Collection<Player>) this.playerService.findAll()).size();
		assertEquals(userFirstCount + 1, userLastCount);
		//assertEquals(playFirstCount + 1, playerLastCount);
	}

	private SignupRequest createRequest(String auth, String username) {
		SignupRequest request = new SignupRequest();
		request.setAddress("prueba");
		request.setAuthority(auth);
		request.setCity("prueba");
		request.setPassword("prueba");
		request.setTelephone("123123123");
		request.setUsername(username);

		if(auth == "PLAYER") {
			User playerUser = new User();
			playerUser.setUsername("clinicOwnerTest");
			playerUser.setPassword("clinicOwnerTest");
			playerUser.setAuthority(authoritiesService.findByAuthority("PLAYER"));
            playerUser.setAchievements(List.of());
			userService.saveUser(playerUser);
		}

		return request;
	}

}
