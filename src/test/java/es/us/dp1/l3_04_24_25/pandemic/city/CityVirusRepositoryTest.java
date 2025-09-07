package es.us.dp1.l3_04_24_25.pandemic.city;

import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.city.CityVirus;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.Virus;
import es.us.dp1.l3_04_24_25.pandemic.repositories.city.CityRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.city.CityVirusRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.virus.VirusRepository;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@Epic("Game Management")
@Feature("City Virus Repository")
public class CityVirusRepositoryTest {

    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private CityRepository cityRepository;
    @Autowired
    private CityVirusRepository cityVirusRepository;
    @Autowired
    private VirusRepository virusRepository;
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
        Virus virus = new Virus();
        virus.setDiscoveredCure(false);
        virus.setGame(game);
        virus.setNumber(5);
        virus.setColour(Colour.BLUE);
        virusRepository.save(virus);
        Virus virus2 = new Virus();
        virus2.setDiscoveredCure(false);
        virus2.setGame(game);
        virus2.setNumber(5);
        virus2.setColour(Colour.RED);
        virusRepository.save(virus2);
        CityVirus cityVirus = new CityVirus();
        cityVirus.setCity(city);
        cityVirus.setVirus(virus);
        cityVirus.setQuantity(3);
        cityVirusRepository.save(cityVirus);
        CityVirus cityVirus2 = new CityVirus();
        cityVirus2.setCity(city2);
        cityVirus2.setVirus(virus);
        cityVirus2.setQuantity(2);
        cityVirusRepository.save(cityVirus2);
        CityVirus cityVirus3 = new CityVirus();
        cityVirus3.setCity(city);
        cityVirus3.setVirus(virus2);
        cityVirus3.setQuantity(1);
        cityVirusRepository.save(cityVirus3);
    }

    @Test
    @Story("H14, as a player I want the cities to initialize with the correct viruses and find them so I can play the game.")
    @Description("Should find CityVirus by city ID and virus ID")
    void findByCity_IdAndVirus_Id() {
        City city = cityRepository.findCityByNameAndGame("TestCity1", game);
        Virus virus = virusRepository.findByColour(Colour.BLUE, game);
        CityVirus cityVirus = cityVirusRepository.findByCity_IdAndVirus_Id(city.getId(), virus.getId());
        assertNotNull(cityVirus);
        assertEquals(3, cityVirus.getQuantity());
    }

    @Test
    @Story("H14, as a player I want the cities to initialize with the correct viruses and find them so I can play the game.")
    @Description("Should count CityVirus by city ID")
    void countByCity_Id() {
        City city = cityRepository.findCityByNameAndGame("TestCity1", game);
        Integer count = cityVirusRepository.countByCity_Id(city.getId());
        assertEquals(4, count);
    }

    @Test
    @Story("H14, as a player I want the cities to initialize with the correct viruses and find them so I can play the game.")
    @Description("Should find CityVirus by city ID")
    void findByCity_Id() {
        City city = cityRepository.findCityByNameAndGame("TestCity1", game);
        List<CityVirus> cityViruses = cityVirusRepository.findByCity_Id(city.getId());
        assertEquals(2, cityViruses.size());
    }

    @Test
    @Story("H14, as a player I want the cities to initialize with the correct viruses and find them so I can play the game.")
    @Description("Should find quantity of CityVirus by city ID and virus ID")
    void findQuantityByCity_IdAndVirus_Id() {
        City city = cityRepository.findCityByNameAndGame("TestCity1", game);
        Virus virus = virusRepository.findByColour(Colour.BLUE, game);
        Integer quantity = cityVirusRepository.findQuantityByCity_IdAndVirus_Id(city.getId(), virus.getId());
        assertEquals(3, quantity);
    }
}
