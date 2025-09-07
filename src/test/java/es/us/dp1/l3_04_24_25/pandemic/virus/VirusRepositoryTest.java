package es.us.dp1.l3_04_24_25.pandemic.virus;

import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.Virus;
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
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@Epic("Game Management")
@Feature("Virus Repository")
public class VirusRepositoryTest {
    @Autowired
    private VirusRepository virusRepository;
    @Autowired
    private GameRepository gameRepository;
    Virus virus = new Virus();
    Virus virus2 = new Virus();
    Game game = new Game();
    @BeforeEach
    void setUp() {
        virus.setColour(Colour.BLUE);
        virus.setNumber(10);
        virus.setDiscoveredCure(false);
        virus2.setNumber(20);
        virus2.setColour(Colour.RED);
        virus2.setDiscoveredCure(false);
        virusRepository.save(virus);
        game.setName("TestGame");
        game.setIsPrivate(false);
        game.setStatus(StatusGame.LOBBY);
        game.setDifficulty(Difficulty.BEGINNER);
        gameRepository.save(game);
        virus2.setGame(game);
        virusRepository.save(virus2);
    }

    @Test
    @Transactional
    @Story("H14, as a player I want the game to assign viruses to a game, so I can play.")
    @Description("Should find unassigned viruses")
    void findUnassignedViruses() {
        assertEquals(4, virusRepository.findUnassignedViruses().size());
    }

    @Test
    @Transactional
    @Story("H14, as a player I want the game to assign viruses to a game, so I can play.")
    @Description("Should find virus by colour and game")
    void findByColour() {
        Virus foundVirus = virusRepository.findByColour(Colour.RED, game);
        assertEquals(virus2.getId(), foundVirus.getId());
    }

    @Test
    @Transactional
    @Story("H14, as a player I want the game to assign viruses to a game, so I can play.")
    @Description("Should find viruses by game")
    void findByGame() {
        assertEquals(1, virusRepository.findByGame(game).size());
    }
}
