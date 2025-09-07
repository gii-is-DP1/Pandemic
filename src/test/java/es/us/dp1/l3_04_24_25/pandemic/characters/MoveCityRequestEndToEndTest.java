package es.us.dp1.l3_04_24_25.pandemic.characters;

import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CityCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EventCard;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.character.MoveCityRequestDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.services.cards.CardService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.CharacterService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.MoveCityRequestService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityService;
import es.us.dp1.l3_04_24_25.pandemic.services.game.GameService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import es.us.dp1.l3_04_24_25.pandemic.services.virus.VirusService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.TurnStage;
import io.qameta.allure.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Epic("Game Management")
@Feature("MoveCityRequest End-to-End Tests")
public class MoveCityRequestEndToEndTest {

    @Autowired
    private UserService userService;

    @Autowired
    private GameService gameService;

    @Autowired
    private AuthoritiesService authService;

    @Autowired
    private CityService cityService;

    @Autowired
    private CharacterService characterService;

    @Autowired
    private MoveCityRequestService moveCityRequestService;

    @Autowired
    private VirusService virusService;

    @Autowired
    private CardService cardService;

    @Autowired
    private MockMvc mockMvc;

    private Game game;

    @BeforeEach
    @Step("Set up game and initialize cities, characters, and abilities")
    void setUp() {
        // Crear un juego nuevo
        game = new Game();
        game.setName("Test Game");
        game.setDifficulty(Difficulty.BEGINNER);
        game.setIsPrivate(false);
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        game.setActionsLeft(4);
        game.setMatch(new ArrayList<>());
        game.setCharacterIndicator(0);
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
        game.setStatus(StatusGame.IN_PROGRESS);
        gameService.save(game);

        // Inicializar ciudades y grafo del juego
        cityService.initializeGameCities(game);
        cityService.initializeGameCitiesGraph(game);
        virusService.initializeViruses(game);

        // Inicializar personajes y asociarlos a ciudades
        characterService.initializeCharacters(game);
        game.getCharactersOrder().addAll(game.getCharacters().stream().map(Character::getName).toList());
        gameService.save(game);
        //Añadir cartas a jugador
        cardService.initializeCards(game);
    }

    // Helper methods to retrieve test data
    private Character getTestCharacter() {
        Character character = game.getCharacters().get(0);
        character.getCards().forEach(card->{
            if(card instanceof CityCard && ((CityCard) card).getName().equals("Calgary")){
                card.setCharacter(null);
            }
        });
        List<CityCard> cards =character.getCards().stream().filter(card -> card instanceof CityCard).map(CityCard.class::cast).filter(card-> !Objects.equals(card.getName(), "Calgary")).toList();
        character.setCards(new ArrayList<>(cards));
        return character;
    }

    private Character getSecondTestCharacter() {
        return game.getCharacters().get(1);
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should allow the player to accept a request to move a him to a city after the event card 'Airlift' is used")
    void shouldAcceptRequestMovePlayerToAnyCityEventCard() throws Exception {

        Character character = getTestCharacter();
        Integer characterId = getTestCharacter().getId();
        Character characterToMove = getSecondTestCharacter();
        Integer gameId = game.getId();

        Game game = character.getGame();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard airliftCard = new EventCard();
        airliftCard.setName("Airlift");
        airliftCard.setDescription("Move 1 pawn to any city.");
        airliftCard.setBack("EventBackImage");
        airliftCard.setImage("AirliftImage");
        airliftCard.setGame(game);
        airliftCard.setDiscarded(false);
        cardService.save(airliftCard);

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        // Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(gameId))
                .param("cardId", String.valueOf(airliftCard.getId()))
                .param("characterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_player_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona el jugador que desea mover de ciudad.")));

        // Post to mock the selection of the player to move
        mockMvc.perform(post("/api/v1/action/movement/selectCharacter")
                .param("gameId", String.valueOf(gameId))
                .param("characterId", String.valueOf(characterId))
                .param("selectedCharacterId", String.valueOf(characterToMove.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_city_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona la ciudad de destino para el personaje.")));

        City city = game.getCities().stream().filter(c -> !c.getName().equals(characterToMove.getActualCity().getName())).findFirst().orElseThrow();

        MoveCityRequestDTO dto = moveCityRequestService.createMoveCityRequest(character, characterToMove.getId(), city, gameId);

        mockMvc.perform(post("/api/v1/movementRequests/"+dto.getId()+"/accept")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("character_moved")))
            .andExpect(jsonPath("$.message", is("Personaje movido con éxito a "+ city.getName()+".")));

        assertTrue(airliftCard.getDiscarded());
        assertNull(character.getEventCardSelected());
        assertNull(character.getIdPlayerSelected());
        assertFalse(character.getAwaitingCitySelection());
        assertEquals(characterToMove.getActualCity().getName(), city.getName());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should allow the player to reject a request to move a him to a city after the event card 'Airlift' is used")
    void shouldRejectRequestMovePlayerToAnyCityEventCard() throws Exception {

        Character character = getTestCharacter();
        Integer characterId = getTestCharacter().getId();
        Character characterToMove = getSecondTestCharacter();
        Integer gameId = game.getId();

        Game game = character.getGame();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard airliftCard = new EventCard();
        airliftCard.setName("Airlift");
        airliftCard.setDescription("Move 1 pawn to any city.");
        airliftCard.setBack("EventBackImage");
        airliftCard.setImage("AirliftImage");
        airliftCard.setGame(game);
        airliftCard.setDiscarded(false);
        cardService.save(airliftCard);

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        // Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(gameId))
                .param("cardId", String.valueOf(airliftCard.getId()))
                .param("characterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_player_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona el jugador que desea mover de ciudad.")));

        // Post to mock the selection of the player to move
        mockMvc.perform(post("/api/v1/action/movement/selectCharacter")
                .param("gameId", String.valueOf(gameId))
                .param("characterId", String.valueOf(characterId))
                .param("selectedCharacterId", String.valueOf(characterToMove.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_city_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona la ciudad de destino para el personaje.")));

        City city = game.getCities().stream().filter(c -> !c.getName().equals(characterToMove.getActualCity().getName())).findFirst().orElseThrow();

        MoveCityRequestDTO dto = moveCityRequestService.createMoveCityRequest(character, characterToMove.getId(), city, gameId);

        mockMvc.perform(post("/api/v1/movementRequests/"+dto.getId()+"/reject")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("move_request_cancelled")))
            .andExpect(jsonPath("$.message", is("Petición de movimiento rechazada con éxito.")));

        assertFalse(airliftCard.getDiscarded());
        assertNull(character.getEventCardSelected());
        assertNull(character.getIdPlayerSelected());
        assertFalse(character.getAwaitingCitySelection());
        assertNotEquals(characterToMove.getActualCity().getName(), city.getName());
    }
}
