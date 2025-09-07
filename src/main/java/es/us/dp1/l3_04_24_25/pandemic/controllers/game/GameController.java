package es.us.dp1.l3_04_24_25.pandemic.controllers.game;

import es.us.dp1.l3_04_24_25.pandemic.model.social.ChatMessage;
import es.us.dp1.l3_04_24_25.pandemic.model.city.CityDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.game.GameDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.game.LobbyDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.user.UserDTO;
import es.us.dp1.l3_04_24_25.pandemic.services.game.GameService;
import es.us.dp1.l3_04_24_25.pandemic.services.game.LobbyService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.LobbyNotFoundException;

import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.util.List;

@RestController
@RequestMapping("/api/v1/games")
@Tag(name="Matches",description = "The Maches management API")
public class GameController {

    private final LobbyService lobbyService;
    private final GameService gameService;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserService userService;
    private static final Logger logger = LoggerFactory.getLogger(GameService.class);

    @Autowired
    public GameController(GameService gameService, SimpMessagingTemplate messagingTemplate,
                          LobbyService lobbyService, UserService userService) {
        this.lobbyService = lobbyService;
        this.gameService = gameService;
        this.messagingTemplate = messagingTemplate;
        this.userService = userService;
    }


    @Operation(summary = "Get the public lobbies", description = "It sends a request to get the public lobbies",tags = {"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lobbies found", content = {@Content(schema = @Schema(implementation = LobbyDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @GetMapping("/lobbies")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Page<LobbyDTO>> getPublicLobbies(Integer page, Integer size) {
        Page<LobbyDTO> lobbies = lobbyService.findPublicLobbies(page, size);
        return new ResponseEntity<>(lobbies, HttpStatus.OK);
    }
    @Operation(summary = "Create a new lobby", description = "It sends a request to create a new lobby",tags = {"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Lobby created", content = {@Content(schema = @Schema(implementation = LobbyDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "400", description = "The content to create a lobby was incorrect", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "409", description = "User Already in a lobby", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    }
    )
    @PostMapping("/lobbies/new")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<LobbyDTO> createLobby(@RequestBody @Valid Game game) {
        logger.info("Creating lobby");
        lobbyService.createLobby(game, game.getIsPrivate());
        logger.info("Lobby created");

        return new ResponseEntity<>(gameService.mapLobbyToDTO(game), HttpStatus.CREATED);
    }
    @Operation(summary = "Join a lobby", description = "It sends a request to join a lobby",tags = {"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lobby joined", content = {@Content(schema = @Schema(implementation = LobbyDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "400", description = "The game is not a lobby or lobby is full", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "404", description = "Lobby not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "409", description = "User Already in a lobby", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    }
    )
    @PostMapping("/lobbies/{gameId}/join")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<LobbyDTO> joinLobby(@Parameter(description = "Id of the lobby to join") @PathVariable Integer gameId) {
        lobbyService.joinLobby(gameId);

        return new ResponseEntity<>(HttpStatus.OK);
    }
    @Operation(summary = "Leave a lobby", description = "It sends a request to leave a lobby",tags = {"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lobby left", content = {@Content(schema = @Schema(implementation = LobbyDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "400", description = "The game is not a lobby or user is not in the lobby", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "404", description = "Lobby not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    }
    )
    @PostMapping("/lobbies/{gameId}/leave")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<LobbyDTO> leaveLobby(@Parameter(description = "Id of the game to leave")@PathVariable Integer gameId) {
        lobbyService.leaveLobby(gameId);
        return new ResponseEntity<>(HttpStatus.OK);
    }
   @Operation(summary = "Start the game", description = "It sends a request to start the game",tags={"Matches"})
   @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Game started", content = {@Content(schema = @Schema(implementation = GameDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "400", description = "The game is not a lobby or it does not have the minimum amount of players to start the game", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "404", description = "Game not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
   @PostMapping("/lobbies/{gameId}/start")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<GameDTO> startGame(@Parameter(description = "Id of the game started")@PathVariable Integer gameId) {
        gameService.startGame(gameId);
        GameDTO game = gameService.findGameInProgressById(gameId);
       return new ResponseEntity<>(game, HttpStatus.OK);
    }
    @Operation(summary = "Join a private lobby", description = "It sends a request to join a private lobby",tags={"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lobby joined", content = {@Content(schema = @Schema(implementation = Integer.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "400", description = "The game is not a lobby or lobby is full", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "404", description = "Lobby not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "409", description = "User Already in a lobby", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @PostMapping("/lobbies/{codeLobby}/jn")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Integer> joinLobbyPrivate(@Parameter(description = "Code of the private lobby to join")@PathVariable String codeLobby) {
        try {
            logger.info("Esto es para saber que ha encontrado el game y funciona el game service1");
            Game game = lobbyService.findPrivateLobbyByCodeLobby(codeLobby);
            logger.info("Esto es para saber que ha encontrado el game y funciona el game service212 "+game.getId());
            lobbyService.joinLobby(game.getId());
            logger.info("Esto es para saber que ha encontrado el game y funciona el game service");
            return new ResponseEntity<>(game.getId(), HttpStatus.OK);
        } catch (LobbyNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    @Operation(summary = "Get a city", description = "It sends a request to get a city",tags={"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "City found", content = {@Content(schema = @Schema(implementation = CityDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "404", description = "City or game not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @GetMapping("/{gameId}/{cityId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<CityDTO> getCity( @Parameter(description = "Id of the game that the city belongs to") @PathVariable Integer gameId, @Parameter(description = "Id of the city asked") @PathVariable Integer cityId) {
        CityDTO city = gameService.findCityById(gameId, cityId);
        return new ResponseEntity<>(city, HttpStatus.OK);
    }

    @Operation(summary = "Get a game in progress", description = "It sends a request to get a game",tags={"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Game found", content = {@Content(schema = @Schema(implementation = GameDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "404", description = "Game not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @GetMapping("/{gameId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<GameDTO> getGame(@Parameter(description = "Id of the match in progress asked") @PathVariable Integer gameId) {
        GameDTO game = gameService.findGameInProgressById(gameId);

        messagingTemplate.convertAndSend("/topic/match/" + gameId, game);
        return new ResponseEntity<>(game, HttpStatus.OK);
    }

    @Operation(summary = "Send a new message in a game in progress", description = "It sends a request to send a new message",tags={"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Message sent", content = {@Content(schema = @Schema(implementation = GameDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "400", description = "The message is not in the correct format", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "404", description = "Game not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @ResponseStatus(HttpStatus.OK)
    @PostMapping("{gameId}/newMessage")
    public ResponseEntity<GameDTO> newMessage(@RequestBody @Valid ChatMessage message, @Parameter(description = "Id of the game to send the message to") @PathVariable Integer gameId) {
        gameService.saveMessage(message, gameId);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Operation(summary = "Get the finished games of a user", description = "It sends a request to get the finished games of a user",tags={"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Games found", content = {@Content(schema = @Schema(implementation = LobbyDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "404", description = "User not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @GetMapping("/finished/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Page<LobbyDTO>> getFinishedGames(@Parameter(description = "Id of the user to get it finished games") @PathVariable Integer userId,
                                                           @RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Page<LobbyDTO> game = lobbyService.findFinishedGamesByUser(userId, page, size);
        return new ResponseEntity<>(game, HttpStatus.OK);
    }
    @Operation(summary = "Get the games in progress ", description = "It sends a request to get the games  un progress",tags={"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Games found", content = {@Content(schema = @Schema(implementation = LobbyDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "404", description = "User not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @GetMapping("/progress/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Page<LobbyDTO>> getGamesInProgress(@Parameter(description = "Id of the user to get it games in progress") @PathVariable Integer userId,
                                                             @RequestParam(defaultValue = "0") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Page<LobbyDTO> game = lobbyService.findGamesInProgress(userId, page, size);
        return new ResponseEntity<>(game, HttpStatus.OK);
    }
    @Operation(summary = "Leave a game in progress", description = "It sends a request to leave a game in progress",tags={"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Game left", content = {@Content(schema = @Schema(implementation = LobbyDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "400", description = "The game is not in progress or user is not in the game", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "404", description = "Game not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @PostMapping("/progress/{gameId}/leave")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<String> leaveGameInProgress(@Parameter(description = "Id of the game to leave") @PathVariable Integer gameId) {
        lobbyService.leaveGame(gameId);
        return new ResponseEntity<>("Game leaved successfully",HttpStatus.OK);
    }
    @Operation(summary = "Set the player deck card visible", description = "It sends a request to set the player deck card visible",tags={"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Player deck card visible set", content = {@Content(schema = @Schema(implementation = GameDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "400", description = "The game is not in progress or user is not in the game", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "404", description = "Game not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @PostMapping("/progress/{gameId}/playerDeckCardVisible")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<GameDTO> setPlayerDeckCardVisible(@Parameter(description = "Id of the game to set the player deck card visible") @PathVariable Integer gameId) {
        gameService.setPlayerCardDeckVisible(gameId);
        GameDTO game = gameService.findGameInProgressById(gameId);
        return new ResponseEntity<>(game, HttpStatus.OK);
    }
    @Operation(summary = "Set the infection deck card visible", description = "It sends a request to set the infection deck card visible",tags={"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Infection deck card visible set", content = {@Content(schema = @Schema(implementation = GameDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "400", description = "The game is not in progress or user is not in the game", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "404", description = "Game not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @PostMapping("/progress/{gameId}/infectionDeckCardVisible")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<GameDTO> setInfectionDeckCardVisible(@Parameter(description = "Id of the game to set the infection deck card visible") @PathVariable Integer gameId) {
        gameService.setInfectionCardDeckVisible(gameId);
        GameDTO game = gameService.findGameInProgressById(gameId);
        return new ResponseEntity<>(game, HttpStatus.OK);
    }
    @Operation(summary = "Set the player deck card invisible", description = "It sends a request to set the player deck card invisible", tags = {"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Player deck card invisible set", content = {@Content(schema = @Schema(implementation = GameDTO.class), mediaType = "application/json")}),
        @ApiResponse(responseCode = "400", description = "The game is not in progress or user is not in the game", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "404", description = "Game not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @PostMapping("/progress/{gameId}/playerDeckCardInvisible")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<GameDTO> setPlayerDeckCardInvisible(@Parameter(description = "Id of the game to set the player deck card invisible") @PathVariable Integer gameId) {
        gameService.setPlayerCardDeckInvisible(gameId);
        GameDTO game = gameService.findGameInProgressById(gameId);
        return new ResponseEntity<>(game, HttpStatus.OK);
    }

    @Operation(summary = "Set the infection deck card invisible", description = "It sends a request to set the infection deck card invisible", tags = {"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Infection deck card invisible set", content = {@Content(schema = @Schema(implementation = GameDTO.class), mediaType = "application/json")}),
        @ApiResponse(responseCode = "400", description = "The game is not in progress or user is not in the game", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "404", description = "Game not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @PostMapping("/progress/{gameId}/infectionDeckCardInvisible")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<GameDTO> setInfectionDeckCardInvisible(@Parameter(description = "Id of the game to set the infection deck card invisible") @PathVariable Integer gameId) {
        gameService.setInfectionCardDeckInvisible(gameId);
        GameDTO game = gameService.findGameInProgressById(gameId);
        return new ResponseEntity<>(game, HttpStatus.OK);
    }
    @Operation(summary = "Get users in a game", description = "Get a list of users in a game by game ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Users found", content = @Content(schema = @Schema(implementation = UserDTO.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "Game not found", content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(schema = @Schema()))
    })
    @GetMapping("/{gameId}/users")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<List<UserDTO>> getUsersInGame(@Parameter(description = "ID of the game to retrieve users from") @PathVariable("gameId") Integer gameId) {
        Game game = gameService.findGameById(gameId);
        List<UserDTO> users = game.getMatch().stream()
            .map(userService::mapUserToUserDTO)
            .toList();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }
    @Operation(summary = "Find a lobby containing a user", description = "It sends a request to find a lobby that contains a specific user", tags = {"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lobby found", content = {@Content(schema = @Schema(implementation = LobbyDTO.class), mediaType = "application/json")}),
        @ApiResponse(responseCode = "404", description = "User or lobby not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @GetMapping("containsUser/{username}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<LobbyDTO> findLobbyContainsUser(@Parameter(description = "Name of the user to find the lobby for") @PathVariable String username) {
        LobbyDTO lobby = gameService.findLobbyContainsUser(username);
        return new ResponseEntity<>(lobby, HttpStatus.OK);
    }

    @Operation(summary = "Get the id for the game a user is currently in", description = "It sends a request to get the given user current game's id",tags = {"Matches"})
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Game found", content = {@Content(schema = @Schema(implementation = LobbyDTO.class),mediaType = "application/json")}),
        @ApiResponse(responseCode = "404", description = "Game not found", content = {@Content(schema = @Schema())}),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = {@Content(schema = @Schema())})
    })
    @GetMapping("/current-game/{username}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<String> getCurrentGame(@Parameter(description = "Name of the user to find the game for") @PathVariable String username) {
        String game = gameService.findGameByUser(username);
        return new ResponseEntity<>(game, HttpStatus.OK);
    }
}

