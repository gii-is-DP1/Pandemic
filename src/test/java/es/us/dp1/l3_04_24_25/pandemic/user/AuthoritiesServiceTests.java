package es.us.dp1.l3_04_24_25.pandemic.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collection;
import java.util.List;

import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import io.qameta.allure.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;


@SpringBootTest
@AutoConfigureTestDatabase
@Epic("Authorities Management")
@Feature("Authorities Service Tests")
class AuthoritiesServiceTests {

	@Autowired
	private AuthoritiesService authService;

    @Test
    @Story("H26, as an admin I want the game to find and manage the authorities")
    @Description("Should find all authorities")
    void shouldFindAllAuthorities() {
        List<Authorities> auths = (List<Authorities>) this.authService.findAll();
        assertEquals(2, auths.size());
    }

    @Test
    @Story("H26, as an admin I want the game to find and manage the authorities")
    @Description("Should find authorities by authority")
    void shouldFindAuthoritiesByAuthority() {
        Authorities auth = this.authService.findByAuthority("ADMIN");
        assertEquals("ADMIN", auth.getAuthority());
    }

    @Test
    @Story("H26, as an admin I want the game to find and manage the authorities")
    @Description("Should not find authorities by incorrect authority")
    void shouldNotFindAuthoritiesByIncorrectAuthority() {
        assertThrows(ResourceNotFoundException.class, () -> this.authService.findByAuthority("authnotexists"));
    }

    @Test
    @Transactional
    @Story("H26, as an admin I want the game to find and manage the authorities")
    @Description("Should insert authorities")
    void shouldInsertAuthorities() {
        int count = ((Collection<Authorities>) this.authService.findAll()).size();

        Authorities auth = new Authorities();
        auth.setAuthority("CLIENT");

        this.authService.saveAuthorities(auth);
        assertNotEquals(0, auth.getId().longValue());
        Assertions.assertNotNull(auth.getId());

        int finalCount = ((Collection<Authorities>) this.authService.findAll()).size();
        assertEquals(count + 1, finalCount);
    }

}
