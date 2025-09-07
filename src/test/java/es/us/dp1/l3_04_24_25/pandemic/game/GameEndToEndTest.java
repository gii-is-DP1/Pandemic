package es.us.dp1.l3_04_24_25.pandemic.game;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;

import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
// Estos tests son de integracion, es decir, prueban la interacción entre varios componentes del sistema, en concreto game Controller y game Service.
@SpringBootTest
@AutoConfigureMockMvc
@Epic("Game Management")
@Feature("Game End to End Tests")
public class GameEndToEndTest {


    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private AuthoritiesService authService;


    @Autowired
    private UserService userService;

    private Game game;
    private User user1;

    @BeforeEach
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
        game.getMatch().add(user1);
        game.setCreatorId(user1.getId());
        gameRepository.save(game);
    }

    @Test
    @Transactional
    @Story("H09, as a player I want to be able to create a new lobby so I can play with other players")
    @Description("Should create a working lobby")
    void shouldCreateLobby() throws Exception {
        User user2=createUser();
        userService.saveUser(user2);
        userService.setCurrentUser(user2);
        // Realiza la petición POST y verifica la respuesta
        mockMvc.perform(post("/api/v1/games/lobbies/new")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Test Game 2\",\"difficulty\":\"BEGINNER\",\"isPrivate\":false}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Test Game 2"));

    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to join a lobby so I can play with other players")
    @Description("Should add user to the lobby")
    void shouldJoinLobby() throws Exception {
        Integer gameId = game.getId();
        User user2=createUser();
        userService.saveUser(user2);
        userService.setCurrentUser(user2);
        mockMvc.perform(post("/api/v1/games/lobbies/" + gameId + "/join"))
            .andExpect(status().isOk());
    }

    @Test
    @Transactional
    @Story("H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should delete player from the lobby they're in")
    void shouldLeaveLobby() throws Exception {
        Integer gameId = game.getId();
        User user2=createUser();
        userService.saveUser(user2);
        userService.setCurrentUser(user2);
        game.getMatch().add(user2);
        gameRepository.save(game);
        mockMvc.perform(post("/api/v1/games/lobbies/" + gameId + "/leave"))
            .andExpect(status().isOk());
    }
    @Test
    @Transactional
    @Story("H09, as a player I want to be able to create a new lobby so I can play with other players")
    @Description("Should not create a lobby because the user's already in one")
    void shouldNotCreateLobbyUserAlreadyInLobby() throws Exception {
        User user2 = createUser();
        userService.saveUser(user2);
        userService.setCurrentUser(user2);
        game.getMatch().add(user2);
        gameRepository.save(game);

        mockMvc.perform(post("/api/v1/games/lobbies/new")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Test Game 2\",\"difficulty\":\"BEGINNER\",\"isPrivate\":false}"))
            .andExpect(status().isConflict());
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to join a lobby so I can play with other players")
    @Description("Should not add user to the lobby because the lobby couldn't be found")
    void shouldNotJoinLobbyGameNotFound() throws Exception {
        User user2 = createUser();
        userService.saveUser(user2);
        userService.setCurrentUser(user2);

        mockMvc.perform(post("/api/v1/games/lobbies/999/join"))
            .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to join a lobby so I can play with other players")
    @Description("Should not add user to the lobby because it's no longer a lobby")
    void shouldNotJoinLobbyGameIsNotALobby() throws Exception {
        User user2 = createUser();
        userService.saveUser(user2);
        userService.setCurrentUser(user2);
        game.setStatus(StatusGame.IN_PROGRESS);
        gameRepository.save(game);

        mockMvc.perform(post("/api/v1/games/lobbies/" + game.getId() + "/join"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to join a lobby so I can play with other players")
    @Description("Should not add user to the lobby because they're already in it")
    void shouldNotJoinLobbyUserAlreadyInLobby() throws Exception {
        User user2 = createUser();
        userService.saveUser(user2);
        userService.setCurrentUser(user2);
        game.getMatch().add(user2);
        gameRepository.save(game);

        mockMvc.perform(post("/api/v1/games/lobbies/" + game.getId() + "/join"))
            .andExpect(status().isConflict());
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to join a lobby so I can play with other players")
    @Description("Should not add user to the lobby because it's already at max capacity")
    void shouldNotJoinLobbyLobbyFull() throws Exception {
        User user2 = createUser();
        userService.saveUser(user2);
        User user3 = createUser();
        user3.setUsername("Maria");
        userService.saveUser(user3);
        User user4 = createUser();
        user4.setUsername("Juan");
        userService.saveUser(user4);
        User user5 = createUser();
        user5.setUsername("Paco");
        userService.saveUser(user5);
        game.getMatch().add(user3);
        game.getMatch().add(user4);
        game.getMatch().add(user5);
        gameRepository.save(game);
        userService.setCurrentUser(user2);

        mockMvc.perform(post("/api/v1/games/lobbies/" + game.getId() + "/join"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @Story("H10, as a player I want to be able to join a lobby so I can play with other players")
    @Description("Should not add user to the lobby because the user's not logged in")
    void shouldNotJoinLobbyUserNotLoggedIn() throws Exception {
        mockMvc.perform(post("/api/v1/games/lobbies/" + game.getId() + "/join"))
            .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @Story("H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should not remove user from the lobby because the lobby couldn't be found")
    void shouldNotLeaveLobbyGameNotFound() throws Exception {
        User user2 = createUser();
        userService.saveUser(user2);
        userService.setCurrentUser(user2);

        mockMvc.perform(post("/api/v1/games/lobbies/999/leave"))
            .andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    @Story("H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should not remove user to the lobby because it's no longer a lobby")
    void shouldNotLeaveLobbyGameIsNotALobby() throws Exception {
        User user2 = createUser();
        userService.saveUser(user2);
        userService.setCurrentUser(user2);
        game.setStatus(StatusGame.IN_PROGRESS);
        gameRepository.save(game);

        mockMvc.perform(post("/api/v1/games/lobbies/" + game.getId() + "/leave"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @Story("H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should not remove user to the lobby because it's the user's not in the lobby")
    void shouldNotLeaveLobbyUserNotInLobby() throws Exception {
        User user2 = createUser();
        userService.saveUser(user2);
        userService.setCurrentUser(user2);

        mockMvc.perform(post("/api/v1/games/lobbies/" + game.getId() + "/leave"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @Transactional
    @Story("H11, as a player I want to be able to leave a lobby so I don´t disturb other players if I don´t want to play or remove the lobby if I was the only player")
    @Description("Should not remove user to the lobby because the user's not logged in")
    void shouldNotLeaveLobbyUserNotLoggedIn() throws Exception {
        mockMvc.perform(post("/api/v1/games/lobbies/" + game.getId() + "/leave"))
            .andExpect(status().isNotFound());
    }
    private User  createUser() {
        User user2 = new User();
        user2.setUsername("Pepe");
        user2.setPassword("password");
        user2.setAuthority(authService.findByAuthority("PLAYER"));
        return user2;
    }
}
