package es.us.dp1.l3_04_24_25.pandemic.characters;

import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.character.MoveCityRequestDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.character.AbilityService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.CharacterService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.MoveCityRequestService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import io.qameta.allure.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureTestDatabase
@Epic("Game Management")
@Feature("Move City Request Service")
public class MoveCityRequestServiceTest {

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
    private MoveCityRequestService moveCityRequestService;

    @Autowired
    private AuthoritiesService authService;

    private Game game;

    @BeforeEach
    @Step("Setting up the game, users, cities, characters and abilities")
    void setUp() {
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

    private Character getTestCharacter() {
        return game.getCharacters().get(0);
    }

    private Character getSecondTestCharacter() {
        return game.getCharacters().get(1);
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should allow the player to create the request to move another player to any city after the event card 'Airlift' is used")
    void shouldCreateMoveCityRequest() {

        Character character = getTestCharacter();
        Character characterToMove = getSecondTestCharacter();
        City city = game.getCities().stream().filter(c -> !c.getCharacters().contains(characterToMove)).findFirst().orElseThrow();

        MoveCityRequestDTO dto = moveCityRequestService.createMoveCityRequest(character, characterToMove.getId(), city, game.getId());

        assertEquals(dto.getGameId(), game.getId());
        assertEquals(dto.getSenderId(), character.getId());
        assertEquals(dto.getReceiverId(), characterToMove.getId());
        assertEquals(dto.getCityId(), city.getId());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should retrieve the list of pending requests to move another player to any city after the event card 'Airlift' is used")
    void shouldRetrievePendingMoveCityRequests() {

        Character character = getTestCharacter();
        Character characterToMove = getSecondTestCharacter();
        City city = game.getCities().stream().filter(c -> !c.getCharacters().contains(characterToMove)).findFirst().orElseThrow();

        MoveCityRequestDTO dto = moveCityRequestService.createMoveCityRequest(character, characterToMove.getId(), city, game.getId());

        assertEquals(dto.getGameId(), game.getId());
        assertEquals(dto.getSenderId(), character.getId());
        assertEquals(dto.getReceiverId(), characterToMove.getId());
        assertEquals(dto.getCityId(), city.getId());

        List<MoveCityRequestDTO> pendingRequests = moveCityRequestService.getPendingMoveCityRequests(characterToMove.getId(), game.getId());

        assertEquals(1, pendingRequests.size());

    }
}
