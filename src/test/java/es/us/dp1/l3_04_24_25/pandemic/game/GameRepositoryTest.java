package es.us.dp1.l3_04_24_25.pandemic.game;

import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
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
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
@DataJpaTest
@Epic("Game Management")
@Feature("Game Repository")
public class GameRepositoryTest {
    private Game game;
    private Game game2;
    private Game game3;
    @Autowired
    private GameRepository gameRepository;
    @BeforeEach
    void setUp() {
        game= new Game();
        game.setIsPrivate(true);
        game.setStatus(StatusGame.LOBBY);
        game.setName("Test game");
        game.setDifficulty(Difficulty.BEGINNER);
        game.setCodeLobby("1234");
        gameRepository.save(game);
        game2= new Game();
        game2.setIsPrivate(false);
        game2.setStatus(StatusGame.LOBBY);
        game2.setName("Test game2");
        game2.setDifficulty(Difficulty.BEGINNER);
        gameRepository.save(game2);
        game3= new Game();
        game3.setIsPrivate(false);
        game3.setStatus(StatusGame.FINISHED);
        game3.setDifficulty(Difficulty.STANDARD);
        game3.setName("Test game3");
        game3.setVictory(false);
        gameRepository.save(game3);
    }

    @Test
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should find games by victory status")
    void shouldFindByVictory() {
        Game game4= new Game();
        game4.setVictory(true);
        game4.setName("Test game4");
        game4.setDifficulty(Difficulty.BEGINNER);
        game4.setIsPrivate(false);
        gameRepository.save(game4);
        assertEquals(2, gameRepository.findByVictory(true).size());
        assertEquals(2, gameRepository.findByVictory(false).size());
    }

    @Test
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should find games by difficulty")
    void shouldFindByDifficulty() {
        assertEquals(2, gameRepository.findByDifficulty(Difficulty.BEGINNER).size());
        assertEquals(2, gameRepository.findByDifficulty(Difficulty.STANDARD).size());
    }

    @Test
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should find games by status")
    void shouldFindByStatus() {
        assertEquals(2, gameRepository.findByStatus(StatusGame.LOBBY).size());
        assertEquals(3, gameRepository.findByStatus(StatusGame.FINISHED).size());
    }

    @Test
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should find game by ID")
    void shouldFindById() {
        assertTrue(gameRepository.findById(game.getId()).isPresent());
    }

    @Test
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should count games by status")
    void shouldCountByStatus() {
        assertEquals(2, gameRepository.countByStatus(StatusGame.LOBBY));
        assertEquals(3, gameRepository.countByStatus(StatusGame.FINISHED));
    }

    @Test
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should count games by difficulty")
    void shouldCountByDifficulty() {
        assertEquals(2, gameRepository.countByDifficulty(Difficulty.BEGINNER));
        assertEquals(2, gameRepository.countByDifficulty(Difficulty.STANDARD));
    }

    @Test
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should find games by difficulty and status")
    void shouldFindByDifficultyAndStatus() {
        assertEquals(2, gameRepository.findByDifficultyAndStatus(Difficulty.BEGINNER, StatusGame.LOBBY).size());
        assertEquals(0, gameRepository.findByDifficultyAndStatus(Difficulty.BEGINNER, StatusGame.FINISHED).size());
        assertEquals(2, gameRepository.findByDifficultyAndStatus(Difficulty.STANDARD, StatusGame.FINISHED).size());
    }

    @Test
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should find private lobby by code")
    void shouldFindPrivateLobbyByCodeLobby() {
        assertTrue(gameRepository.findPrivateLobbyByCodeLobby(game.getCodeLobby()).isPresent());
    }

    @Test
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should find public lobby by ID and isPrivate false")
    void shouldFindLobbyByIdAndIsPrivateFalse() {
        assertTrue(gameRepository.findLobbyByIdAndIsPrivateFalse(game2.getId()).isPresent());
    }

    @Test
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should find private lobby by ID and isPrivate true")
    void shouldFindLobbyByIdAndIsPrivateTrue() {
        assertTrue(gameRepository.findLobbyByIdAndIsPrivateTrue(game.getId()).isPresent());
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should find game by ID and is in progress")
    void findGameByIdAndIsInProgress() {
        Game game4= new Game();
        game4.setStatus(StatusGame.IN_PROGRESS);
        game4.setName("Test game4");
        game4.setDifficulty(Difficulty.BEGINNER);
        game4.setIsPrivate(false);
        gameRepository.save(game4);
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should delete match by game ID")
    void shouldDeleteMatchByGameId() {
        gameRepository.deleteMatchByGameId(game.getId());
        assertNull(game.getMatch());
    }

    @Test
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should find lobbies by user")
    void findLobbiesByUser() {
        assertEquals(0, gameRepository.findLobbiesByUser(null).size());
    }
}
