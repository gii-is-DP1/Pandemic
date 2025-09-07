package es.us.dp1.l3_04_24_25.pandemic.game;

import es.us.dp1.l3_04_24_25.pandemic.controllers.game.WebSocketGameController;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.*;
import es.us.dp1.l3_04_24_25.pandemic.model.game.LobbyDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.services.game.LobbyService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.game.GameService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import io.qameta.allure.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureTestDatabase
@Epic("Game Management")
@Feature("Game Service")
public class GameServiceTest {

    @Autowired
    private GameService gameService;
    @Autowired
    private LobbyService lobbyService;
    @Autowired
    private GameRepository gameRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private AuthoritiesService authService;
    @Autowired
    private WebSocketGameController webSocketGameController;
    @MockBean
    private SimpMessagingTemplate messagingTemplate;

    private Game game;
    private User user1;
    private User user2;
    @BeforeEach
    @Step("Set up game and user")
     void setUp() {
        game = new Game();
        game.setName("Test Game");
        game.setDifficulty(Difficulty.BEGINNER);
        game.setIsPrivate(false);
        game.setStatus(StatusGame.LOBBY);
        game.setMatch(new ArrayList<>());

        user1 = new User();
        user1.setUsername("Sam");
        user1.setPassword("password");
        Authorities auth = authService.findByAuthority("PLAYER");
        user1.setAuthority(auth);
        userService.saveUser(user1);
        user2 = new User();
        user2.setUsername("Paco");
        user2.setPassword("password");
        user2.setAuthority(auth);
        userService.saveUser(user2);
        game.getMatch().add(user1);
        game.getMatch().add(user2);
        game.setCreatorId(user1.getId());

        gameRepository.save(game);
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should list public lobbies")
    void shouldListPublicLobbies() {
        List<LobbyDTO> lobbies = lobbyService.findPublicLobbies(0, 10).getContent();
        Assertions.assertEquals(1, lobbies.size());
        Assertions.assertEquals(gameService.mapLobbyToDTO(game).getId(), lobbies.get(0).getId());
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should find public lobby by id")
    void shouldFindPublicLobbyById() {
        Game foundGame = lobbyService.findPublicLobbyById(game.getId());
        Assertions.assertEquals(game, foundGame);
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to: 1. See the list of public lobbies so I can join one. 2. Join a private lobby using a code. 3. List the games in progress of my friends so I can spectate them. 4. See my finished games so I can view the result.")
    @Description("Should not find public lobby by id")
    void shouldNotFindPublicLobbyById() {
        assertThrows(LobbyNotFoundException.class, () -> lobbyService.findPublicLobbyById(999));
    }

    @Test
    @Transactional
    @Story("H09, as a player I want to be able to create a new lobby so I can play with other players")
    @Description("Should create a new lobby")
    void shouldCreateLobby() {
        User user2 = createUser("Pepe");
        userService.saveUser(user2);
        Game game2 = new Game();
        game2.setName("Test Game 2");
        game2.setDifficulty(Difficulty.BEGINNER);
        game2.setIsPrivate(false);
        userService.setCurrentUser(user2);
        lobbyService.createLobby(game2, false);
        Assertions.assertEquals(StatusGame.LOBBY, game2.getStatus());
        Assertions.assertEquals(user2, game2.getMatch().get(0));
    }

    @Test
    @Transactional
    @Story("H09, as a player I want to be able to create a new lobby so I can play with other players")
    @Description("Should not create a lobby when user is already in a lobby")
    void shouldNotCreateLobbyUserAlreadyInLobby() {
        Game game2 = new Game();
        game2.setName("Test Game 2");
        game2.setDifficulty(Difficulty.BEGINNER);
        game2.setIsPrivate(false);
        userService.setCurrentUser(user1);
        assertThrows(UserAlreadyInALobbyException.class, () -> lobbyService.createLobby(game2, false));
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to join a lobby so I can play with other players")
    @Description("Should join a lobby")
    void shouldJoinLobby() {
        User user2 = createUser("Pepe");
        userService.saveUser(user2);
        userService.setCurrentUser(user2);
        lobbyService.joinLobby(game.getId());
        Assertions.assertEquals(3, game.getMatch().size());
        Assertions.assertEquals(user2, game.getMatch().get(2));
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to join a lobby so I can play with other players")
    @Description("Should not join a lobby when game is not found")
    void shouldNotJoinLobbyGameNotFound() {
        User user2 = createUser("Pepe");
        userService.saveUser(user2);
        userService.setCurrentUser(user2);
        assertThrows(LobbyNotFoundException.class, () -> lobbyService.joinLobby(999));
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to join a lobby so I can play with other players")
    @Description("Should not join a lobby when game is not a lobby")
    void shouldNotJoinLobbyGameIsNotALobby() {
        User user2 = createUser("Pepe");
        userService.saveUser(user2);
        userService.setCurrentUser(user2);
        game.setStatus(StatusGame.IN_PROGRESS);
        gameRepository.save(game);
        assertThrows(GameIsNotALobbyException.class, () -> lobbyService.joinLobby(game.getId()));
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to join a lobby so I can play with other players")
    @Description("Should not join a lobby when user is already in a lobby")
    void shouldNotJoinLobbyUserAlreadyInLobby() {
        User user2 = createUser("Pepe");
        userService.setCurrentUser(user2);
        game.getMatch().add(user2);
        gameRepository.save(game);
        assertThrows(UserAlreadyInALobbyException.class, () -> lobbyService.joinLobby(game.getId()));
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to join a lobby so I can play with other players")
    @Description("Should not join a lobby when lobby is full")
    void shouldNotJoinLobbyLobbyFull() {
        User user3 = createUser("Maria");
        User user4 = createUser("Juan");
        User user5 = createUser("Manolo");
        userService.saveUser(user3);
        userService.saveUser(user4);
        userService.saveUser(user5);
        game.getMatch().add(user3);
        game.getMatch().add(user4);
        gameRepository.save(game);
        userService.setCurrentUser(user5);
        assertThrows(LobbyFullException.class, () -> lobbyService.joinLobby(game.getId()));
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to join a lobby so I can play with other players")
    @Description("Should not join a lobby when user is not logged in")
    void shouldNotJoinLobbyUserNotLoggedIn() {
        assertThrows(ResourceNotFoundException.class, () -> lobbyService.joinLobby(game.getId()));
    }

    @Test
    @Transactional
    @Story("H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should leave a lobby and not eliminate the lobby")
    void shouldLeaveLobbyAndNotEliminateLobby() {
        User user2 = createUser("Pepe");
        userService.setCurrentUser(user2);
        game.getMatch().add(user2);
        gameRepository.save(game);
        lobbyService.leaveLobby(game.getId());
        Assertions.assertEquals(2, game.getMatch().size());
        Assertions.assertEquals(1, gameRepository.findPublicLobbies(PageRequest.of(0, 10)).getContent().size());
    }

    @Test
    @Transactional
    @Story("H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should leave a lobby and eliminate the lobby")
    void shouldLeaveLobbyAndEliminateLobby() {
        userService.setCurrentUser(user1);
        lobbyService.leaveLobby(game.getId());
        userService.setCurrentUser(user2);
        lobbyService.leaveLobby(game.getId());
        Assertions.assertEquals(0, gameRepository.findPublicLobbies(PageRequest.of(0,10)).getContent().size());
    }

    @Test
    @Transactional
    @Story("H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should leave a lobby and set another user as creator")
    void shouldLeaveLobbyAndSetOtherCreator() {
        userService.setCurrentUser(user1);
        lobbyService.leaveLobby(game.getId());
        Optional<Game> foundGame = gameRepository.findById(game.getId());
        assertTrue(foundGame.isPresent());
        Assertions.assertEquals(user2.getId(), foundGame.get().getCreatorId());
    }

    @Test
    @Transactional
    @Story("H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should not leave a lobby when game is not found")
    void shouldNotLeaveLobbyGameNotFound() {
        userService.setCurrentUser(user1);
        Integer gameId = game.getId();
        lobbyService.leaveLobby(game.getId());
        userService.setCurrentUser(user2);
        lobbyService.leaveLobby(game.getId());
        assertThrows(LobbyNotFoundException.class, () -> lobbyService.leaveLobby(gameId));
    }

    @Test
    @Transactional
    @Story("H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should not leave a lobby when game is not a lobby")
    void shouldNotLeaveLobbyGameIsNotALobby() {
        userService.setCurrentUser(user1);
        game.setStatus(StatusGame.IN_PROGRESS);
        gameRepository.save(game);
        assertThrows(GameIsNotALobbyException.class, () -> lobbyService.leaveLobby(game.getId()));
    }

    @Test
    @Transactional
    @Story("H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should not leave a lobby when user is not in the lobby")
    void shouldNotLeaveLobbyUserNotInLobby() {
        User user2 = createUser("Pepe");
        userService.saveUser(user2);
        userService.setCurrentUser(user2);
        assertThrows(UserIsNotInTheLobbyException.class, () -> lobbyService.leaveLobby(game.getId()));
    }

    @Test
    @Transactional
    @Story("H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should not leave a lobby when user is not logged in")
    void shouldNotLeaveLobbyUserNotLoggedIn() {
        assertThrows(ResourceNotFoundException.class, () -> lobbyService.leaveLobby(game.getId()));
    }

    @Test
    @Transactional
    @Story("H03, as a player I want to be able to logout, leaving the lobby where I was so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should leave a lobby when user logs out")
    void shouldLeaveLobbyWhenUserLogout() {
        User user2 = createUser("Pepe");
        game.getMatch().add(user2);
        gameRepository.save(game);
        lobbyService.handleUserLogout(user1.getId());
        Assertions.assertEquals(2, game.getMatch().size());
    }

    @Test
    @Transactional
    @Story("H03, as a player I want to be able to logout, leaving the lobby where I was so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should leave and eliminate a lobby when user logs out")
    void shouldLeaveAndEliminateLobbyWhenUserLogout() {
        lobbyService.handleUserLogout(user1.getId());
        lobbyService.handleUserLogout(user2.getId());
        Assertions.assertEquals(0, gameRepository.findPublicLobbies(PageRequest.of(0,10)).getContent().size());
    }

    @Test
    @Transactional
    @Story("H03, as a player I want to be able to logout, leaving the lobby where I was so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should leave a lobby and inform WebSocket")
    void shouldLeaveLobbyAndInformWebSocket() {
        User user2 = createUser("Pepe");
        userService.setCurrentUser(user2);
        game.getMatch().add(user2);
        gameRepository.save(game);

        lobbyService.leaveLobby(game.getId());

        // Verify the correct arguments are passed
        verify(messagingTemplate, times(1)).convertAndSend(eq("/topic/lobby/" + game.getId()), any(LobbyDTO.class));
    }

    @Test
    @Transactional
    @Story("H03, as a player I want to be able to logout, leaving the lobby where I was so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should handle user logout and inform WebSocket")
    void shouldHandleUserLogoutAndInformWebSocket() {
        User user2 = createUser("Pepe");
        game.getMatch().add(user2);
        gameRepository.save(game);

        lobbyService.handleUserLogout(user1.getId());
        verify(messagingTemplate, times(1)).convertAndSend(eq("/topic/lobby/" + game.getId()), any(LobbyDTO.class));
    }


    @Step("Create a new user with username {username}")
    private User createUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("password");
        user.setAuthority(authService.findByAuthority("PLAYER"));
        return user;
    }

    // game initialization tests
    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize game and not be null")
    public void shouldInitializeGame_NotNull() {
        gameService.initializeGame(game);
        Assertions.assertNotNull(game);
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize Atlanta characters and not be empty")
    public void shouldInitializeAtlantaCharacters_NotEmpty() {
        gameService.initializeGame(game);
        assertFalse(game.getCityByName("Atlanta")
            .getCharacters()
            .isEmpty()
        );
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize Atlanta characters with all characters")
    public void shouldInitializeAtlantaCharacters_AllCharacters() {
        gameService.initializeGame(game);
        Assertions.assertEquals(
            // characters in Atlanta
            game.getCityByName("Atlanta")
                .getCharacters()
                .size(),
            // total number of characters
            game.getCharacters().size()
        );
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize infection level and not be null")
    public void shouldInitializeInfection_NotNull() {
        gameService.initializeGame(game);
        Assertions.assertNotNull(game.getInfectionLevel());
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize outbreak level and not be null")
    public void shouldInitializeOutbreak_NotNull() {
        gameService.initializeGame(game);
        Assertions.assertNotNull(game.getOutbreakLevel());
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize infection level with correct value")
    public void shouldInitializeInfection_CorrectLevel() {
        gameService.initializeGame(game);
        Assertions.assertEquals(
            "1",
            game.getInfectionLevel().toString()
        );
    }

    @Test
    @Transactional
    @Story("H13, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize outbreak level with correct value")
    public void shouldInitializeOutbreak_CorrectLevel() {
        gameService.initializeGame(game);
        Assertions.assertEquals(
            "0",
            game.getOutbreakLevel().toString()
        );
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize victory and be null")
    public void shouldInitializeVictory_Null() {
        gameService.initializeGame(game);
        assertNull(game.getVictory());
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize turns and not be null")
    public void shouldInitializeTurns_NotNull() {
        gameService.initializeGame(game);
        Assertions.assertNotNull(game.getCharacters());
    }

    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize turn indicator and not be null")
    public void shouldInitializeTurnIndicator_NotNull() {
        gameService.initializeGame(game);
        Assertions.assertNotNull(game.getCharacterIndicator());
    }
    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize turn indicator and update it correctly")
    public void shouldInitializeTurnIndicator_CorrectValue() {
        // add new user to game so that there is more than 1 player
        User user2 = new User();
        user2.setUsername("wkhvreryiv");
        user2.setPassword("password");
        user2.setAuthority(authService.findByAuthority("PLAYER"));
        userService.saveUser(user2);
        game.getMatch().add(user2);
        gameService.initializeGame(game);
        Assertions.assertEquals("0",
            game.getCharacterIndicator().toString());
    }
    @Test
    @Transactional
    @Story("H14, as the creator of a lobby I want to be able to initialize a game so I can start playing")
    @Description("Should initialize turn stage and not be null")
    public void shouldInitializeTurnStage_NotNull() {
        gameService.initializeGame(game);
        Assertions.assertNotNull(game.getTurnStage());
    }
}
