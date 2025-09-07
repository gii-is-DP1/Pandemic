package es.us.dp1.l3_04_24_25.pandemic.characters;

import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.character.AbilityService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.CharacterService;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import io.qameta.allure.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureTestDatabase
@Epic("Game Management")
@Feature("Ability Service")
public class AbilityServiceTest {

    @Autowired
    private CharacterService characterService;

    @Autowired
    private AbilityService abilityService;

    @Autowired
    private CityService cityService;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private AuthoritiesService authService;

    private Game game;

    @BeforeEach
    @Step("Setting up the game, users, cities, characters and abilities")
    void setUp(){
        game = new Game();
        game.setName("Test Game");
        game.setDifficulty(Difficulty.BEGINNER);
        game.setIsPrivate(false);
        game.setStatus(StatusGame.LOBBY);
        game.setMatch(new ArrayList<>());
        User user1 = new User();
        user1.setUsername("Sam");
        user1.setPassword("password");
        Authorities auth = authService.findByAuthority("PLAYER");
        user1.setAuthority(auth);
        userService.saveUser(user1);
        game.getMatch().add(user1);
        User user2 = new User();
        user2.setUsername("Pepe");
        user2.setPassword("password");
        user2.setAuthority(auth);
        userService.saveUser(user2);
        game.getMatch().add(user2);
        gameRepository.save(game);

        // Initialize cities and graph for the game
        cityService.initializeGameCities(game);
        cityService.initializeGameCitiesGraph(game);
        // Initialize players
        characterService.initializeCharacters(game);
        // Initialize abilities
        abilityService.initializeAbilities(game);
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize abilities not null for each character")
    void shouldInitializeAbilities_NotNull() {
        List<Character> characters = game.getCharacters();
        assertNotNull(characters);
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize abilities not empty  for each character")
    void shouldInitializeAbilities_NotEmpty() {
        List<Character> characters = game.getCharacters();
        characters.forEach(character -> {
            assertNotNull(character.getAbilities());
            assertFalse(character.getAbilities().isEmpty());
        });
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize abilities not null  for each character in a second game")
    void shouldInitializeAbilities_WithGame2_NotNull() {
        Game game2 = createSecondGame();
        List<Character> characters2 = game2.getCharacters();
        assertNotNull(characters2);
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize abilities not empty for each character in a second game")
    void shouldInitializeAbilities_WithGame2_NotEmpty() {
        Game game2 = createSecondGame();
        List<Character> characters2 = game2.getCharacters();
        characters2.forEach(character -> {
            assertNotNull(character.getAbilities());
            assertFalse(character.getAbilities().isEmpty());
        });
    }
    @Step("Create a second game with two players")
    private Game createSecondGame() {
        Game game2 = new Game();
        game2.setName("Test Game 2");
        game2.setDifficulty(Difficulty.BEGINNER);
        game2.setIsPrivate(false);
        game2.setStatus(StatusGame.LOBBY);
        game2.setMatch(new ArrayList<>());
        User user3 = new User();
        user3.setUsername("Alice");
        user3.setPassword("password");
        Authorities auth = authService.findByAuthority("PLAYER");
        user3.setAuthority(auth);
        userService.saveUser(user3);
        game2.getMatch().add(user3);
        User user4 = new User();
        user4.setUsername("Bob");
        user4.setPassword("password");
        user4.setAuthority(auth);
        userService.saveUser(user4);
        game2.getMatch().add(user4);
        gameRepository.save(game2);

        // Initialize cities and graph for the game
        cityService.initializeGameCities(game2);
        cityService.initializeGameCitiesGraph(game2);
        // Initialize players
        characterService.initializeCharacters(game2);
        // Initialize abilities
        abilityService.initializeAbilities(game2);

        return game2;
    }
}
