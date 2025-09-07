package es.us.dp1.l3_04_24_25.pandemic.city;

import es.us.dp1.l3_04_24_25.pandemic.repositories.cards.CardRepository;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CityCard;
import es.us.dp1.l3_04_24_25.pandemic.repositories.character.CharacterRepository;
import es.us.dp1.l3_04_24_25.pandemic.model.city.BoardGraph;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import io.qameta.allure.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureTestDatabase
@Epic("Game Management")
@Feature("City Service")
public class CityServiceTests {
    @Autowired
    private CityService cityService;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private CharacterRepository characterRepository;

    private Game game;
    @Autowired
    private CardRepository cardRepository;

    @BeforeEach
    @Step("Set up game and initialize cities")
    void setUp() {
        game = new Game();
        game.setName("Test Game");
        game.setDifficulty(Difficulty.BEGINNER);
        game.setIsPrivate(false);
        gameRepository.save(game);
        cityService.initializeGameCities(game);
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize game cities and not be null")
    void shouldInitializeGameCities_NotNull() {
        Set<City> cities = game.getCities();
        assertNotNull(cities);
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize game cities with correct size")
    void shouldInitializeGameCities_CorrectSize() {
        Set<City> cities = game.getCities();
        assertEquals(24, cities.size()); // Hay 24 ciudades en total
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize game cities with correct game association")
    void shouldInitializeGameCities_CorrectGameAssociation() {
        Set<City> cities = game.getCities();
        for (City city : cities) {
            assertEquals(game, city.getGame());
        }
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should have correct city connections and not be null")
    void shouldHaveCorrectCityConnections_NotNull() {
        Set<City> cities = game.getCities();
        assertNotNull(cities);
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should have correct city connections bidirectional")
    void shouldHaveCorrectCityConnections_Bidirectional() {
        Set<City> cities = game.getCities();
        for (City city : cities) {
            for (City connectedCity : city.getConnectedCities()) {
                assertTrue(connectedCity.getConnectedCities().contains(city),
                    "Connection between " + city.getName() + " and " + connectedCity.getName() + " is not bidirectional");
            }
        }
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should build graph correctly and not be null")
    void shouldBuildGraphCorrectly_NotNull() {
        cityService.initializeGameCitiesGraph(game);
        BoardGraph graph = game.getBoardGraph();
        Set<City> cities = game.getCities();
        assertNotNull(cities);
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should build graph correctly and contain all cities")
    void shouldBuildGraphCorrectly_ContainsAllCities() {
        cityService.initializeGameCitiesGraph(game);
        BoardGraph graph = game.getBoardGraph();
        Set<City> cities = game.getCities();
        for (City city : cities) {
            assertTrue(graph.getAllCities().contains(city), "Graph does not contain city: " + city.getName());
        }
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should build graph correctly with correct connections")
    void shouldBuildGraphCorrectly_CorrectConnections() {
        cityService.initializeGameCitiesGraph(game);
        BoardGraph graph = game.getBoardGraph();
        Set<City> cities = game.getCities();
        for (City city : cities) {
            for (City connectedCity : city.getConnectedCities()) {
                assertTrue(graph.getConnectedCities(city).contains(connectedCity),
                    "Graph does not contain connection between " + city.getName() + " and " + connectedCity.getName());
            }
        }
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize game cities with second game and not be null")
    void shouldInitializeGameCities_WithGame2_NotNull() {
        Game game2 = createSecondGame();
        Set<City> cities = game.getCities();
        assertNotNull(cities);
        Set<City> cities2 = game2.getCities();
        assertNotNull(cities2);
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize game cities with second game and correct size")
    void shouldInitializeGameCities_WithGame2_CorrectSize() {
        Game game2 = createSecondGame();
        Set<City> cities = game.getCities();
        assertEquals(24, cities.size()); // Hay 24 ciudades en total
        Set<City> cities2 = game2.getCities();
        assertEquals(24, cities2.size()); // Hay 24 ciudades en total
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize game cities with second game and correct game association")
    void shouldInitializeGameCities_WithGame2_CorrectGameAssociation() {
        Game game2 = createSecondGame();
        Set<City> cities = game.getCities();
        for (City city : cities) {
            assertEquals(game, city.getGame());
        }
        Set<City> cities2 = game2.getCities();
        for (City city : cities2) {
            assertEquals(game2, city.getGame());
        }
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should build graph correctly with second game and not be null")
    void shouldBuildGraphCorrectly_WithGame2_NotNull() {
        Game game2 = createSecondGame();
        cityService.initializeGameCitiesGraph(game2);
        BoardGraph graph2 = game2.getBoardGraph();
        cityService.initializeGameCitiesGraph(game);
        BoardGraph graph = game.getBoardGraph();
        Set<City> cities = game.getCities();
        assertNotNull(cities);
        Set<City> cities2 = game2.getCities();
        assertNotNull(cities2);
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should build graph correctly with second game and contain all cities")
    void shouldBuildGraphCorrectly_WithGame2_ContainsAllCities() {
        Game game2 = createSecondGame();
        cityService.initializeGameCitiesGraph(game2);
        BoardGraph graph2 = game2.getBoardGraph();
        cityService.initializeGameCitiesGraph(game);
        BoardGraph graph = game.getBoardGraph();
        Set<City> cities = game.getCities();
        for (City city : cities) {
            assertTrue(graph.getAllCities().contains(city), "Graph does not contain city: " + city.getName());
        }
        Set<City> cities2 = game2.getCities();
        for (City city : cities2) {
            assertTrue(graph2.getAllCities().contains(city), "Graph does not contain city: " + city.getName());
        }
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should build graph correctly with second game and correct connections")
    void shouldBuildGraphCorrectly_WithGame2_CorrectConnections() {
        Game game2 = createSecondGame();
        cityService.initializeGameCitiesGraph(game2);
        BoardGraph graph2 = game2.getBoardGraph();
        cityService.initializeGameCitiesGraph(game);
        BoardGraph graph = game.getBoardGraph();
        Set<City> cities = game.getCities();
        for (City city : cities) {
            for (City connectedCity : city.getConnectedCities()) {
                assertTrue(graph.getConnectedCities(city).contains(connectedCity),
                    "Graph does not contain connection between " + city.getName() + " and " + connectedCity.getName());
            }
        }
        Set<City> cities2 = game2.getCities();
        for (City city : cities2) {
            for (City connectedCity : city.getConnectedCities()) {
                assertTrue(graph2.getConnectedCities(city).contains(connectedCity),
                    "Graph does not contain connection between " + city.getName() + " and " + connectedCity.getName());
            }
        }
    }

    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should let move to adjacent city")
    void shouldLetMoveToAdjacentCity() {
        cityService.initializeGameCitiesGraph(game);
        City currentCity = game.getCities().iterator().next();
        List<City> adjacentCities = currentCity.getConnectedCities();
        Character player = new Character();
        player.setActualCity(currentCity);
        characterRepository.save(player);
        Set<City> possibleMovements = game.getBoardGraph().possibleMovements(currentCity, player);
        assertTrue(possibleMovements.containsAll(adjacentCities), "Player should be able to move to adjacent city");
    }

    @Test
    @Transactional
    @Description("Should move to city by card")
    @Story("H16, as a player I want to be able to move around the board")
    void shouldMoveToCityByCard() {
        cityService.initializeGameCitiesGraph(game);
        City currentCity = game.getCities().iterator().next();
        City targetCity = game.getCities().stream()
            .filter(city -> !city.equals(currentCity) && !currentCity.getConnectedCities().contains(city))
            .findFirst().orElseThrow();
        Character player = new Character();
        player.setActualCity(currentCity);
        CityCard cityCard = new CityCard();
        cityCard.setName(targetCity.getName());
        player.getCards().add(cityCard);
        player.setGame(game);
        characterRepository.save(player);
        cityCard.setGame(game);
        cardRepository.save(cityCard);
        Set<City> possibleMovements = game.getBoardGraph().possibleMovements(currentCity, player);
        assertTrue(possibleMovements.contains(targetCity), "Player should be able to move to city by card");
    }

    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should move to any city by current city card")
    void shouldMoveToAnyCityByCurrentCityCard() {
        cityService.initializeGameCitiesGraph(game);
        City currentCity = game.getCities().iterator().next();
        Character player = new Character();
        player.setActualCity(currentCity);
        CityCard cityCard = new CityCard();
        cityCard.setName(currentCity.getName());
        player.getCards().add(cityCard);
        player.setGame(game);
        characterRepository.save(player);
        Set<City> possibleMovements = game.getBoardGraph().possibleMovements(currentCity, player);
        assertEquals(game.getCities().size() - 1, possibleMovements.size(), "Player should be able to move to any city by current city card");
    }

    @Step("Create a second game")
    private Game createSecondGame() {
        Game game2 = new Game();
        game2.setName("Test Game 2");
        game2.setDifficulty(Difficulty.BEGINNER);
        game2.setIsPrivate(false);
        gameRepository.save(game2);
        cityService.initializeGameCities(game2);
        return game2;
    }
}
