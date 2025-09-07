package es.us.dp1.l3_04_24_25.pandemic.controllers.game;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.LobbyNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.game.GameDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.game.LobbyDTO;
import es.us.dp1.l3_04_24_25.pandemic.services.game.GameService;
import es.us.dp1.l3_04_24_25.pandemic.services.game.LobbyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.util.List;

@Controller
public class WebSocketGameController {
    private final GameService gameService;
    private final SimpMessagingTemplate messagingTemplate;
    private final LobbyService lobbyService;

    private final Logger logger = LoggerFactory.getLogger(WebSocketGameController.class);
    @Autowired
    public WebSocketGameController(GameService gameService, SimpMessagingTemplate messagingTemplate,
                                   LobbyService lobbyService) {
        this.gameService = gameService;
        this.messagingTemplate = messagingTemplate;
        this.lobbyService = lobbyService;
    }

    @MessageMapping("/lobbies/find")
    public void findLobby(@Payload Integer gameId) {
        Game lobby;
        try {
            lobby = lobbyService.findPublicLobbyById(gameId); // Para lobbies públicos
        } catch (LobbyNotFoundException e) {
            lobby = lobbyService.findPrivateLobbyById(gameId); // Alternativa para lobbies privados
        }
        // Envía el lobby al canal correspondiente
        messagingTemplate.convertAndSend("/topic/lobby/" + gameId, gameService.mapLobbyToDTO(lobby));
    }

    @MessageMapping("/lobbies/private")
    public void findLobbyPrivate(@Payload String codeLobby) {
        Game lobby = lobbyService.findPrivateLobbyByCodeLobby(codeLobby);

        // Envía el lobby al topic específico para ese gameId
        messagingTemplate.convertAndSend("/topic/lobby/" + codeLobby, gameService.mapLobbyToDTO(lobby));
    }
    @MessageMapping("/matches/find/{gameId}")
    public GameDTO findGame(@DestinationVariable Integer gameId) {
        GameDTO game;
        game = gameService.findGameInProgressById(gameId);
        // Envía el lobby al canal correspondiente
        messagingTemplate.convertAndSend("/topic/match/" + gameId, game);
        return game;
    }
}
