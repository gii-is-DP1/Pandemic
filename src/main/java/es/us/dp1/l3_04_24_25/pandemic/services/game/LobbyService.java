package es.us.dp1.l3_04_24_25.pandemic.services.game;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.*;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.game.LobbyDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.social.ChatMessage;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.cards.CardService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.TurnStage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class LobbyService {

    private final GameRepository gameRepository;
    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate;

    private final CardService cardService;
    private final GameService gameService;


    @Autowired
    public LobbyService(GameRepository gameRepository, UserService userService, SimpMessagingTemplate messagingTemplate, CardService cardService, GameService gameService) {
        this.gameRepository = gameRepository;
        this.userService = userService;
        this.messagingTemplate = messagingTemplate;
        this.cardService = cardService;
        this.gameService = gameService;
    }

    // repository queries

    public void save(Game game) {
        gameRepository.save(game);
    }

    @Transactional(readOnly = true)
    public Page<LobbyDTO> findPublicLobbies(Integer page, Integer size) {
        return gameRepository.findPublicLobbies(PageRequest.of(page, size)).map(gameService::mapLobbyToDTO);
    }

    @Transactional(readOnly = true)
    public Game findPublicLobbyById(Integer gameId) {
        return gameRepository.findLobbyByIdAndIsPrivateFalse(gameId)
            .orElseThrow(() -> new LobbyNotFoundException("Lobby not found"));
    }

    @Transactional(readOnly = true)
    public Game findPrivateLobbyById(Integer gameId) {
        return gameRepository.findLobbyByIdAndIsPrivateTrue(gameId)
            .orElseThrow(() -> new LobbyNotFoundException("Lobby not found"));
    }

    @Transactional(readOnly = true)
    public Game findPrivateLobbyByCodeLobby(String codeLobby) {
        return gameRepository.findPrivateLobbyByCodeLobby(codeLobby)
            .orElseThrow(() -> new LobbyNotFoundException("Lobby not found"));

    }

    @Transactional(readOnly = true)
    // Reutilizo el lobby dto para los finished games de un user
    public Page<LobbyDTO> findFinishedGamesByUser(Integer userId, Integer page, Integer size) {
        User user = userService.findUserNotDTO(userId);
        return user.getAuthority().getAuthority().equals("PLAYER")?gameRepository.findFinishedGamesByUser(user, PageRequest.of(page, size))
            .map(gameService::mapLobbyToDTO): gameRepository.findFinishedGames(PageRequest.of(page, size)).map(gameService::mapLobbyToDTO);
    }

    public List<Game> findLobbiesByUser(User user) { return gameRepository.findLobbiesByUser(user); }

    @Transactional(readOnly = true)
    public Page<LobbyDTO> findGamesInProgress( Integer userId,Integer page, Integer size) {
        User user = userService.findUserNotDTO(userId);
        return user.getAuthority().getAuthority().equals("PLAYER")?gameRepository.findGamesInProgressWhereUserIsFriend(user.getId(), PageRequest.of(page, size))
            .map(gameService::mapLobbyToDTO): gameRepository.findInProgressGames(PageRequest.of(page, size)).map(gameService::mapLobbyToDTO);
    }


    // lobby management
    @Transactional
    public void createLobby(Game game, Boolean isPrivate) {
        User currentUser = userService.findCurrentUser();
        if (!gameRepository.findLobbiesByUser(currentUser).isEmpty()) {
            throw new UserAlreadyInALobbyException("User is already in a lobby");
        }
        game.setStatus(StatusGame.LOBBY);
        game.setMatch(new ArrayList<>(List.of(currentUser)));
        game.setCreatorId(currentUser.getId());
        game.setIsPrivate(isPrivate);
        if(game.getIsPrivate()){
            String code=game.generateCodeLobby();
            game.setCodeLobby(code);
        }
        save(game);
        // Siempre envía la actualización al tema específico del lobby
        messagingTemplate.convertAndSend("/topic/lobby/" + game.getId(), game);
    }

    @Transactional
    public void joinLobby(Integer gameId) {
        if(!gameRepository.findLobbiesByUser(userService.findCurrentUser()).isEmpty()) {
            throw new UserAlreadyInALobbyException("User is already in a lobby");
        }
        Game game = gameRepository.findById(gameId)
            .orElseThrow(() -> new LobbyNotFoundException("Lobby not found"));
        if (game.getStatus() != StatusGame.LOBBY) {
            throw new GameIsNotALobbyException("Game is not a lobby");
        }
        if (game.getMatch().size() >= 4) {
            throw new LobbyFullException("Lobby is full");
        }
        game.getMatch().add(userService.findCurrentUser());
        save(game);
        // Envía la lista actualizada de lobbies a todos los suscriptores

        // Envía la actualización del lobby específico al topic correspondiente al gameId
        if (game.getIsPrivate()) {
            messagingTemplate.convertAndSend("/topic/lobby/" + gameId, gameService.mapLobbyToDTO(findPrivateLobbyById(gameId)));
        } else {
            messagingTemplate.convertAndSend("/topic/lobby/" + gameId, gameService.mapLobbyToDTO(findPublicLobbyById(gameId)));
        }


    }

    @Transactional
    public void leaveLobby(Integer gameId) {
        Game game = gameRepository.findById(gameId)
            .orElseThrow(() -> new LobbyNotFoundException("Lobby not found"));
        User currentUser = userService.findCurrentUser();

        if (game.getStatus() != StatusGame.LOBBY) {
            throw new GameIsNotALobbyException("Game is not a lobby");
        }
        if (!game.getMatch().contains(currentUser)) {
            throw new UserIsNotInTheLobbyException("User is not in the lobby");
        }

        removeUser(currentUser, game);
       if(game.getIsPrivate()){
           messagingTemplate.convertAndSend("/topic/lobby/" + game.getCodeLobby(), gameService.mapLobbyToDTO(game));
       }
       else{
           messagingTemplate.convertAndSend("/topic/lobby/"+ gameId, gameService.mapLobbyToDTO(game));
       }
    }

    @Transactional
    public void handleUserLogout(Integer userId) {
        User user = userService.findUserNotDTO(userId);
        List<Game> games = gameRepository.findByMatchContains(user);

        for (Game game : games) {
            if(game.getStatus().equals(StatusGame.IN_PROGRESS) || game.getStatus().equals(StatusGame.LOBBY)) {
                removeUser(user, game);

                if (game.getIsPrivate() && game.getStatus().equals(StatusGame.LOBBY)) {
                    messagingTemplate.convertAndSend("/topic/lobby/" + game.getCodeLobby(), gameService.mapLobbyToDTO(findPrivateLobbyById(game.getId())));
                } else if (!game.getIsPrivate() && game.getStatus().equals(StatusGame.LOBBY)) {
                    messagingTemplate.convertAndSend("/topic/lobby/" + game.getId(), gameService.mapLobbyToDTO(game));
                } else {
                    messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
                }
            }
        }
    }

    private void removeUser(User user, Game game) {
        if(game.getStatus().equals(StatusGame.IN_PROGRESS)) {
            resetCharacterIndicator(game, user.getCharacters().get(user.getCharacters().size()-1).getName());
            user.setCountGamesLeft(user.getCountGamesLeft() + 1);
            Character userCharacter = user.getCharacters().get(user.getCharacters().size()-1);
            userCharacter.getCards().forEach(card -> {
                card.setCharacter(null);
                card.setDiscarded(true);
                cardService.save(card);
                }
            );
            userCharacter.setGame(null);
            userCharacter.setUser(null);
            game.getCharacters().remove(userCharacter);
            game.getCharactersOrder().remove(userCharacter.getName());
            user.getCharacters().remove(userCharacter);
            userService.saveUserForGame(user);
            user.getStatistics().setLeftMatchesAverage((double) user.getCountGamesLeft() / user.getStatistics().getTotalMatches());
            gameService.saveStatisticsToAVoidCircularBeanDependency(user.getStatistics());
            game.getMessages().add(ChatMessage.of("System ", user.getUsername() + " has left the game", LocalDateTime.now().toString()));
            checkNumberOfPlayers(game);
            save(game);
            gameRepository.flush();

        }
        else if (game.getStatus().equals(StatusGame.LOBBY)) {
            game.getMatch().remove(user);
            if (game.getMatch().isEmpty()) {
                if (gameRepository.existsById(game.getId())) {
                    gameRepository.delete(game);
                    gameRepository.deleteMatchByGameId(game.getId());
                } else {
                    throw new IllegalArgumentException("Game not found with id: " + game.getId());
                }
            }
            else if (game.getCreatorId().equals(user.getId())) {
                game.setCreatorId(game.getMatch().get(0).getId());
                save(game);
            }
        }
    }
    @Transactional
    public void leaveGame(Integer gameId) {
        Game game = gameRepository.findById(gameId)
            .orElseThrow(() -> new GameNotFoundException("Game not found"));
        User currentUser = userService.findCurrentUser();

        if (game.getStatus() != StatusGame.IN_PROGRESS) {
            throw new GameIsNotALobbyException("Game is not in process");
        }
        if (!game.getMatch().contains(currentUser)) {
            throw new UserIsNotInTheLobbyException("User is not in the game");
        }
        // Eliminar al usuario de la partida
        removeUser(currentUser, game);

        // Si hay menos de 2 jugadores, termina la partida
        checkNumberOfPlayers(game);
        messagingTemplate.convertAndSend("/topic/match/" + gameId, gameService.mapToDTO(game));
    }
    private void checkNumberOfPlayers(Game game) {
        if (game.getCharactersOrder().size() < 2) {
            game.setStatus(StatusGame.FINISHED);
            game.setVictory(false);
            game.setEndTime(LocalDateTime.now());
            gameService.setTimePlayedNoCircularDependency(game);
            gameService.setWinMatchesNoCircularDependency(game);
            save(game);
        }
    }
    // metodos para reiniciar el turno en caso de que el jugador que se desconecto fuera el que tenia el turno
    private void resetCharacterIndicator(Game game, String characterName) {
        if(game.getCharactersOrder().get(game.getCharacterIndicator()).equals(characterName)){
            // SI era el ultimo character en el array de charactersOrder resta 1 al characterIndicator para no salirse del array
            if(game.getCharacterIndicator() == game.getCharactersOrder().size()-1){
                game.setCharacterIndicator(game.getCharacterIndicator()-1);
            }
            game.getCharactersOrder().remove(characterName);
            resetTurn(game);

        }
    }
    private void resetTurn(Game game){
        game.setActionsLeft(game.getCharactersOrder().get(game.getCharacterIndicator()).equals("Generalist") ? 5 : 4);
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        game.setCardsToSteal(2);
        game.setCardsInfectionCounter(0);
    }

}
