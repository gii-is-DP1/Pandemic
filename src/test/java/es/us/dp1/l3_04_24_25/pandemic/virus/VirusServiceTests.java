package es.us.dp1.l3_04_24_25.pandemic.virus;

import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.Virus;
import es.us.dp1.l3_04_24_25.pandemic.repositories.virus.VirusRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.virus.VirusService;
import io.qameta.allure.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;


@SpringBootTest
@AutoConfigureTestDatabase
@Epic("Game Management")
@Feature("Virus Service")
public class VirusServiceTests {

    @Autowired
    private VirusService virusService;
    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private VirusRepository virusRepository;

    private Game game;

    @BeforeEach
    @Step("Set up game")
    void setUp() {
        game = new Game();
        game.setName("Game");
        game.setDifficulty(Difficulty.STANDARD);
        game.setIsPrivate(false);

        gameRepository.save(game);
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize viruses and not be null")
    void shouldInitializeViruses_NotNull() {
        virusService.initializeViruses(game);
        Assertions.assertNotNull(virusRepository.findByGame(game));
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize viruses with correct number of viruses")
    void shouldInitializeViruses_CorrectNumberOfViruses() {
        virusService.initializeViruses(game);
        Assertions.assertEquals(3, virusRepository.findByGame(game).size());
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize viruses and not be cured")
    void shouldInitializeViruses_NotCure() {
        virusService.initializeViruses(game);
        boolean discoveredCures = false;
        for (Virus virus : virusRepository.findByGame(game)) {
            discoveredCures = discoveredCures || virus.getDiscoveredCure();
        }
        Assertions.assertFalse(discoveredCures);
    }

}
