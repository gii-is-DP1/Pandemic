package es.us.dp1.l3_04_24_25.pandemic.card;

import es.us.dp1.l3_04_24_25.pandemic.customAssertions.customAssertions;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.BadRequestException;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.city.CityVirus;
import es.us.dp1.l3_04_24_25.pandemic.services.cards.CardService;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CityCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CrisisCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EpidemicCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EventCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.infectionCard.InfectionCard;
import es.us.dp1.l3_04_24_25.pandemic.services.character.AbilityService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.ActionService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.CharacterService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityService;
import es.us.dp1.l3_04_24_25.pandemic.services.game.GameService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.*;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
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
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureTestDatabase
@Epic("Game Management")
@Feature("Card Service")
public class CardServiceTest {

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

    @Autowired
    private CardService cardService;

    @Autowired
    private CharacterService characterService;

    @Autowired
    private GameService gameService;

    @Autowired
    private ActionService actionService;
    private Game game;
    private User user1;
    private User user2;
    @BeforeEach
    @Step("Set up game and initialize cities, characters, and abilities")
    void setUp() {
        game = new Game();
        game.setName("Test Game");
        game.setDifficulty(Difficulty.STANDARD);
        game.setIsPrivate(false);
        game.setStatus(StatusGame.LOBBY);
        game.setMatch(new ArrayList<>());
        game.setCharacterIndicator(0);
        user1 = new User();
        user1.setUsername("Sam");
        user1.setPassword("password");
        Authorities auth = authService.findByAuthority("PLAYER");
        user1.setAuthority(auth);
        userService.saveUser(user1);
        game.getMatch().add(user1);

        user2 = new User();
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
        game.getCharactersOrder().addAll(game.getCharacters().stream().map(Character::getName).toList());
        gameRepository.save(game);
        // Initialize abilities
        abilityService.initializeAbilities(game);
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards and not be null")
    void shouldInitializeCards_NotNull() {
        cardService.initializeCards(game);
        assertNotNull(game.getCards());
        assertFalse(game.getCards().isEmpty());
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards with correct number of cards per player")
    void shouldInitializeCards_CorrectNumberOfCardsPerPlayer() {
        cardService.initializeCards(game);
        int expectedCardsPerPlayer = game.getCharacters().size() == 2 ? 3 : 2;
        for (Character player : game.getCharacters()) {
            assertEquals(expectedCardsPerPlayer, player.getCards().size());
        }
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards with total number of player cards")
    void shouldInitializeCards_TotalNumberOfPlayerCards() {
        cardService.initializeCards(game);
        int expectedCardsPerPlayer = game.getCharacters().size() == 2 ? 3 : 2;
        int totalPlayerCards = game.getCharacters().stream()
            .mapToInt(player -> player.getCards().size())
            .sum();
        assertEquals(expectedCardsPerPlayer * game.getCharacters().size(), totalPlayerCards);
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards with correct number of city cards")
    void shouldInitializeCards_CorrectNumberOfCityCards() {
        cardService.initializeCards(game);
        List<CityCard> cityGameCards = game.getCards().stream()
            .filter(card -> card instanceof CityCard)
            .map(card -> (CityCard) card)
            .toList();
        assertEquals(24, cityGameCards.size());
        List<String> cityNames = cityGameCards.stream()
            .map(CityCard::getName)
            .toList();
        List<String> expectedCityNames = List.of("Atlanta","Boston","Calgary","Chicago","Dallas","Denver","Guadalajara",
            "Havana","Indianapolis","Los Angeles","Mexico City","Miami","Minneapolis","Monterrey","Montreal","New Orleans","New York",
            "Phoenix","San Francisco","Santo Domingo","Seattle","Tegucigalpa","Toronto","Washington");
        assertTrue(cityNames.containsAll(expectedCityNames));
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards with correct number of infection cards")
    void shouldInitializeCards_CorrectNumberOfInfectionCards() {
        cardService.initializeCards(game);
        List<InfectionCard> infectionCards = game.getCards().stream()
            .filter(card -> card instanceof InfectionCard)
            .map(card -> (InfectionCard) card)
            .toList();
        assertEquals(24, infectionCards.size());
        List<String> infectionCityNames = infectionCards.stream()
            .map(InfectionCard::getNameCity)
            .toList();
        // Add the expected infection city names
        List<String> expectedInfectionCityNames = List.of("Atlanta","Boston","Calgary","Chicago","Dallas","Denver","Guadalajara",
            "Havana","Indianapolis","Los Angeles","Mexico City","Miami","Minneapolis","Monterrey","Montreal","New Orleans","New York",
            "Phoenix","San Francisco","Santo Domingo","Seattle","Tegucigalpa","Toronto","Washington");
        assertTrue(infectionCityNames.containsAll(expectedInfectionCityNames));
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards with correct number of epidemic cards")
    void shouldInitializeCards_CorrectNumberOfEpidemicCards() {
        cardService.initializeCards(game);
        List<EpidemicCard> epidemicCards = game.getCards().stream()
            .filter(card -> card instanceof EpidemicCard)
            .map(card -> (EpidemicCard) card)
            .toList();
        assertEquals(3, epidemicCards.size());
        for (EpidemicCard card : epidemicCards) {
            assertNotNull(card.getDescription());
        }
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards with correct number of event cards")
    void shouldInitializeCards_CorrectNumberOfEventCards() {
        cardService.initializeCards(game);
        List<EventCard> eventGameCards = game.getCards().stream()
            .filter(card -> card instanceof EventCard)
            .map(card -> (EventCard) card)
            .toList();
        assertEquals(4, eventGameCards.size());
        for (EventCard card : eventGameCards) {
            assertNotNull(card.getDescription());
        }
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards with correct number of crisis cards for beginner difficulty")
    void shouldInitializeCards_CorrectNumberOfCrisisCards_Beginner() {
        game.setDifficulty(Difficulty.BEGINNER);
        gameRepository.save(game);
        cardService.initializeCards(game);
        List<CrisisCard> crisisCards = game.getCards().stream()
            .filter(card -> card instanceof CrisisCard)
            .map(card -> (CrisisCard) card)
            .toList();
        assertEquals(0, crisisCards.size()); // Assuming 3 crisis cards for STANDARD difficulty
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards with correct number of crisis cards for standard difficulty")
    void shouldInitializeCards_CorrectNumberOfCrisisCards_Standard() {
        game.setDifficulty(Difficulty.STANDARD);
        gameRepository.save(game);
        cardService.initializeCards(game);
        List<CrisisCard> crisisCards = game.getCards().stream()
            .filter(card -> card instanceof CrisisCard)
            .map(card -> (CrisisCard) card)
            .toList();
        assertEquals(3, crisisCards.size());
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards with correct number of crisis cards for heroic difficulty")
    void shouldInitializeCards_CorrectNumberOfCrisisCards_Heroic() {
        game.setDifficulty(Difficulty.HEROIC);
        gameRepository.save(game);
        cardService.initializeCards(game);
        List<CrisisCard> crisisCards = game.getCards().stream()
            .filter(card -> card instanceof CrisisCard)
            .map(card -> (CrisisCard) card)
            .toList();
        assertEquals(6, crisisCards.size());
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards for a second game and not be null")
    void shouldInitializeCards_WithGame2_NotNull() {
        Game game2 = createSecondGame();
        cardService.initializeCards(game2);
        assertNotNull(game2.getCards());
        assertFalse(game2.getCards().isEmpty());
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards for a second game with correct number of cards per player")
    void shouldInitializeCards_WithGame2_CorrectNumberOfCardsPerPlayer() {
        Game game2 = createSecondGame();
        cardService.initializeCards(game2);
        int expectedCardsPerPlayer = game2.getCharacters().size() == 2 ? 3 : 2;
        for (Character player : game2.getCharacters()) {
            assertEquals(expectedCardsPerPlayer, player.getCards().size());
        }
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards for a second game with total number of player cards")
    void shouldInitializeCards_WithGame2_TotalNumberOfPlayerCards() {
        Game game2 = createSecondGame();
        cardService.initializeCards(game2);
        int expectedCardsPerPlayer = game2.getCharacters().size() == 2 ? 3 : 2;
        int totalPlayerCards = game2.getCharacters().stream()
            .mapToInt(player -> player.getCards().size())
            .sum();
        assertEquals(expectedCardsPerPlayer * game2.getCharacters().size(), totalPlayerCards);
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards for a second game with correct number of city cards")
    void shouldInitializeCards_WithGame2_CorrectNumberOfCityCards() {
        Game game2 = createSecondGame();
        cardService.initializeCards(game2);
        List<CityCard> cityGameCards = game2.getCards().stream()
            .filter(card -> card instanceof CityCard)
            .map(card -> (CityCard) card)
            .toList();
        assertEquals(24, cityGameCards.size());
        List<String> cityNames = cityGameCards.stream()
            .map(CityCard::getName)
            .toList();
        List<String> expectedCityNames = List.of("Atlanta","Boston","Calgary","Chicago","Dallas","Denver","Guadalajara",
            "Havana","Indianapolis","Los Angeles","Mexico City","Miami","Minneapolis","Monterrey","Montreal","New Orleans","New York",
            "Phoenix","San Francisco","Santo Domingo","Seattle","Tegucigalpa","Toronto","Washington");
        assertTrue(cityNames.containsAll(expectedCityNames));
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards for a second game with correct number of infection cards")
    void shouldInitializeCards_WithGame2_CorrectNumberOfInfectionCards() {
        Game game2 = createSecondGame();
        cardService.initializeCards(game2);
        List<InfectionCard> infectionCards = game2.getCards().stream()
            .filter(card -> card instanceof InfectionCard)
            .map(card -> (InfectionCard) card)
            .toList();
        assertEquals(24, infectionCards.size());
        List<String> infectionCityNames = infectionCards.stream()
            .map(InfectionCard::getNameCity)
            .toList();
        // Add the expected infection city names
        List<String> expectedInfectionCityNames = List.of("Atlanta","Boston","Calgary","Chicago","Dallas","Denver","Guadalajara",
            "Havana","Indianapolis","Los Angeles","Mexico City","Miami","Minneapolis","Monterrey","Montreal","New Orleans","New York",
            "Phoenix","San Francisco","Santo Domingo","Seattle","Tegucigalpa","Toronto","Washington");
        assertTrue(infectionCityNames.containsAll(expectedInfectionCityNames));
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards for a second game with correct number of epidemic cards")
    void shouldInitializeCards_WithGame2_CorrectNumberOfEpidemicCards() {
        Game game2 = createSecondGame();
        cardService.initializeCards(game2);
        List<EpidemicCard> epidemicCards = game2.getCards().stream()
            .filter(card -> card instanceof EpidemicCard)
            .map(card -> (EpidemicCard) card)
            .toList();
        assertEquals(3, epidemicCards.size());
        for (EpidemicCard card : epidemicCards) {
            assertNotNull(card.getDescription());
        }
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards for a second game with correct number of event cards")
    void shouldInitializeCards_WithGame2_CorrectNumberOfEventCards() {
        Game game2 = createSecondGame();
        cardService.initializeCards(game2);
        List<EventCard> eventGameCards = game2.getCards().stream()
            .filter(card -> card instanceof EventCard)
            .map(card -> (EventCard) card)
            .toList();
        assertEquals(4, eventGameCards.size());
        for (EventCard card : eventGameCards) {
            assertNotNull(card.getDescription());
        }
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards for a second game with correct number of crisis cards for beginner difficulty")
    void shouldInitializeCards_WithGame2_CorrectNumberOfCrisisCards_Beginner() {
        Game game2 = createSecondGame();
        game2.setDifficulty(Difficulty.BEGINNER);
        gameRepository.save(game2);
        cardService.initializeCards(game2);
        List<CrisisCard> crisisCards = game2.getCards().stream()
            .filter(card -> card instanceof CrisisCard)
            .map(card -> (CrisisCard) card)
            .toList();
        assertEquals(0, crisisCards.size()); // Assuming 3 crisis cards for STANDARD difficulty
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards for a second game with correct number of crisis cards for standard difficulty")
    void shouldInitializeCards_WithGame2_CorrectNumberOfCrisisCards_Standard() {
        Game game2 = createSecondGame();
        game2.setDifficulty(Difficulty.STANDARD);
        gameRepository.save(game2);
        cardService.initializeCards(game2);
        List<CrisisCard> crisisCards = game2.getCards().stream()
            .filter(card -> card instanceof CrisisCard)
            .map(card -> (CrisisCard) card)
            .toList();
        assertEquals(3, crisisCards.size());
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize cards for a second game with correct number of crisis cards for heroic difficulty")
    void shouldInitializeCards_WithGame2_CorrectNumberOfCrisisCards_Heroic() {
        Game game2 = createSecondGame();
        game2.setDifficulty(Difficulty.HEROIC);
        gameRepository.save(game2);
        cardService.initializeCards(game2);
        List<CrisisCard> crisisCards = game2.getCards().stream()
            .filter(card -> card instanceof CrisisCard)
            .map(card -> (CrisisCard) card)
            .toList();
        assertEquals(6, crisisCards.size());
    }

    @Test
    @Transactional
    @Story("H14, as a player I want the game to steal player deck cards when necessary")
    @Description("Should steal 2 player deck cards")
    void shouldStealPlayerDeckCards(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        Character character = selectCharacter(game2);
        Principal principal = () -> user1.getUsername();
        actionService.stealPlayerDeckCards(game2,character,principal);
        actionService.stealPlayerDeckCards(game2,character,principal);
        assertEquals(TurnStage.INFECTION_DECK, game2.getTurnStage());
    }

    @Test
    @Transactional
    @Story("H14, as a player I want the game to steal player deck cards when necessary")
    @Description("Should  not change  turn stage if just 1 card is stolen")
    void shouldStealPlayerDeckCards_JustOneCard(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        Character character = selectCharacter(game2);
        Principal principal = new Principal() {
            @Override
            public String getName() {
                return user2.getUsername();
            }
        };
        actionService.stealPlayerDeckCards(game2,character,principal);
        assertEquals(TurnStage.PLAYER_DECK, game2.getTurnStage());
    }

    @Test
    @Transactional
    @Story("H14, as a player I want the game to steal player deck cards when necessary")
    @Description("Should lose match if not cards left to steal in player deck")
    void shouldLoseMatchWhenNoCardsLeftToSteal(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        Character character = selectCharacter(game2);
        game2.getCards().forEach(c->c.setDiscarded(true));
        gameService.save(game2);
        Principal principal = new Principal() {
            @Override
            public String getName() {
                return user1.getUsername();
            }
        };
        actionService.stealPlayerDeckCards(game2,character,principal);
        assertEquals(StatusGame.FINISHED, game2.getStatus());
        assertFalse(game2.getVictory());
    }

    @Test
    @Transactional
    @Story("H14, as a player I want the game to steal player deck cards when necessary")
    @Description("In second stealing, the card that was on index 1 should be now index 0 if they were not epidemic and crisis in that order")
    void shouldStealPlayerDeckCards_SecondStealing(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        Character character = selectCharacter(game2);
        List<Card> cardsToSteal = new ArrayList<>(game2.getCards().stream().filter(c->(c instanceof CityCard || c instanceof EventCard)&&(c.getCharacter()==null && !c.getDiscarded())).toList());
        game2.setCards(new ArrayList<>(cardsToSteal));
        gameService.save(game2);
        Principal principal = new Principal() {
            @Override
            public String getName() {
                return user1.getUsername();
            }
        };
        actionService.stealPlayerDeckCards(game2,character,principal);
        actionService.stealPlayerDeckCards(game2,character,principal);
        assertEquals(cardsToSteal.get(0).getImage(), character.getCards().get(character.getCards().size()-2).getImage());
        assertEquals(cardsToSteal.get(1).getImage(), character.getCards().get(character.getCards().size()-1).getImage());
    }

    @Test
    @Transactional
    @Story("H14, as a player I want the game to steal player deck cards when necessary")
    @Description("The order of cards to steal should be swapped if the first card is an epidemic card and  the second is a crisis card")
    void shouldStealPlayerDeckCards_SwapOrder(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        Character character = selectCharacter(game2);
        List<Card> cardsToSteal = new ArrayList<>(game2.getCards().stream().filter(c->c instanceof CityCard || c instanceof EventCard || c instanceof InfectionCard).toList());
        game2.setCards(cardsToSteal);
        EpidemicCard epidemicCard = new EpidemicCard();
        epidemicCard.setGame(game2);
        epidemicCard.setBack("back");
        epidemicCard.setImage("image");
        epidemicCard.setDescription("description");
        epidemicCard.setDiscarded(false);
        cardService.save(epidemicCard);
        CrisisCard crisisCard = new CrisisCard();
        crisisCard.setGame(game2);
        crisisCard.setBack("back");
        crisisCard.setImage("image");
        crisisCard.setDescription("description");
        crisisCard.setName("Hot Spot");
        crisisCard.setActive(false);
        crisisCard.setDiscarded(false);
        cardService.save(crisisCard);
        game2.getCards().add(0, epidemicCard);
        game2.getCards().add(1,crisisCard);
        gameService.save(game2);
        Principal principal = new Principal() {
            @Override
            public String getName() {
                return user1.getUsername();
            }
        };
        actionService.stealPlayerDeckCards(game2, character, principal);
        // Tras el primer robo, la descartada deberia ser la  crisis card
        assertFalse(game2.getCards().stream().filter(Card::getDiscarded).toList().contains(epidemicCard));
        assertTrue(game2.getCards().stream().filter(Card::getDiscarded).toList().contains(crisisCard));
        actionService.stealPlayerDeckCards(game2, character, principal);
        // Tras el segundo robo, la descartada deberia ser la epidemic card
        assertTrue(game2.getCards().stream().filter(Card::getDiscarded).toList().contains(epidemicCard));

    }

    @Test
    @Transactional
    @Story("H15, as a player I want the game to steal infection cards when necessary")
    @Description("Should steal 2 infection cards with level 1")
    void shouldStealInfectionCards() {
        Game game2= createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.INFECTION_DECK);
        gameService.save(game2);
        actionService.stealInfectionCard(game2);
        actionService.stealInfectionCard(game2);
        List<InfectionCard> cards = game2.getCards().stream().filter(c-> c instanceof InfectionCard && c.getDiscarded()).map(c-> (InfectionCard) c).toList();
        assertEquals(8, cards.size());
        assertEquals(TurnStage.PLAYER_ACTIONS, game2.getTurnStage());
        game2.setTurnStage(TurnStage.INFECTION_DECK);
        gameService.save(game2);
        assertEquals(game2.getCardsInfectionCounter(),cardService.getCardsToSteal(game2));
    }

    @Test
    @Transactional
    @Story("H15, as a player I want the game to steal infection cards when necessary")
    @Description("Should steal 2 infection cards with level 2")
    void shouldStealInfectionCards_Level2() {
        Game game2= createGameToTestStealingCards();
        game2.setInfectionLevel(2);
        game2.setTurnStage(TurnStage.INFECTION_DECK);
        gameService.save(game2);
        actionService.stealInfectionCard(game2);
        actionService.stealInfectionCard(game2);
        List<InfectionCard> cards = game2.getCards().stream().filter(c-> c instanceof InfectionCard && c.getDiscarded()).map(c-> (InfectionCard) c).toList();
        assertEquals(8, cards.size());
        assertEquals(TurnStage.PLAYER_ACTIONS, game2.getTurnStage());
        assertEquals(game2.getCardsInfectionCounter(),game2.getInfectionLevel());
    }

    @Test
    @Transactional
    @Story("H15, as a player I want the game to steal infection cards when necessary")
    @Description("Should steal 3 infection cards with level 3")
    void shouldStealInfectionCards_Level3() {
        Game game2= createGameToTestStealingCards();
        game2.setInfectionLevel(3);
        game2.setTurnStage(TurnStage.INFECTION_DECK);
        gameService.save(game2);
        actionService.stealInfectionCard(game2);
        actionService.stealInfectionCard(game2);
        actionService.stealInfectionCard(game2);
        List<InfectionCard> cards = game2.getCards().stream().filter(c-> c instanceof InfectionCard && c.getDiscarded()).map(c-> (InfectionCard) c).toList();
        assertEquals(9, cards.size());
        assertEquals(TurnStage.PLAYER_ACTIONS, game2.getTurnStage());
        assertEquals(game2.getCardsInfectionCounter(),game2.getInfectionLevel());
    }

    @Test
    @Transactional
    @Story("H15, as a player I want the game to steal infection cards when necessary")
    @Description("Should steal 4 infection cards with level 4")
    void shouldStealInfectionCards_Level4() {
        Game game2= createGameToTestStealingCards();
        game2.setInfectionLevel(4);
        game2.setTurnStage(TurnStage.INFECTION_DECK);
        gameService.save(game2);
        actionService.stealInfectionCard(game2);
        actionService.stealInfectionCard(game2);
        actionService.stealInfectionCard(game2);
        actionService.stealInfectionCard(game2);
        List<InfectionCard> cards = game2.getCards().stream().filter(c-> c instanceof InfectionCard && c.getDiscarded()).map(c-> (InfectionCard) c).toList();
        assertEquals(10, cards.size());
        assertEquals(TurnStage.PLAYER_ACTIONS, game2.getTurnStage());
        assertEquals(game2.getCardsInfectionCounter(),game2.getInfectionLevel());
    }

    @Test
    @Transactional
    @Story("H15, as a player I want the game to steal infection cards when necessary")
    @Description("Should make twice the stealing phase with crisis card Logistics Failure active and no active event One Quiet Night")
    void shouldStealInfectionCards_CrisisCardLogisticsFailure() {
        Game game2= createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.INFECTION_DECK);
        gameService.save(game2);
        CrisisCard crisisCard = new CrisisCard();
        if(game2.getCards().stream().anyMatch(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Logistics Failure"))) {
            crisisCard = (CrisisCard) game2.getCards().stream().filter(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Logistics Failure")).findFirst().get();
        }
        else {
            crisisCard.setName("Logistics Failure");
            crisisCard.setDescription("The next infection phase will steal 2 cards");
            crisisCard.setBack("back");
            crisisCard.setImage("image");
            crisisCard.setGame(game2);
            cardService.save(crisisCard);
            game2.getCards().add(crisisCard);
            gameService.save(game2);
        }
        crisisCard.setActive(true);
        cardService.save(crisisCard);
        actionService.stealInfectionCard(game2);
        actionService.stealInfectionCard(game2);
        actionService.stealInfectionCard(game2);
        actionService.stealInfectionCard(game2);
        List<Card> cards = game2.getCards().stream().filter(c-> c instanceof InfectionCard && c.getDiscarded()).toList();
        assertEquals(10, cards.size());
        assertEquals(TurnStage.PLAYER_ACTIONS, game2.getTurnStage());
        game2.setTurnStage(TurnStage.INFECTION_DECK);
        gameService.save(game2);
        assertEquals(game2.getCardsInfectionCounter(), cardService.getCardsToSteal(game2));

    }

    @Test
    @Transactional
    @Story("H15, as a player I want the game to steal infection cards when necessary")
    @Description("Should start player actions and update character indicator and set the number of actions again")
    void shouldStealInfectionCards_BackToPlayerActions(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.INFECTION_DECK);
        game2.setActionsLeft(0);
        gameService.save(game2);
        Integer oldCharacterIndicator = game2.getCharacterIndicator();
        actionService.stealInfectionCard(game2);
        actionService.stealInfectionCard(game2);
        Integer newCharacterIndicator = game2.getCharacterIndicator();
        assertEquals(TurnStage.PLAYER_ACTIONS, game2.getTurnStage());
        assertEquals(game2.getCharactersOrder().get(game2.getCharacterIndicator()).equals("Generalist")?5:4, game2.getActionsLeft());
        assertNotEquals(oldCharacterIndicator, newCharacterIndicator);
    }

    @Test
    @Transactional
    @Story("H15, as a player I want the game to steal infection cards when necessary")
    @Description("Should increase the number of viruses in the match when stealing")
    void shouldIncreaseNumberOfViruses(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.INFECTION_DECK);
        gameService.save(game2);
        actionService.stealInfectionCard(game2);
        List<InfectionCard> affectedCards = game2.getCards().stream().filter(c->c.getDiscarded() && c instanceof InfectionCard).map(c-> (InfectionCard) c).toList();
        List<City> cities = game2.getCities().stream().filter(c-> affectedCards.stream().map(InfectionCard::getNameCity).toList().contains(c.getName())).toList();
        List<Integer> virusesPerCity = cities.stream().map(c->c.getViruses().stream().mapToInt(CityVirus::getQuantity).sum()).toList();
        virusesPerCity.forEach(v->customAssertions.assertGreaterThanOrEqual(1,v));
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game correctly identify and execute a crisis")
    @Description("Should infect a city with 3 viruses when crisis hot spot is active")
    void shouldInfectACityCrisisHotSpot(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        CrisisCard crisisCard = new CrisisCard();
        if(game2.getCards().stream().anyMatch(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Hot Spot"))) {
            crisisCard = (CrisisCard) game2.getCards().stream().filter(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Hot Spot")).findFirst().get();
        }
        else {
            crisisCard.setName("Hot Spot");
            crisisCard.setDescription("A city will be infected with 3 viruses");
            crisisCard.setBack("back");
            crisisCard.setImage("image");
            crisisCard.setGame(game2);
            cardService.save(crisisCard);
            game2.getCards().add(crisisCard);
            gameService.save(game2);
        }
        crisisCard.setActive(true);
        cardService.save(crisisCard);
        cardService.stealCrisisCard(crisisCard, game2);
        List<City> cities = game2.getCities().stream().filter(c-> c.getViruses().stream().mapToInt(CityVirus::getQuantity).sum()==3).toList();
        // Mayor o igual por si infecta justo a una de las 2 ciudades que ya tienen 3 virus
        customAssertions.assertGreaterThanOrEqual(2,cities.size());
        assertTrue(crisisCard.getDiscarded());
    }
    @Test
    @Transactional
    @Story("H22, as a player I want the game correctly identify and execute a crisis")
    @Description("Should increase the outbreak level if posible when crisis card Sanitation Failure is active")
    void shouldIncreaseInfectionLevel(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        CrisisCard crisisCard = new CrisisCard();
        if(game2.getCards().stream().anyMatch(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Sanitation Failure"))) {
            crisisCard = (CrisisCard) game2.getCards().stream().filter(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Sanitation Failure")).findFirst().get();
        }
        else {
            crisisCard.setName("Sanitation Failure");
            crisisCard.setDescription("The outbreak level will increase");
            crisisCard.setBack("back");
            crisisCard.setImage("image");
            crisisCard.setGame(game2);
            cardService.save(crisisCard);
            game2.getCards().add(crisisCard);
            gameService.save(game2);
        }
        crisisCard.setActive(true);
        cardService.save(crisisCard);
        cardService.stealCrisisCard(crisisCard, game2);
        assertEquals(2, game2.getInfectionLevel());
        assertTrue(crisisCard.getDiscarded());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game correctly identify and execute a crisis")
    @Description("Should not increase the outbreak level if it is already at the maximum")
    void shouldNotIncreaseOutbreakLevel(){
        Game game2 = createGameToTestStealingCards();
        game2.setOutbreakLevel(4);
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        CrisisCard crisisCard = new CrisisCard();
        if(game2.getCards().stream().anyMatch(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Sanitation Failure"))) {
            crisisCard = (CrisisCard) game2.getCards().stream().filter(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Sanitation Failure")).findFirst().get();
        }
        else {
            crisisCard.setName("Sanitation Failure");
            crisisCard.setDescription("The outbreak level will increase");
            crisisCard.setBack("back");
            crisisCard.setImage("image");
            crisisCard.setGame(game2);
            cardService.save(crisisCard);
            game2.getCards().add(crisisCard);
            gameService.save(game2);
        }
        crisisCard.setActive(true);
        cardService.save(crisisCard);
        cardService.stealCrisisCard(crisisCard, game2);
        assertEquals(4, game2.getOutbreakLevel());
        assertTrue(crisisCard.getDiscarded());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game correctly identify and execute a crisis")
    @Description("Should infect the connected cities of a city a character is located in with 1 virus when crisis card Contamination is active")
    void shouldInfectCharacterNeighbouringCities(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        CrisisCard crisisCard = new CrisisCard();
        if(game2.getCards().stream().anyMatch(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Contamination"))) {
            crisisCard = (CrisisCard) game2.getCards().stream().filter(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Contamination")).findFirst().get();
        }
        else {
            crisisCard.setName("Contamination");
            crisisCard.setDescription("The connected cities of the city a character is located in will be infected with 1 virus");
            crisisCard.setBack("back");
            crisisCard.setImage("image");
            crisisCard.setGame(game2);
            cardService.save(crisisCard);
            game2.getCards().add(crisisCard);
            gameService.save(game2);
        }
        crisisCard.setActive(true);
        cardService.save(crisisCard);
        Character character = selectCharacter(game2);
        Character characterActual = game2.getCharacters().stream().filter(c-> c.getName()
            .equals(game2.getCharactersOrder().get(game2.getCharacterIndicator()))).findFirst().orElseThrow();
        if(!characterActual.getUser().getUsername().equals("Alice")){
            game2.updateCharacterIndicator();
            gameService.save(game2);
        }
        Principal principal = () -> "Alice";
        actionService.manageCrisis_Contamination(game2, character, principal);
        List<City> cities = game2.getCities().stream().filter(c-> c.getViruses().stream().mapToInt(CityVirus::getQuantity).sum()>=1).toList();
        customAssertions.assertGreaterThan(7,cities.size());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game correctly identify and execute a crisis")
    @Description("Should not allow the use of special movements when crisis card Planes Grounded is active")
    void shouldNotAllowSpecialMovements1(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        CrisisCard crisisCard = new CrisisCard();
        if(game2.getCards().stream().anyMatch(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Planes Grounded"))) {
            crisisCard = (CrisisCard) game2.getCards().stream().filter(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Planes Grounded")).findFirst().get();
        }
        else {
            crisisCard.setName("Planes Grounded");
            crisisCard.setDescription("Players cannot do the Direct Flight or Charter Flight. One the next crisis card is drawn, discard this one.");
            crisisCard.setBack("back");
            crisisCard.setImage("image");
            crisisCard.setGame(game2);
            cardService.save(crisisCard);
            game2.getCards().add(crisisCard);

            gameService.save(game2);
        }
        game2.setTurnStage(TurnStage.PLAYER_ACTIONS);
        game2.setCharacterIndicator(0);
        gameService.save(game2);
        crisisCard.setActive(true);
        cardService.save(crisisCard);
        actionService.moveToCityByCardNotPresent(game2.getCharacters().get(0).getId(), "Tegucigalpa", game2);
        assertEquals("Atlanta", game2.getCharacters().get(0).getActualCity().getName());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game correctly identify and execute a crisis")
    @Description("Should not allow the use of special movements when crisis card Planes Grounded is active")
    void shouldNotAllowSpecialMovements2(){
        // Crear un nuevo juego para esta prueba
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);

        // Obtener o crear la CrisisCard "Planes Grounded"
        CrisisCard crisisCard;
        if(game2.getCards().stream().anyMatch(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Planes Grounded"))) {
            crisisCard = (CrisisCard) game2.getCards().stream()
                .filter(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Planes Grounded"))
                .findFirst()
                .get();
        }
        else {
            crisisCard = new CrisisCard();
            crisisCard.setName("Planes Grounded");
            crisisCard.setDescription("Players cannot do the Direct Flight or Charter Flight. Once the next crisis card is drawn, discard this one.");
            crisisCard.setBack("back");
            crisisCard.setImage("image");
            crisisCard.setGame(game2);
            cardService.save(crisisCard);
            game2.getCards().add(crisisCard);
            gameService.save(game2);
        }

        // Configurar el turno para permitir acciones de jugador
        game2.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game2);

        // Activar la CrisisCard
        crisisCard.setActive(true);
        cardService.save(crisisCard);
        cardService.stealCrisisCard(crisisCard, game2);

        // Obtener el personaje a probar
        Character character = game2.getCharacters().get(0);
        String originalCityName = character.getActualCity().getName();

        // Crear y asignar una CityCard que coincide con "Tegucigalpa"
        CityCard cityCard = new CityCard();
        cityCard.setName("Tegucigalpa");
        cityCard.setGame(game2);
        cityCard.setCharacter(character);
        cityCard.setDiscarded(false);
        cityCard.setBack("back");
        cityCard.setImage("image");
        cardService.save(cityCard);
        character.getCards().add(cityCard);
        characterService.save(character);

        // Intentar mover al personaje a "Tegucigalpa" usando moveToCityFlying
        assertThrows(BadRequestException.class,()->actionService.moveToCityFlying(character.getId(), "Tegucigalpa", game2, cityCard.getId()));


        // Verificar que el personaje no se ha movido
        Character updatedCharacter = characterService.findById(character.getId());
        assertNotEquals("Tegucigalpa", updatedCharacter.getActualCity().getName(), "El personaje no debería haberse movido a Tegucigalpa.");
        assertEquals(originalCityName, updatedCharacter.getActualCity().getName(), "El personaje debería permanecer en su ciudad original.");

        // Verificar que las acciones restantes no se han decrementado
        Game updatedGame = gameService.findGameById(game2.getId());
        assertEquals(updatedGame.getCharactersOrder().get(updatedGame.getCharacterIndicator()).equals("Generalist")?5:4, updatedGame.getActionsLeft(), "Las acciones restantes no deberían haberse decrementado.");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game correctly identify and execute a crisis")
    @Description("Should the player cards be five when crisis card Limited Option is active")
    void shouldPlayerCardsBeFive(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        CrisisCard crisisCard = new CrisisCard();
        if(game2.getCards().stream().anyMatch(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Limited Options"))) {
            crisisCard = (CrisisCard) game2.getCards().stream().filter(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Limited Options")).findFirst().get();
        }
        else {
            crisisCard.setName("Limited Options");
            crisisCard.setDescription("Reduce players cards to 5 cards.Discard or play events as needed. When the next crisis card is drawn discard this one.");
            crisisCard.setBack("back");
            crisisCard.setImage("image");
            crisisCard.setGame(game2);
            cardService.save(crisisCard);
            game2.getCards().add(crisisCard);
            gameService.save(game2);
        }
        crisisCard.setActive(true);
        cardService.save(crisisCard);
        CityCard cityCard1 = new CityCard();
        cityCard1.setName("Atlanta");
        cityCard1.setBack("back");
        cityCard1.setImage("image");
        cityCard1.setCharacter(game2.getCharacters().get(0));
        cityCard1.setColour(Colour.BLUE);
        cityCard1.setPopulation(100);
        cityCard1.setType(Type.PLAYER);
        cardService.save(cityCard1);

        CityCard cityCard2 = new CityCard();
        cityCard2.setName("Tegucigalpa");
        cityCard2.setBack("back");
        cityCard2.setImage("image");
        cityCard2.setCharacter(game2.getCharacters().get(0));
        cityCard2.setColour(Colour.BLUE);
        cityCard2.setPopulation(100);
        cityCard2.setType(Type.PLAYER);
        cardService.save(cityCard2);

        CityCard cityCard3 = new CityCard();
        cityCard3.setName("Mexico City");
        cityCard3.setBack("back");
        cityCard3.setImage("image");
        cityCard3.setCharacter(game2.getCharacters().get(0));
        cityCard3.setColour(Colour.BLUE);
        cityCard3.setPopulation(100);
        cityCard3.setType(Type.PLAYER);
        cardService.save(cityCard3);

        game2.getCharacters().get(0).getCards().add(cityCard1);
        game2.getCharacters().get(0).getCards().add(cityCard2);
        game2.getCharacters().get(0).getCards().add(cityCard3);
        gameService.save(game2);
        characterService.save(game2.getCharacters().get(0));
        cardService.stealCrisisCard(crisisCard, game2);
        assertEquals(5, game2.getCharacters().get(0).getCards().size());
    }

    @Test
    @Transactional
    @Story("H23, as a player I want the game to make the 3 phases of a epidemic card when stolen")
    @Description("Should make the 3 phases of a epidemic card when stolen")
    void shouldIncreaseInfectionLevelEpidemic(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        EpidemicCard epidemicCard =  game2.getCards().stream().filter(c->c instanceof EpidemicCard).map(c->(EpidemicCard) c).findFirst().get();
        cardService.stealEpidemicCard(epidemicCard, game2);
        customAssertions.assertGreaterThanOrEqual(2,game2.getInfectionLevel());
        assertTrue(epidemicCard.getDiscarded());
    }

    @Test
    @Transactional
    @Story("H23, as a player I want the game to make the 3 phases of a epidemic card when stolen")
    @Description("Should make the 3 phases of a epidemic card when stolen")
    void shouldInfectCityOfBottomInfectionCard(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        EpidemicCard epidemicCard =  game2.getCards().stream().filter(c->c instanceof EpidemicCard).map(c->(EpidemicCard) c).findFirst().get();
        InfectionCard infectionCard = cardService.getBottomInfectionCard(game2);
        City affectedCity = game2.getCities().stream().filter(c->c.getName().equals(infectionCard.getNameCity())).findFirst().get();
        cardService.stealEpidemicCard(epidemicCard, game2);
        assertEquals(3, affectedCity.getViruses().stream().mapToInt(CityVirus::getQuantity).sum());
        assertTrue(epidemicCard.getDiscarded());
    }

    @Test
    @Transactional
    @Story("H23, as a player I want the game to make the 3 phases of a epidemic card when stolen")
    @Description("Should make the 3 phases of a epidemic card when stolen")
    void shouldReactivateDiscardedInfectionCards(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        EpidemicCard epidemicCard =  game2.getCards().stream().filter(c->c instanceof EpidemicCard).map(c->(EpidemicCard) c).findFirst().get();
        cardService.stealEpidemicCard(epidemicCard, game2);
        List<InfectionCard> infectionCards= game2.getCards().stream().filter(c->c instanceof InfectionCard && c.getDiscarded()).map(c->(InfectionCard) c).toList();
        infectionCards.forEach(c-> assertFalse(c.getDiscarded()));
    }

    @Test
    @Transactional
    @Story("H23, as a player I want the game to make the 3 phases of a epidemic card when stolen")
    @Description("Should make the 3 phases of a epidemic card when stolen")
    void shouldPlaceDiscardedCardsReactivatedFirstInTheListOfInfectionCards(){
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        List<String> infectionCardsBeforeEpidemic= new ArrayList<>(game2.getCards().stream().filter(c->c instanceof InfectionCard && c.getDiscarded()).map(c->(InfectionCard) c).map(InfectionCard::getNameCity).toList());
        infectionCardsBeforeEpidemic.add(cardService.getBottomInfectionCard(game2).getNameCity());
        EpidemicCard epidemicCard =  game2.getCards().stream().filter(c->c instanceof EpidemicCard).map(c->(EpidemicCard) c).findFirst().get();
        cardService.stealEpidemicCard(epidemicCard, game2);
        List<String> infectionCardsAfterEpidemic= game2.getCards().stream().filter(c->c instanceof InfectionCard).map(c->(InfectionCard) c).map(InfectionCard::getNameCity).limit(infectionCardsBeforeEpidemic.size()).sorted().toList();
        assertEquals(infectionCardsBeforeEpidemic.stream().sorted().toList(), infectionCardsAfterEpidemic);
    }

    @Step("Create a second game")
    private Game createSecondGame() {
        Game game2 = new Game();
        game2.setName("Test Game 2");
        game2.setDifficulty(Difficulty.STANDARD);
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
        cardService.initializeCards(game2);

        return game2;
    }
    private Game createGameToTestStealingCards() {
        Game game2 = new Game();
        game2.setName("Test Game 2");
        game2.setDifficulty(Difficulty.STANDARD);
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
        gameService.initializeGame(game2);
        return game2;
    }
    private Character selectCharacter(Game game){
        Character character;
        Card cardToSteal = game.getCards().stream().filter(card-> (card instanceof CityCard || card instanceof EventCard
            || card instanceof  CrisisCard || card instanceof EpidemicCard) && !card.getDiscarded() && card.getCharacter()==null).findFirst().orElseThrow(()->new ResourceNotFoundException("No card to steal"));
        if(cardToSteal.getImage().equals("/resources/images/cards/crisisCards/Contamination.jpg")) {
            String characterName = game.getCharactersOrder().stream().filter(c -> !c.equals(game.getCharacters().get(game.getCharacterIndicator()).getName()))
                .findFirst().orElseThrow(() -> new ResourceNotFoundException("No character found"));
            character = game.getCharacters().stream().filter(c -> c.getName().equals(characterName)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No character found"));
        }
        else {
            String characterName = game.getCharactersOrder().get(game.getCharacterIndicator());
             character = game.getCharacters().stream().filter
                (c -> c.getName().equals(characterName)).findFirst().orElseThrow(() -> new ResourceNotFoundException("No character found"));
        }
        return character;
    }
}
