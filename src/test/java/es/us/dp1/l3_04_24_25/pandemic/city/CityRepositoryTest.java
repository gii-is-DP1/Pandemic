package es.us.dp1.l3_04_24_25.pandemic.city;

import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.repositories.city.CityRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@Epic("Game Management")
@Feature("City Repository")
public class CityRepositoryTest {
    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private CityRepository cityRepository;
    private final Game game= new Game();
    @BeforeEach
    void setUp() {
        game.setName("TestGame");
        game.setIsPrivate(false);
        game.setStatus(StatusGame.LOBBY);
        game.setDifficulty(Difficulty.BEGINNER);
        gameRepository.save(game);
        City city = new City();
        city.setName("TestCity1");
        city.setGame(game);
        cityRepository.save(city);
        City city2 = new City();
        city2.setName("TestCity2");
        city2.setGame(game);
        cityRepository.save(city2);
        City city3 = new City();
        city3.setName("TestCity3");
        city3.setGame(game);
        cityRepository.save(city3);
        city.setConnectedCities(List.of(city2, city3));
        city2.setConnectedCities(List.of(city));
        city3.setConnectedCities(List.of(city));
        cityRepository.save(city);
        cityRepository.save(city2);
        cityRepository.save(city3);
        game.addCity(city);
        game.addCity(city2);
        game.addCity(city3);
        gameRepository.save(game);
    }

    @Test
    @Story("H14, as a player I want the cities to initialize with the correct connections and find them so I can play the game.")
    @Description("Should find cities by game")
    void findCitiesByGame() {
        List<City> cities = cityRepository.findCitiesByGame(game);
        assertEquals(3, cities.size());
    }

    @Test
    @Story("H14, as a player I want the cities to initialize with the correct connections and find them so I can play the game.")
    @Description("Should find connections by game")
    void findConnectionsByGame() {
        List<List<City>> connections = cityRepository.findConnectionsByGame(game);
        assertEquals(4, connections.size());
        assertEquals(2, connections.get(0).size());
        assertEquals(2, connections.get(1).size());
        assertEquals(2, connections.get(2).size());
        assertEquals(2, connections.get(3).size());
    }

    @Test
    @Story("H14, as a player I want the cities to initialize with the correct connections and find them so I can play the game.")
    @Description("Should find unassigned cities")
    void findUnassignedCities() {
        List<City> cities = cityRepository.findUnassignedCities();
        assertEquals(24, cities.size());
    }

    @Test
    @Story("H14, as a player I want the cities to initialize with the correct connections and find them so I can play the game.")
    @Description("Should find city by name and game")
    void findCityByNameAndGame() {
        City city = cityRepository.findCityByNameAndGame("TestCity1", game);
        assertEquals("TestCity1", city.getName());
    }
}
