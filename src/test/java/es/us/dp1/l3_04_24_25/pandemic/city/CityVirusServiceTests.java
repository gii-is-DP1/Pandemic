package es.us.dp1.l3_04_24_25.pandemic.city;

import es.us.dp1.l3_04_24_25.pandemic.customAssertions.customAssertions;
import es.us.dp1.l3_04_24_25.pandemic.repositories.cards.CardRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.city.CityRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.city.CityVirusRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.cards.CardService;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.infectionCard.InfectionCard;
import es.us.dp1.l3_04_24_25.pandemic.model.city.*;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityVirusService;
import es.us.dp1.l3_04_24_25.pandemic.services.game.GameService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.Virus;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.virus.VirusService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;

import io.qameta.allure.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureTestDatabase
@Epic("Game Management")
@Feature("City Virus Service")
public class CityVirusServiceTests {

    @Autowired
    private CityService cityService;
    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private CardService cardService;
    @Autowired
    private CityVirusService cityVirusService;
    @Autowired
    private CityRepository cityRepository;
    @Autowired
    private VirusService virusService;

    private Game game;
    @BeforeEach
    @Step("Set up game and initialize cities, cards, and viruses")
    void setUp() {
        // create new game
        game = new Game();
        game.setName("Game");
        game.setStatus(StatusGame.IN_PROGRESS);
        game.setDifficulty(Difficulty.STANDARD);
        game.setIsPrivate(false);
        game.setStartTime(LocalDateTime.now());
        game.setMatch(new ArrayList<>());
        gameRepository.save(game);

        // Initialize game
        cityService.initializeGameCities(game);
        cityService.initializeGameCitiesGraph(game);
        cardService.initializeCards(game);
        virusService.initializeViruses(game);


    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize city viruses and not be null")
    public void shouldInitializeCityViruses_NotNull() {
        cityVirusService.initializeCityViruses(game);
        Set<City> citiesAffected = game.getCards().stream()
            .filter(card -> card.getDiscarded().equals(true) && card instanceof InfectionCard)
            .map(infectionCard -> cityRepository.findCityByNameAndGame(((InfectionCard) infectionCard).getNameCity(), game))
            .collect(Collectors.toSet());
        assertNotNull(
            citiesAffected.stream()
                .flatMap(city -> city.getViruses().stream())
                .collect(Collectors.toSet())
        );
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize city viruses with correct number of cities")
    public void shouldInitializeCityViruses_CorrectNumberOfCities() {
        cityVirusService.initializeCityViruses(game);
        Set<String> citiesAffected = game.getCards().stream()
            .filter(card -> card.getDiscarded().equals(true) && card instanceof InfectionCard)
            .map(infectionCard -> ((InfectionCard) infectionCard).getNameCity())
            .collect(Collectors.toSet());
        assertEquals(
            6,
            citiesAffected.size()
        );
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize city viruses with correct number of viruses")
    public void shouldInitializeCityViruses_CorrectNumberOfViruses() {
        cityVirusService.initializeCityViruses(game);
        int viruses = game.getCards().stream()
            .filter(card -> card.getDiscarded().equals(true) && card instanceof InfectionCard)
            .map(infectionCard -> cityRepository.findCityByNameAndGame(((InfectionCard) infectionCard).getNameCity(), game))
            .flatMap(city -> city.getViruses().stream())
            .mapToInt(CityVirus::getQuantity).sum();
        assertEquals(
            12,
            viruses
        );
    }
    @Test
    @Transactional
    @Story("H14, as a player I want to see the infection cubes of a city so that the game state reflects the infection correctly")
    @Description("Should correctly add viruses to a city below the overflow threshold")
    void shouldAddVirusesToCity_BelowOverflowThreshold() {
        // Arrange
        City city = cityRepository.findAll().stream().findFirst().orElseThrow();
        Virus virus = virusService.findByColour(Colour.BLUE, game);
        game.setOutbreakLevel(0);
        gameRepository.save(game);

        // Act: Add viruses below the overflow threshold
        cityVirusService.addVirusesToCity(city, virus, 2, game,city);

        // Assert: Verify viruses added without overflow
        CityVirus cityVirus = cityVirusService.findCityVirus(city, virus);
        assertNotNull(cityVirus);
        assertEquals(2, cityVirus.getQuantity());
    }

    @Test
    @Transactional
    @Story("H14, as a player I want to see the infection cubes of a city so that the game state reflects the infection correctly")
    @Description("Should correctly handle overflow when adding viruses to a city")
    void shouldAddVirusesToCity_HandleOverflow() {
        // Arrange
        City city = cityRepository.findAll().stream().findFirst().orElseThrow();
        Virus virus = virusService.findByColour(Colour.BLUE, game);
        game.setOutbreakLevel(0);
        gameRepository.save(game);

        // Act: Add viruses below the overflow threshold
        cityVirusService.addVirusesToCity(city, virus, 2, game, city);

        // Act: Add more viruses to trigger overflow
        cityVirusService.addVirusesToCity(city, virus, 2, game, city);

        // Assert: Verify overflow occurred and outbreak level increased
        CityVirus cityVirus = cityVirusService.findCityVirus(city, virus);
        city.getConnectedCities().forEach(c->customAssertions.assertGreaterThanOrEqual(1,c.getViruses().stream().mapToInt(CityVirus::getQuantity).sum()));
        assertEquals(3, cityVirus.getQuantity());
        customAssertions.assertGreaterThanOrEqual(1, game.getOutbreakLevel());
    }

    @Test
    @Transactional
    @Story("H14, as a player I want to see the infection cubes of a city so that the game state reflects the infection correctly")
    @Description("Should correctly handle virus depletion when adding viruses to a city")
    void shouldAddVirusesToCity_HandleVirusDepletion() {
        // Arrange
        City city = cityRepository.findAll().stream().findFirst().orElseThrow();
        Virus virus = virusService.findByColour(Colour.BLUE, game);
        game.setOutbreakLevel(0);
        gameRepository.save(game);

        // Act: Add viruses below the overflow threshold
        cityVirusService.addVirusesToCity(city, virus, 2, game,city);

        // Act: Add more viruses to trigger overflow
        cityVirusService.addVirusesToCity(city, virus, 2, game,city);

        // Act: Try to add more viruses than available
        virus.setNumber(1); // Set only 1 virus cube left
        gameRepository.save(game);
        cityVirusService.addVirusesToCity(city, virus, 2, game,city);

        // Assert: Verify game ends due to virus depletion
        assertEquals(StatusGame.FINISHED, game.getStatus());
        assertFalse(game.getVictory());
    }
    @Test
    @Transactional
    @Story("H14, as a player I want to see the infection cubes of a city so that the game state reflects the infection correctly")
    @Description("Should lose match when outbreak level is maximum")
    void shouldLoseMatch_OutbreakLevelMaximum() {
        // Arrange
        game.setOutbreakLevel(3);
        gameRepository.save(game);
        City city = cityRepository.findAll().stream().findFirst().orElseThrow();
        // Act: Lose match
        cityVirusService.addVirusesToCity(city, virusService.findByColour(Colour.BLUE, game), 4, game,city);

        // Assert: Verify game ends due to outbreak level maximum
        assertEquals(StatusGame.FINISHED, game.getStatus());
        assertFalse(game.getVictory());
    }


    @Test
    @Transactional
    @Story("H17, as a player I want to remove infection cubes from a city")
    @Description("Should correctly remove viruses from a city, including handling cases where the quantity to remove exceeds the current number of viruses")
    public void shouldRemoveVirusesFromCity_HandleCasesCorrectly() {
        // Arrange
        City city = cityRepository.findAll().stream().findFirst().orElseThrow();
        Virus virus = virusService.findByColour(Colour.RED, game);
        cityVirusService.addVirusesToCity(city, virus, 3, game,city); // Add 3 viruses initially
        gameRepository.save(game);

        // Act: Remove fewer viruses than available
        cityVirusService.removeVirusesFromCity(city, 2, virus);

        // Assert: Verify 2 viruses are removed and 1 remains
        CityVirus cityVirus = cityVirusService.findCityVirus(city, virus);
        assertNotNull(cityVirus);
        assertEquals(1, cityVirus.getQuantity());

        // Act: Remove more viruses than available
        cityVirusService.removeVirusesFromCity(city, 3, virus);

        // Assert: Verify no viruses remain in the city
        cityVirus = cityVirusService.findCityVirus(city, virus);
        assertNotNull(cityVirus);
        assertEquals(0, cityVirus.getQuantity());

        // Act: Attempt to remove viruses from a city with zero viruses
        cityVirusService.removeVirusesFromCity(city, 1, virus);

        // Assert: Verify the game state remains unchanged
        assertEquals(0, cityVirus.getQuantity()); // Still 0 viruses in the city
        assertEquals(StatusGame.IN_PROGRESS, game.getStatus());
    }
}

