package es.us.dp1.l3_04_24_25.pandemic.characters;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.BadRequestException;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CityCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EventCard;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.Virus;
import es.us.dp1.l3_04_24_25.pandemic.repositories.character.CharacterRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.virus.VirusRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.character.ActionService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.CharacterService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityService;
import es.us.dp1.l3_04_24_25.pandemic.services.game.GameService;
import es.us.dp1.l3_04_24_25.pandemic.services.virus.VirusService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.TurnStage;
import io.qameta.allure.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureTestDatabase
@Epic("Game Management")
@Feature("Character Service")
public class CharacterServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthoritiesService authService;

    @Autowired
    private CityService cityService;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private CharacterService characterService;

    @Autowired
    private GameService gameService;

    @Autowired
    private VirusService virusService;

    @Autowired
    private CharacterRepository characterRepository;

    @Autowired
    private es.us.dp1.l3_04_24_25.pandemic.repositories.cards.CardRepository cardRepository;

    @Autowired
    private ActionService actionService;

    @Autowired
    private VirusRepository virusRepository;

    private Game game;
    private Game game2;

    @BeforeEach
    @Step("Set up game and initialize cities, characters, and abilities")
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
        cityService.initializeGameCities(game);
        cityService.initializeGameCitiesGraph(game);
        characterService.initializeCharacters(game);
        // Create second game to test vaccine creation
        game2 = new Game();
        game2.setName("Game2");
        game2.setStatus(StatusGame.LOBBY);
        game2.setDifficulty(Difficulty.STANDARD);
        game2.setIsPrivate(false);
        game2.setMatch(new ArrayList<>());
        gameRepository.save(game2);
        game2.setCreatorId(user1.getId());
        game2.getMatch().add(user1);
        game2.getMatch().add(user2);
        gameRepository.save(game2);
        gameService.initializeGame(game2);
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize characters and not be null")
    void shouldInitCharacters_NotNull() {
        List<Character> characters = game.getCharacters();
        assertNotNull(characters);
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize characters with correct size")
    void shouldInitCharacters_CorrectSize() {
        List<Character> characters = characterService.findByGame(game);
        assertEquals(2, characters.size());
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize characters with correct user association")
    void shouldInitCharacters_CorrectUserAssociation() {
        List<Character> characters = game.getCharacters();
        for (Character character : characters) {
            assertNotNull(character.getUser());
            assertEquals(game, character.getGame());
        }
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize characters with correct city association")
    void shouldInitCharacters_CorrectCityAssociation() {
        List<Character> characters = game.getCharacters();
        for (Character character : characters) {
            assertNotNull(character.getActualCity());
            assertEquals("Atlanta", character.getActualCity().getName());
        }
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize characters for a second game and not be null")
    void shouldInitCharacters_WithGame2() {
        Game game2 = createSecondGame();
        List<Character> characters2 = characterService.findByGame(game2);
        assertNotNull(characters2);
        assertEquals(2, characters2.size());
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize characters for a second game with correct user association")
    void shouldInitCharacters_WithGame2_CorrectUserAssociation() {
        Game game2 = createSecondGame();
        List<Character> characters2 = game2.getCharacters();
        for (Character character : characters2) {
            assertNotNull(character.getUser());
            assertEquals(game2, character.getGame());
        }
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize characters for a second game with correct city association")
    void shouldInitCharacters_WithGame2_CorrectCityAssociation() {
        Game game2 = createSecondGame();
        List<Character> characters2 = game2.getCharacters();
        for (Character character : characters2) {
            assertNotNull(character.getActualCity());
            assertEquals("Atlanta", character.getActualCity().getName());
        }
    }

    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should create vaccine for a city virus, and should win the game")
    void shouldCreateVaccineAndWinGame() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        modifyCards(actualCharacterTurn);
        Virus redVirus = virusService.findByColour(Colour.RED, game2);
        Virus yellowVirus = virusService.findByColour(Colour.YELLOW, game2);
        List<Virus> viruses = new ArrayList<>(List.of(redVirus, yellowVirus));
        viruses.forEach(virus->{
            virus.setDiscoveredCure(true);
            virusRepository.save(virus);
        });
        actionService.makeVaccine(actualCharacterTurn, Colour.BLUE);
        assertTrue(game2.getVictory());
    }
    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should not  create a vaccine for a city virus, not in possession of the necessary cards")
    void shouldNotCreateVaccineNotEnoughCards() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        BadRequestException exception = assertThrows(BadRequestException.class, ()-> actionService.makeVaccine(actualCharacterTurn, Colour.BLUE));
        assertEquals("You need 4 cards of the same colour to make a vaccine", exception.getMessage());
    }
    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should not  create a vaccine for a city virus, not in Atlanta")
    void shouldNotCreateVaccineNotInAtlanta() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        modifyCards(actualCharacterTurn);
        actualCharacterTurn.setActualCity(game2.getCityByName("Tegucigalpa"));
        characterRepository.save(actualCharacterTurn);
        BadRequestException exception = assertThrows(BadRequestException.class, () ->actionService.makeVaccine(actualCharacterTurn, Colour.BLUE));
        assertEquals("You must be in Atlanta to make a vaccine", exception.getMessage());
    }
    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should not  create a vaccine for a city virus, vaccine already discovered")
    void shouldNotCreateVaccineVaccineDiscovered() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        modifyCards(actualCharacterTurn);
        actionService.makeVaccine(actualCharacterTurn, Colour.BLUE);
        BadRequestException exception = assertThrows(BadRequestException.class, () -> actionService.makeVaccine(actualCharacterTurn, Colour.BLUE));
        assertEquals("The vaccine for this virus has already been discovered", exception.getMessage());
    }
    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should not  create a vaccine for a city virus, not in your turn")
    void shouldNotCreateVaccineNotYourTurn() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        modifyCards(actualCharacterTurn);
        game2.updateCharacterIndicator();
        gameRepository.save(game2);
        BadRequestException exception = assertThrows(BadRequestException.class, () -> actionService.makeVaccine(actualCharacterTurn, Colour.BLUE));
        assertEquals("It is not your turn", exception.getMessage());
    }
    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should not  create a vaccine for a city virus, not in player actions stage")
    void shouldNotCreateVaccineNotInPlayerActionsStage() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        modifyCards(actualCharacterTurn);
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameRepository.save(game2);
        BadRequestException exception = assertThrows(BadRequestException.class, () -> actionService.makeVaccine(actualCharacterTurn, Colour.BLUE));
        assertEquals("It is not the player actions turn", exception.getMessage());
    }
    @Test
    @Transactional
    @Story("H20, as a player I want to be able to discard cards")
    @Description("Should discard a card")
    void shouldDiscardCard() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        Card card = actualCharacterTurn.getCards().stream().filter(c-> c instanceof CityCard || c instanceof EventCard).findFirst().get();
        actionService.discardCard(actualCharacterTurn.getId(), card.getId());
        assertFalse(actualCharacterTurn.getCards().contains(card));
        assertNull(card.getCharacter());
        assertTrue(card.getDiscarded());
    }
    @Test
    @Transactional
    @Story("H20, as a player I want to be able to discard cards")
    @Description("Should not discard a card, not in your turn")
    void shouldNotDiscardCardNotYourTurn() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        Card card = actualCharacterTurn.getCards().stream().filter(c-> c instanceof CityCard || c instanceof EventCard).findFirst().get();
        game2.updateCharacterIndicator();
        gameRepository.save(game2);
        BadRequestException exception = assertThrows(BadRequestException.class, () ->actionService.discardCard(actualCharacterTurn.getId(), card.getId()));
        assertEquals("It is not your turn", exception.getMessage());
    }
    @Test
    @Transactional
    @Story("H20, as a player I want to be able to discard cards")
    @Description("Should not discard a card, not in possession of the card")
    void shouldNotDiscardCardNotInPossession() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        Card card = game2.getCards().stream().filter(c-> c instanceof CityCard || c instanceof EventCard && ( c.getCharacter()==null ||!Objects.equals(c.getCharacter().getId(), actualCharacterTurn.getId()))).findFirst().get();
        BadRequestException exception = assertThrows(BadRequestException.class, () -> actionService.discardCard(actualCharacterTurn.getId(), card.getId()));
        assertEquals("The card does not belong to the character", exception.getMessage());
    }
    @Test
    @Transactional
    @Story("H20, as a player I want to be able to discard cards")
    @Description("Should not discard a card, card not found")
    void shouldNotDiscardCardNotFound() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> actionService.discardCard(actualCharacterTurn.getId(), 999));
        assertEquals("Card not found", exception.getMessage());
    }
    @Test
    @Transactional
    @Story("H20, as a player I want to be able to discard cards")
    @Description("Should not discard a card, character not found")
    void shouldNotDiscardCardCharacterNotFound() {
        Card card = game2.getCards().stream().filter(c-> c instanceof CityCard || c instanceof EventCard).findFirst().get();
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> actionService.discardCard(999, card.getId()));
        assertEquals("Character not found", exception.getMessage());
    }
    private void modifyCards(Character actualCharacterTurn) {
        actualCharacterTurn.getCards().removeAll(actualCharacterTurn.getCards().stream().filter(card->card instanceof CityCard && ((CityCard) card).getColour().equals(Colour.BLUE)).toList());
        List<Card> cards =game2.getCards().stream().filter(card->card instanceof CityCard
            && ((CityCard) card).getColour().equals(Colour.BLUE)
            && card.getCharacter()== actualCharacterTurn).toList();
        cards.forEach(card-> card.setCharacter(null));
        cardRepository.saveAll(cards);
        characterRepository.save(actualCharacterTurn);
        actualCharacterTurn.getCards().addAll(game2.getCards().stream().filter(card->card instanceof CityCard
            && ((CityCard) card).getColour().equals(Colour.BLUE)
            && card.getCharacter()==null).limit(4).toList());
        actualCharacterTurn.getCards().forEach(card-> card.setCharacter(actualCharacterTurn));
        characterRepository.save(actualCharacterTurn);
        cardRepository.saveAll(actualCharacterTurn.getCards());
    }
    @Step("Create a second game")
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
        cityService.initializeGameCities(game2);
        cityService.initializeGameCitiesGraph(game2);
        characterService.initializeCharacters(game2);
        return game2;
    }
}
