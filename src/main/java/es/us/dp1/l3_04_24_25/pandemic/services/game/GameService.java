package es.us.dp1.l3_04_24_25.pandemic.services.game;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.*;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.city.CityDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.game.LobbyDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Statistics;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.VirusDTO;
import es.us.dp1.l3_04_24_25.pandemic.services.cards.CardService;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.social.ChatMessage;
import es.us.dp1.l3_04_24_25.pandemic.model.game.GameDTO;
import es.us.dp1.l3_04_24_25.pandemic.repositories.social.ChatMessageRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityVirusService;
import es.us.dp1.l3_04_24_25.pandemic.services.statistic.StatisticsService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import es.us.dp1.l3_04_24_25.pandemic.services.virus.VirusService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.AbilityService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.CharacterService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.TurnStage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GameService {

    private final GameRepository gameRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final CardService cardService;
    private final VirusService virusService;
    private final CityVirusService cityVirusService;
    private final CityService cityService;
    private final AbilityService abilityService;
    private final CharacterService characterService;
    private final ChatMessageRepository chatMessageRepository;
    private final UserService userService;
    private final StatisticsService statisticsService;

    @Autowired
    public GameService(GameRepository gameRepository, SimpMessagingTemplate messagingTemplate,
                       CharacterService characterService, CardService cardService, VirusService virusService,
                       CityVirusService cityVirusService, CityService cityService, AbilityService abilityService,
                       ChatMessageRepository chatMessageRepository, UserService userService, StatisticsService statisticsService) {
        this.gameRepository = gameRepository;
        this.messagingTemplate = messagingTemplate;
        this.cardService = cardService;
        this.virusService = virusService;
        this.cityVirusService = cityVirusService;
        this.cityService = cityService;
        this.abilityService = abilityService;
        this.characterService = characterService;
        this.chatMessageRepository = chatMessageRepository;
        this.userService = userService;
        this.statisticsService = statisticsService;
    }


// REPOSITORY QUERIES

    public void save(Game game) {
        gameRepository.save(game);
    }

    @Transactional(readOnly = true)
    public Game findGameById(Integer gameId) {
        return gameRepository.findById(gameId)
            .orElseThrow(() -> new GameNotFoundException("Game not found"));
    }

    @Transactional
    public CityDTO findCityById(Integer gameId, Integer cityId) {
        Game game = gameRepository.findById(gameId)
            .orElseThrow(() -> new GameNotFoundException("Game not found"));
        City cityTo = game.getCities().stream()
            .filter(city -> city.getId().equals(cityId))
            .findFirst()
            .orElseThrow(() -> new CityNotFoundException("City not found"));
        return cityService.mapCityToDTO(cityTo);
    }

    @Transactional(readOnly = true)
    public GameDTO findGameInProgressById(Integer gameId) {
        Game game = gameRepository.findGameByIdAndIsInProgress(gameId).orElseThrow(() -> new ResourceNotFoundException("Game not found"));
        return mapToDTO(game);
    }

    @Transactional(readOnly = true)
    public String findGameByUser(String username) {
        String redirect = null;
        User user = userService.findUser(username);
        Game game = gameRepository.findGameByUser(user)
            .orElseThrow(() -> new GameNotFoundException("Game not found"));
        if (game.getStatus().equals(StatusGame.IN_PROGRESS))
            redirect = "/game/" + game.getId();
        else if (game.getStatus().equals(StatusGame.LOBBY))
            redirect = "/lobbies/" + game.getId();

        return redirect;
    }


// INITIALIZING

    // method thought to be used at the start of each turn to set how many actions the character has
    public void initializeTurns(Game game) {
        String character = game.getCharactersOrder().get(game.getCharacterIndicator());
        if (character.equals("Generalist")) game.setActionsLeft(5);
        else game.setActionsLeft(4);
        save(game);
    }

    public void initializeGame(Game game) {
        try{
            game.setStatus(StatusGame.IN_PROGRESS);
            game.setStartTime(LocalDateTime.now());
            save(game);

            // initialize cities and graph for the game
            cityService.initializeGameCities(game);
            save(game);
            cityService.initializeGameCitiesGraph(game);
            save(game);

            // initialize characters
            characterService.initializeCharacters(game);
            save(game);
            abilityService.initializeAbilities(game);
            save(game);

            // initialize cards
            cardService.initializeCards(game);
            save(game);

            // initialize viruses
            virusService.initializeViruses(game);
            save(game);
            cityVirusService.initializeCityViruses(game);
            save(game);
            game.setInfectionLevel(1); // Si es 1 o 2 se roban 2 de infeccion, 3 si es 3 y 4 si es 4
            game.setOutbreakLevel(0);

            // initialize game settings
            game.setQuietNightActive(false);

            // initialize turns
            game.setCharactersOrder(characterService.getCharacterOrder(game).stream().map(Character::getName).collect(Collectors.toList()));
            game.setCharacterIndicator(0);
            save(game);

            initializeTurns(game);
            game.setTurnStage(TurnStage.PLAYER_ACTIONS);
            save(game);
        } catch (Exception e) {
            // Log the exception and rethrow it or handle it as needed
            System.err.println("Error initializing game: " + e.getMessage());
            e.printStackTrace();
            throw e; // Rethrow the exception if you want to propagate it
        }
    }



//DTOs

    public GameDTO mapToDTO(Game game){
        GameDTO dto = new GameDTO();
        dto.setId(game.getId());
        dto.setName(game.getName());
        dto.setStartTime(game.getStartTime());
        dto.setEndTime(game.getEndTime());
        dto.setCreatorId(game.getCreatorId());
        dto.setMessages(game.getMessages());
        dto.setStatus(game.getStatus());
        dto.setIsPrivate(game.getIsPrivate());
        dto.setCodeLobby(game.getCodeLobby());
        dto.setIsVictory(game.getVictory());
        dto.setDifficulty(game.getDifficulty());
        dto.setQuietNightActive(game.getQuietNightActive());
        dto.setInfectionLevel(game.getInfectionLevel());
        dto.setOutbreakLevel(game.getOutbreakLevel());
        dto.setCities(game.getCities().stream().map(cityService::mapCityToDTO).collect(Collectors.toSet()));
        dto.setCards(game.getCards().stream()
            .filter(card -> card.getCharacter() == null)
            .map(cardService::mapCardToDTO)
            .collect(Collectors.toList()));
        dto.setCharacters(game.getCharacters().stream().map(characterService::mapCharacterToDTO).collect(Collectors.toList()));
        dto.setCharacterIndicator(game.getCharacterIndicator());
        dto.setActionsLeft(game.getActionsLeft());
        dto.setTurnStage(game.getTurnStage());
        List<VirusDTO> viruses = virusService.findByGame(game).stream().map(virusService::mapCityToDTO).toList();
        dto.setViruses(viruses);
        dto.setCharactersOrder(new ArrayList<>(game.getCharactersOrder()));
        dto.setPlayerCardDeckVisible(game.getPlayerDeckCardVisible());
        dto.setInfectionCardDeckVisible(game.getInfectionDeckCardVisible());
        return dto;
    }
    public LobbyDTO mapLobbyToDTO(Game game){
        LobbyDTO dto = new LobbyDTO();
        dto.setId(game.getId());
        dto.setName(game.getName());
        dto.setCreatorId(game.getCreatorId());
        dto.setIsPrivate(game.getIsPrivate());
        dto.setCodeLobby(game.getCodeLobby());
        dto.setStatus(game.getStatus());
        dto.setDifficulty(game.getDifficulty());
        dto.setMatch(game.getMatch().stream().map(User::getUsername).collect(Collectors.toList()));
        dto.setVictory(game.getVictory());
        dto.setDuration(game.getDuration());
        dto.setStartTime(game.getStartTime());
        dto.setEndTime(game.getEndTime());
        return dto;
    }


// GAME STAGES AND FUNCTIONING

    @Transactional
    public void startGame(Integer gameId) {
        Game game = gameRepository.findById(gameId)
            .orElseThrow(() -> new LobbyNotFoundException("Lobby not found"));

        if (game.getStatus() != StatusGame.LOBBY) {
            throw new GameIsNotALobbyException("Game is not a lobby");
        }

        initializeGame(game);
        setInitialStatistics(game);
        messagingTemplate.convertAndSend("/topic/lobby/" + gameId, mapLobbyToDTO(game));
    }
    private void setInitialStatistics(Game game){
        for(User user : game.getMatch()) {
            statisticsService.setTotalMatches(user);
            statisticsService.setInitialPlayerDeckCardsDrawn(user);
            statisticsService.setCharactersAverage(user);
            statisticsService.setFirstAndLastTurn(game, user);
            statisticsService.setDifficultyMostPlayed(user);
            statisticsService.saveStatistics(user.getStatistics());
        }
    }
    @Transactional
    public void saveMessage(ChatMessage message, Integer gameId) {
        Game game = gameRepository.findById(gameId).orElseThrow(()->new ResourceNotFoundException("Game not found"));
        if (game != null) {
            chatMessageRepository.save(message);
            game.getMessages().add(message);
            gameRepository.save(game);
            GameDTO gameDTO = mapToDTO(game);

            messagingTemplate.convertAndSend("/topic/match/" + gameId, gameDTO);
        }
    }
    public Character actualCharacterTurn(Game game){
        return game.getCharacters().stream()
            .filter(character -> character.getName().equals(game.getCharactersOrder().get(game.getCharacterIndicator())))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("Character not found"));
    }
    // Thought to be used before stealing cards so all the players can see the cards
    @Transactional
    public void setPlayerCardDeckVisible(Integer gameId){
        Game game = gameRepository.findById(gameId).orElseThrow(()->new ResourceNotFoundException("Game not found"));
        game.setPlayerDeckCardVisible(true);
        save(game);
        messagingTemplate.convertAndSend("/topic/match/" + game.getId(), mapToDTO(game));
    }
    @Transactional
    public void setInfectionCardDeckVisible(Integer gameId){
        Game game = gameRepository.findById(gameId).orElseThrow(()->new ResourceNotFoundException("Game not found"));
        game.setInfectionDeckCardVisible(true);
        save(game);
        messagingTemplate.convertAndSend("/topic/match/" + game.getId(), mapToDTO(game));
    }
    @Transactional
    public void setPlayerCardDeckInvisible(Integer gameId){
        Game game = gameRepository.findById(gameId).orElseThrow(()->new ResourceNotFoundException("Game not found"));
        game.setPlayerDeckCardVisible(false);
        save(game);
        messagingTemplate.convertAndSend("/topic/match/" + game.getId(), mapToDTO(game));
    }
    @Transactional
    public void setInfectionCardDeckInvisible(Integer gameId){
        Game game = gameRepository.findById(gameId).orElseThrow(()->new ResourceNotFoundException("Game not found"));
        game.setInfectionDeckCardVisible(false);
        save(game);
        messagingTemplate.convertAndSend("/topic/match/" + game.getId(), mapToDTO(game));
    }

// VICTORY

    public void markGameAsVictory(Game game) {
        game.setVictory(true);
        game.setStatus(StatusGame.FINISHED);
        game.setEndTime(LocalDateTime.now());
        gameRepository.save(game);
        statisticsService.setTimePlayed(game);
        statisticsService.setWinMatches(game);
    }
    public void saveStatisticsToAVoidCircularBeanDependency(Statistics statistics){
        statisticsService.saveStatistics(statistics);
    }
    // Como action service tira de game service y este de statistics service, se haran aqui los metodos de statistics service que necesiten de game service para evitar dependencias circulares
    public void setRemovedVirusesNoCircularDependency(User user, Integer quantity){
        statisticsService.setRemovedViruses(user, quantity);
        statisticsService.saveStatistics(user.getStatistics());
    }
    public void setTimesMovedNeighbouringCityNoCircularDependency(User user){
        statisticsService.setTimesMovedNeighbouringCity(user);
        statisticsService.saveStatistics(user.getStatistics());
    }
    public void setTimesDirectFlightNoCircularDependency(User user){
        statisticsService.setTimesDirectFlight(user);
        statisticsService.saveStatistics(user.getStatistics());
    }
    public void setTimesCharterFlightNoCircularDependency(User user){
        statisticsService.setTimesCharterFlight(user);
        statisticsService.saveStatistics(user.getStatistics());
    }
    public void setVaccinesDiscoveredNoCircularDependency(User user){
        statisticsService.setVaccinesDiscovered(user);
        statisticsService.saveStatistics(user.getStatistics());
    }
    public void setCardsDiscardedNoCircularDependency(User user){
        statisticsService.setCardsDiscarded(user);
        statisticsService.saveStatistics(user.getStatistics());
    }
    public void setCardsExchangedNoCircularDependency(User user){
        statisticsService.setCardsExchanged(user);
        statisticsService.saveStatistics(user.getStatistics());
    }
    public void setPlayersMovedNoCircularDependency(User user){
        statisticsService.setPlayersMoved(user);
        statisticsService.saveStatistics(user.getStatistics());
    }
    public void setCityCardsPlayedNoCircularDependency(User user, Integer quantity){
        statisticsService.setCityCardsPlayed(user, quantity);
        statisticsService.saveStatistics(user.getStatistics());
    }
    public void setEventCardsPlayedNoCircularDependency(User user){
        statisticsService.setEventCardsPlayed(user);
        statisticsService.saveStatistics(user.getStatistics());
    }
    public void setCorrespondentTypeOfCardDrawnNoCircularDependency(User user, Card card){
        statisticsService.setCorrespondentTypeOfCardDrawn(user, card);
        statisticsService.saveStatistics(user.getStatistics());
    }
    public void setTimePlayedNoCircularDependency(Game game){
        statisticsService.setTimePlayed(game);
    }
    public void setWinMatchesNoCircularDependency(Game game){
        statisticsService.setWinMatches(game);
    }
    @Transactional(readOnly = true)
    public LobbyDTO findLobbyContainsUser(String username){
        User user = userService.findUser(username);
        Game game = gameRepository.findLobbiesByUser(user).stream().findFirst().orElseThrow();
        return mapLobbyToDTO(game);

    }
}
