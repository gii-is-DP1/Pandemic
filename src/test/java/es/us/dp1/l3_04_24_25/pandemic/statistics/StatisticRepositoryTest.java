package es.us.dp1.l3_04_24_25.pandemic.statistics;

import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.repositories.statistic.StatisticsRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityVirusService;
import es.us.dp1.l3_04_24_25.pandemic.services.game.GameService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
@AutoConfigureTestDatabase
@Epic("Statistics Management")
@Feature("Statistics Repository")
public class StatisticRepositoryTest {
    @Autowired
    private StatisticsRepository statisticsRepository;
    @Autowired
    private GameService gameService;
    @Autowired
    private UserService userService;
    @Autowired
    private AuthoritiesService authService;
    @Autowired
    private CityVirusService cityVirusService;
    private Game game;
    private User user1;
    private User user2;
    private Game game2;
    @BeforeEach
    public void setUp() {
        user1 = new User();
        user1.setUsername("Paco");
        user1.setPassword("password");
        Authorities auth = authService.findByAuthority("PLAYER");
        user1.setAuthority(auth);
        userService.saveUser(user1);
        user2 = new User();
        user2.setUsername("Pepe");
        user2.setPassword("password");
        user2.setAuthority(auth);
        userService.saveUser(user2);
        game = new Game();
        game.setName("test game");
        game.setDifficulty(Difficulty.HEROIC);
        game.setStatus(StatusGame.LOBBY);
        game.setIsPrivate(false);
        game.setMatch(new ArrayList<>(List.of(user1, user2)));
        game.setCreatorId(user1.getId());
        gameService.save(game);
        game2 = new Game();
        game2.setName("test game 2");
        game2.setDifficulty(Difficulty.HEROIC);
        game2.setStatus(StatusGame.LOBBY);
        game2.setIsPrivate(false);
        game2.setMatch(new ArrayList<>(List.of(user1, user2)));
        game2.setCreatorId(user1.getId());
        gameService.save(game2);
    }
    @Test
    @Transactional
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should find average times correspondent character by user")
    void shouldFindAverageTimesCorrespondentCharacterByUser() {
        gameService.startGame(game.getId());
        gameService.startGame(game2.getId());
        selectQueryByCharacter(user1);
        selectQueryByCharacter(user2);
    }

    @Test
    @Transactional
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should find most played difficulty by user")
    void shouldFindMostPlayedDifficultyByUser() {
        gameService.startGame(game.getId());
        gameService.startGame(game2.getId());
        Game game3 = createGameToTestDifficultyQuery(Difficulty.BEGINNER);
        gameService.startGame(game3.getId());
        Game game4 = createGameToTestDifficultyQuery(Difficulty.STANDARD);
        gameService.startGame(game4.getId());
        assertEquals(Difficulty.HEROIC, statisticsRepository.findMostPlayedDifficultyByUser(user1.getId()).get(0));
    }

    @Test
    @Transactional
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should find average win rate by user")
    void shouldFindAverageWinRateByUser() {
        gameService.startGame(game.getId());
        gameService.startGame(game2.getId());
        gameService.markGameAsVictory(game);
        cityVirusService.loseMatch(game2);
        assertEquals(0.5, statisticsRepository.findAverageWinRateByUser(user1.getId()));
        assertEquals(0.5, statisticsRepository.findAverageWinRateByUser(user2.getId()));
    }
    private void selectQueryByCharacter(User user){
        switch (user.getCharacters().get(user.getCharacters().size()-1).getName()){
            case "Generalist":
                assertEquals(user.getCharacters().get(0).getName().equals("Generalist")? 1:0.5, statisticsRepository.findAverageTimesGeneralistByUser(user.getId()));
                break;
            case "Medic":
                assertEquals(user.getCharacters().get(0).getName().equals("Medic")? 1:0.5, statisticsRepository.findAverageTimesMedicByUser(user.getId()));
                break;
            case "Researcher":
                assertEquals(user.getCharacters().get(0).getName().equals("Researcher")? 1:0.5, statisticsRepository.findAverageTimesResearcherByUser((user.getId())));
                break;
            case "Dispatcher":
                assertEquals(user.getCharacters().get(0).getName().equals("Dispatcher")? 1:0.5, statisticsRepository.findAverageTimesDispatcherByUser(user.getId()));
                break;
        }
    }
    private Game createGameToTestDifficultyQuery(Difficulty difficulty){
        Game game3 = new Game();
        game3.setName("test game");
        game3.setDifficulty(difficulty);
        game3.setStatus(StatusGame.LOBBY);
        game3.setIsPrivate(false);
        game3.setMatch(new ArrayList<>(List.of(user1, user2)));
        game3.setCreatorId(user1.getId());
        gameService.save(game3);
        return game3;
    }
}
