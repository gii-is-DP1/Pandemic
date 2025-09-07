package es.us.dp1.l3_04_24_25.pandemic.characters;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.BadRequestException;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CityCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CrisisCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EventCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.infectionCard.InfectionCard;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.character.MoveCityRequestDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.city.CityVirus;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.Virus;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.cards.CardService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.ActionService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.MoveCityRequestService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityVirusService;
import es.us.dp1.l3_04_24_25.pandemic.services.game.GameService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.CharacterService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import es.us.dp1.l3_04_24_25.pandemic.services.virus.VirusService;
import es.us.dp1.l3_04_24_25.pandemic.util.ActionResponse;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.*;
import io.qameta.allure.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureTestDatabase
@Epic("Game Management")
@Feature("Action Service")
public class ActionServiceTest {

    @Autowired
    private ActionService actionService;

    @Autowired
    private GameService gameService;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private CityService cityService;

    @Autowired
    private CharacterService characterService;

    @Autowired
    private MoveCityRequestService moveCityRequestService;

    @Autowired
    private UserService userService;

    @Autowired
    private CardService cardService;

    @Autowired
    private AuthoritiesService authService;

    @Autowired
    private VirusService virusService;

    private Game game;
    private Game game2;
    @Autowired
    private CityVirusService cityVirusService;

    @BeforeEach
    @Step("Set up game and initialize cities, characters, and abilities")
    void setUp() {
        // Crear un juego nuevo
        game = new Game();
        game.setName("Test Game");
        game.setDifficulty(Difficulty.BEGINNER);
        game.setIsPrivate(false);
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        game.setActionsLeft(4);
        game.setMatch(new ArrayList<>());
        game.setCharacterIndicator(0);
        User user1 = new User();
        user1.setUsername("Sam");
        user1.setPassword("password");
        Authorities auth = authService.findByAuthority("PLAYER");
        user1.setAuthority(auth);
        userService.saveUser(user1);
        game.getMatch().add(user1);
        User user2 = new User();
        user2.setUsername("Pepe");
        user2.setPassword("password");
        user2.setAuthority(auth);
        userService.saveUser(user2);
        game.getMatch().add(user2);
        game.setStatus(StatusGame.IN_PROGRESS);
        gameService.save(game);

        // Create second game to test vaccine creation
        game2 = new Game();
        game2.setName("Game2");
        game2.setStatus(StatusGame.LOBBY);
        game2.setDifficulty(Difficulty.STANDARD);
        game2.setIsPrivate(false);
        game2.setMatch(new ArrayList<>());
        gameService.save(game2);
        game2.setCreatorId(user1.getId());
        game2.getMatch().add(user1);
        game2.getMatch().add(user2);
        gameService.save(game2);
        gameService.initializeGame(game2);

        // Inicializar ciudades y grafo del juego
        cityService.initializeGameCities(game);
        cityService.initializeGameCitiesGraph(game);

        //Inicializar viruses
        virusService.initializeViruses(game);

        // Inicializar personajes y asociarlos a ciudades
        characterService.initializeCharacters(game);
        game.getCharactersOrder().addAll(game.getCharacters().stream().map(Character::getName).toList());
        gameService.save(game);
        //Añadir cartas a jugador
        cardService.initializeCards(game);
    }

    private Game createGameToTestStealingCards() {
        Game game2 = new Game();
        game2.setName("Test Game 2");
        game2.setDifficulty(Difficulty.STANDARD);
        game2.setIsPrivate(false);
        game2.setStatus(StatusGame.LOBBY);
        game2.setMatch(new ArrayList<>());

        User user3 = new User();
        user3.setUsername("Alice");
        user3.setPassword("password");
        Authorities auth = authService.findByAuthority("PLAYER");
        user3.setAuthority(auth);
        userService.saveUser(user3);
        game2.getMatch().add(user3);

        User user4 = new User();
        user4.setUsername("Bob");
        user4.setPassword("password");
        user4.setAuthority(auth);
        userService.saveUser(user4);
        game2.getMatch().add(user4);

        gameRepository.save(game2);
        gameService.initializeGame(game2);
        return game2;
    }

    private Game createHeroicGameToTestStealingCards() {
        Game game2 = new Game();
        game2.setName("Test Game 2");
        game2.setDifficulty(Difficulty.HEROIC);
        game2.setIsPrivate(false);
        game2.setStatus(StatusGame.LOBBY);
        game2.setMatch(new ArrayList<>());

        User user3 = new User();
        user3.setUsername("Alice");
        user3.setPassword("password");
        Authorities auth = authService.findByAuthority("PLAYER");
        user3.setAuthority(auth);
        userService.saveUser(user3);
        game2.getMatch().add(user3);

        User user4 = new User();
        user4.setUsername("Bob");
        user4.setPassword("password");
        user4.setAuthority(auth);
        userService.saveUser(user4);
        game2.getMatch().add(user4);

        gameRepository.save(game2);
        gameService.initializeGame(game2);
        return game2;
    }

    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should successfully move character to a neighboring city")
    void shouldMoveToNeighboringCity_Success() {
        Character character = getTestCharacter();
        City neighborCity = getNeighborCity(character);

        ActionResponse response = actionService.moveCharacterNeighbourCity(character.getId(), neighborCity.getName(), game);

        assertTrue(response.isSuccess());
        assertEquals("character_moved", response.getStatus());
        assertEquals("Personaje movido con éxito a " + neighborCity.getName() + ".", response.getMessage());
        assertEquals(neighborCity, character.getActualCity());
        assertEquals(3, game.getActionsLeft());
    }

    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should fail to move character if not a neighboring city")
    void shouldFailToMoveToNonNeighborCity() {
        Character character = getTestCharacter();
        City nonNeighborCity = getNonNeighborCity();

        ActionResponse response = actionService.moveCharacterNeighbourCity(character.getId(), nonNeighborCity.getName(), game);

        assertFalse(response.isSuccess());
        assertEquals("non_neighbour_city", response.getStatus());
        assertEquals("La ciudad no es vecina.", response.getMessage());
        assertNotEquals(nonNeighborCity.getName(), character.getActualCity().getName());
        assertEquals(4, game.getActionsLeft());
    }

    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should successfully initiate movement using a matching city card and await destination selection")
    void shouldInitiateMoveToAnyCityUsingCardMatchingOrigin_Success() {
        Character character = getTestCharacter();
        City currentCity = character.getActualCity();

        // Asegurarse de que el personaje tenga la CityCard correspondiente a su ciudad de origen
        CityCard card = new CityCard();
        card.setBack("ruta/a/la/imagen/del/reverso.jpg");
        card.setImage("ruta/a/la/imagen/del/frente.jpg");
        card.setName(currentCity.getName());
        card.setGame(character.getGame());
        card.setCharacter(character);
        card.setDiscarded(false);
        cardService.save(card);
        character.getCards().add(card);
        characterService.save(character);

        card.setCharacter(character);
        cardService.save(card);
        character.getCards().add(card);
        characterService.save(character);

        // La ciudad de origen coincide con el nombre de la carta
        String originCityName = character.getActualCity().getName();

        ActionResponse response = actionService.moveToCityFlying(character.getId(), originCityName, game, card.getId());

        // Verificar la respuesta
        assertTrue(response.isSuccess());
        assertEquals("waiting_for_destination", response.getStatus());

        // Verificar que el estado del personaje está esperando la selección de destino
        Character updatedCharacter = characterService.findById(character.getId());
        assertTrue(updatedCharacter.getAwaitingCitySelection());
        assertEquals(card.getId(), updatedCharacter.getCardSelectedForFlight());

        //Verificar que el personaje no ha consumido acciones todavía
        assertEquals(4, game.getActionsLeft());
    }

    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should successfully initiate movement using the current city card and then confirm destination selection")
    void shouldMoveToAnyCityUsingCardMatchingOrigin_Success() {
        Character character = getTestCharacter();
        City currentCity = character.getActualCity();
        City destinationCity = getAnyDestinationCityExcluding(currentCity);

        // Crear y asignar una CityCard que coincide con la ciudad actual del personaje
        CityCard cityCard = new CityCard();
        cityCard.setBack("ruta/a/la/imagen/del/reverso.jpg");
        cityCard.setImage("ruta/a/la/imagen/del/frente.jpg");
        cityCard.setName(currentCity.getName());
        cityCard.setGame(character.getGame());
        cityCard.setCharacter(character);
        cityCard.setDiscarded(false);
        cardService.save(cityCard);
        character.getCards().add(cityCard);
        characterService.save(character);

        // Paso 1: Iniciar la acción de mover a cualquier ciudad usando la carta actual
        ActionResponse initiateResponse = actionService.moveToCityFlying(character.getId(), currentCity.getName(), game, cityCard.getId());

        // Verificar la respuesta del inicio
        assertTrue(initiateResponse.isSuccess());
        assertEquals("waiting_for_destination", initiateResponse.getStatus());
        assertEquals("Selecciona la ciudad de destino.", initiateResponse.getMessage());

        // Verificar que el estado del personaje está esperando la selección de destino
        Character updatedCharacter = characterService.findById(character.getId());
        assertTrue(updatedCharacter.getAwaitingCitySelection());
        assertEquals(cityCard.getId(), updatedCharacter.getCardSelectedForFlight());

        // Paso 2: Confirmar la selección de destino
        ActionResponse confirmResponse = actionService.confirmFlightDestination(character.getId(), destinationCity.getName(), game);

        // Verificar la respuesta de la confirmación
        assertTrue(confirmResponse.isSuccess());
        assertEquals("character_moved", confirmResponse.getStatus());

        // Verificar que el personaje ahora está en la ciudad de destino
        Character finalCharacter = characterService.findById(character.getId());
        assertEquals(destinationCity, finalCharacter.getActualCity());
        assertFalse(finalCharacter.getAwaitingCitySelection());
        assertNull(finalCharacter.getCardSelectedForFlight());

        // Verificar que las acciones restantes se han decrementado
        assertEquals(3, game.getActionsLeft());
    }

    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should successfully initiate movement using the current city card and then confirm destination selection")
    void shouldMoveToCityMatchingCard_Success() {
        Character character = getTestCharacter();
        City currentCity = character.getActualCity();
        City destinationCity = getAnyDestinationCityExcluding(currentCity);

        // Crear y asignar una CityCard que coincide con la ciudad actual del personaje
        CityCard cityCard = new CityCard();
        cityCard.setBack("ruta/a/la/imagen/del/reverso.jpg");
        cityCard.setImage("ruta/a/la/imagen/del/frente.jpg");
        cityCard.setName(destinationCity.getName());
        cityCard.setGame(character.getGame());
        cityCard.setCharacter(character);
        cityCard.setDiscarded(false);
        cardService.save(cityCard);
        character.getCards().add(cityCard);
        characterService.save(character);

        // Iniciar la acción de mover a la ciudad usando la carta que coincida
        ActionResponse response = actionService.moveToCityFlying(character.getId(), currentCity.getName(), game, cityCard.getId());

        // Verificar la respuesta de la confirmación
        assertTrue(response.isSuccess());
        assertEquals("character_moved", response.getStatus());

        // Verificar que el personaje ahora está en la ciudad de destino
        Character finalCharacter = characterService.findById(character.getId());
        assertEquals(destinationCity, finalCharacter.getActualCity());

        // Verificar que las acciones restantes se han decrementado
        assertEquals(3, game.getActionsLeft());
    }

    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should fail to initiate movement without the required city card")
    void shouldFailToInitiateMoveWithoutCard() {
        Character character = getTestCharacter();

        // Asegurarse de que la ciudad de origen del personaje no coincida con el nombre de la carta
        String originCityName = character.getActualCity().getName();

        CityCard cardInHand = (CityCard) character.getCards().stream().filter(
            c -> c instanceof CityCard).findFirst().orElseThrow();

        //Eliminar la carta de la mano del personaje para que no pueda usarla
        character.getCards().remove(cardInHand);

        ActionResponse response = actionService.moveToCityFlying(character.getId(), originCityName, game, cardInHand.getId());

        // Verificar la respuesta
        System.out.println(originCityName);
        System.out.println(response.toString());
        assertFalse(response.isSuccess());
        assertEquals("unable_to_move", response.getStatus());

        // Verificar que el estado del personaje no ha cambiado
        Character updatedCharacter = characterService.findById(character.getId());
        assertFalse(updatedCharacter.getAwaitingCitySelection());
        assertNull(updatedCharacter.getCardSelectedForFlight());

        // Verificar que las acciones restantes no se han decrementado
        assertEquals(4, game.getActionsLeft());
    }

    // Helper methods to retrieve test data
    private Character getTestCharacter() {
        return game.getCharacters().get(0);
    }

    private Character getSecondTestCharacter() {
        return game.getCharacters().get(1);
    }

    private City getNeighborCity(Character character) {
        return character.getActualCity().getConnectedCities().get(0);
    }

    private City getNonNeighborCity() {
        return game.getCities().stream()
            .filter(city -> !characterService.findById(getTestCharacter().getId())
                .getActualCity()
                .getConnectedCities()
                .contains(city))
            .findFirst()
            .orElseThrow();
    }

    private City getAnyDestinationCityExcluding(City excludedCity) {
        return game.getCities().stream()
            .filter(city -> !city.equals(excludedCity))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("No se encontró una ciudad de destino válida"));
    }

    @Test
    @Transactional
    @Story("H17, as a player I want to remove infection cubes from a city")
    @Description("Debería remover virus exitosamente de la ciudad actual del personaje")
    void shouldRemoveVirusesSuccessfully() {
        Character character = getTestCharacter();

        // Asegurarse de que la ciudad del personaje coincide con la ciudad del virus y que la ciudad tiene virus
        City city = game.getCities().stream().filter(c -> c.getName().equals(character.getActualCity().getName())).findFirst().orElseThrow();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        if(city.getViruses().isEmpty()) {
            cityVirusService.addVirus(city, virus, 3);
        }

        CityVirus cityVirus = city.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        // Ejecutar el método a probar
        ActionResponse response = actionService.removeCityViruses(character.getId(), cityVirus.getVirus().getId(), game, city.getName());

        // Verificaciones
        assertTrue(response.isSuccess());
        assertEquals("virus_removed", response.getStatus());
        assertEquals("Virus eliminados con éxito", response.getMessage());

        if(character.getName().equals("Medic")) {
            assertEquals(0, cityVirus.getQuantity());
        }
        else {
            assertEquals(2, cityVirus.getQuantity());
        }
    }

    @Test
    @Transactional
    @Story("H17, as a player I want to remove infection cubes from a city")
    @Description("Debería retornar un error si el personaje no está en la ciudad correcta")
    void shouldReturnErrorWhenCharacterNotInCity() {
        Character character = getTestCharacter();

        // Asegurarse de que la ciudad del personaje no coincide con la ciudad del virus y que la ciudad tiene virus
        Set<City> cities = game.getCities();
        City city = cities.stream().filter(c -> !c.getName().equals(character.getActualCity().getName())).findFirst().orElseThrow();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        if(city.getViruses().isEmpty()) {
            cityVirusService.addVirus(city, virus, 3);
        }

        CityVirus cityVirus = city.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        // Ejecutar el método a probar
        ActionResponse response = actionService.removeCityViruses(character.getId(), cityVirus.getVirus().getId(), game, city.getName());

        // Verificaciones
        assertFalse(response.isSuccess());
        assertEquals("not_in_city", response.getStatus());
        assertEquals("El personaje no está en la ciudad correcta", response.getMessage());
        assertEquals(3, cityVirus.getQuantity());
    }

    @Test
    @Transactional
    @Story("H17, as a player I want to remove infection cubes from a city")
    @Description("Debería retornar un error si no hay suficientes virus en la ciudad")
    void shouldReturnErrorWhenNoVirusesInCity() {
        Character character = getTestCharacter();

        // Asegurarse de que la ciudad del personaje no coincide con la ciudad del virus y que la ciudad tiene virus
        Set<City> cities = game.getCities();
        City city = cities.stream().filter(c -> c.getName().equals(character.getActualCity().getName())).findFirst().orElseThrow();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        if(city.getViruses().isEmpty()) {
            cityVirusService.addVirus(city, virus, 0);
        }

        CityVirus cityVirus = city.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        // Ejecutar el método a probar
        ActionResponse response = actionService.removeCityViruses(character.getId(), cityVirus.getVirus().getId(), game, city.getName());

        // Verificaciones
        assertFalse(response.isSuccess());
        assertEquals("no_viruses", response.getStatus());
        assertEquals("No hay virus de este tipo en la ciudad", response.getMessage());
        assertEquals(0, cityVirus.getQuantity());
    }

    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should create a vaccine for a city virus")
    void shouldCreateVaccine() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        modifyCards(actualCharacterTurn);
        actionService.makeVaccine(actualCharacterTurn, Colour.BLUE);
        Virus virus = virusService.findByColour(Colour.BLUE, game2);
        assertEquals(
            0, actualCharacterTurn.getCards().stream().filter(c-> c instanceof CityCard && ((CityCard) c).getColour().equals(Colour.BLUE)).toList().size()
        );
        assertTrue(
            virus.getDiscoveredCure()
        );
    }

    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should create vaccine for a city virus, and should win the game")
    void shouldCreateVaccineAndWinGame() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        modifyCards(actualCharacterTurn);
        Virus redVirus = virusService.findByColour(Colour.RED, game2);
        Virus yellowVirus = virusService.findByColour(Colour.YELLOW, game2);
        List<Virus> viruses = new ArrayList<>(List.of(redVirus, yellowVirus));
        viruses.forEach(virus->{
            virus.setDiscoveredCure(true);
            virusService.save(virus);
        });
        actionService.makeVaccine(actualCharacterTurn, Colour.BLUE);
        assertTrue(game2.getVictory());
    }

    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should not  create a vaccine for a city virus, not in possession of the necessary cards")
    void shouldNotCreateVaccineNotEnoughCards() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        BadRequestException exception = assertThrows(BadRequestException.class, ()-> actionService.makeVaccine(actualCharacterTurn, Colour.BLUE));
        assertEquals("You need 4 cards of the same colour to make a vaccine", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should not  create a vaccine for a city virus, not in Atlanta")
    void shouldNotCreateVaccineNotInAtlanta() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        modifyCards(actualCharacterTurn);
        actualCharacterTurn.setActualCity(game2.getCityByName("Tegucigalpa"));
        characterService.save(actualCharacterTurn);
        BadRequestException exception = assertThrows(BadRequestException.class, () ->actionService.makeVaccine(actualCharacterTurn, Colour.BLUE));
        assertEquals("You must be in Atlanta to make a vaccine", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should not  create a vaccine for a city virus, vaccine already discovered")
    void shouldNotCreateVaccineVaccineDiscovered() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        modifyCards(actualCharacterTurn);
        actionService.makeVaccine(actualCharacterTurn, Colour.BLUE);
        BadRequestException exception = assertThrows(BadRequestException.class, () -> actionService.makeVaccine(actualCharacterTurn, Colour.BLUE));
        assertEquals("The vaccine for this virus has already been discovered", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should not  create a vaccine for a city virus, not in your turn")
    void shouldNotCreateVaccineNotYourTurn() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        modifyCards(actualCharacterTurn);
        game2.updateCharacterIndicator();
        gameService.save(game2);
        BadRequestException exception = assertThrows(BadRequestException.class, () -> actionService.makeVaccine(actualCharacterTurn, Colour.BLUE));
        assertEquals("It is not your turn", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H18, as a player I want to be able to make a vaccine if I have the necessary resources")
    @Description("Should not  create a vaccine for a city virus, not in player actions stage")
    void shouldNotCreateVaccineNotInPlayerActionsStage() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        modifyCards(actualCharacterTurn);
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        BadRequestException exception = assertThrows(BadRequestException.class, () -> actionService.makeVaccine(actualCharacterTurn, Colour.BLUE));
        assertEquals("It is not the player actions turn", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H19, as a player I want to be able to exchange cards with other players")
    @Description("Should exchange cards with another player")
    void shouldExchangeCards() {
        String giverName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        String receiverName = game2.getCharactersOrder().get((game2.getCharacterIndicator()+1)%2);
        Character giver = game2.getCharacters().stream().filter(c-> c.getName().equals(giverName)).findFirst().orElseThrow();
        Character receiver = game2.getCharacters().stream().filter(c-> c.getName().equals(receiverName)).findFirst().orElseThrow();
        Card card =  makeCharacterContainsCard(giver,game2);
        actionService.exchangeCard(giver, receiver, card);
        assertTrue(receiver.getCards().contains(card));
        assertFalse(giver.getCards().contains(card));
    }

    @Test
    @Transactional
    @Story("H19, as a player I want to be able to exchange cards with other players")
    @Description("Should exchange cards with another player and start player deck stage")
    void shouldExchangeCardsAndStartPlayerDeckStage() {
        String giverName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        String receiverName = game2.getCharactersOrder().get((game2.getCharacterIndicator()+1)%2);
        Character giver = game2.getCharacters().stream().filter(c-> c.getName().equals(giverName)).findFirst().orElseThrow();
        Character receiver = game2.getCharacters().stream().filter(c-> c.getName().equals(receiverName)).findFirst().orElseThrow();
        Card card =  makeCharacterContainsCard(giver,game2);
        game2.setActionsLeft(1);
        gameService.save(game2);
        actionService.exchangeCard(giver, receiver, card);
        assertEquals(TurnStage.PLAYER_DECK, game2.getTurnStage());
        assertTrue(receiver.getCards().contains(card));
        assertFalse(giver.getCards().contains(card));
    }

    @Test
    @Transactional
    @Story("H19, as a player I want to be able to exchange cards with other players")
    @Description("Should not exchange cards with another player, not in your turn")
    void shouldNotExchangeCardsNotYourTurn() {
        String giverName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        String receiverName = game2.getCharactersOrder().get((game2.getCharacterIndicator()+1)%2);
        Character giver = game2.getCharacters().stream().filter(c-> c.getName().equals(giverName)).findFirst().orElseThrow();
        Character receiver = game2.getCharacters().stream().filter(c-> c.getName().equals(receiverName)).findFirst().orElseThrow();
        Card card =  makeCharacterContainsCard(giver,game2);
        game2.updateCharacterIndicator();
        gameService.save(game2);
        BadRequestException exception = assertThrows(BadRequestException.class, () ->  actionService.exchangeCard(giver, receiver, card));
        assertEquals("It is not your turn", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H19, as a player I want to be able to exchange cards with other players")
    @Description("Should not exchange cards with another player, not in player actions stage")
    void shouldNotExchangeCardsNotInPlayerActionsStage() {
        String giverName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        String receiverName = game2.getCharactersOrder().get((game2.getCharacterIndicator()+1)%2);
        Character giver = game2.getCharacters().stream().filter(c-> c.getName().equals(giverName)).findFirst().orElseThrow();
        Character receiver = game2.getCharacters().stream().filter(c-> c.getName().equals(receiverName)).findFirst().orElseThrow();
        Card card =  makeCharacterContainsCard(giver,game2);
        game2.setTurnStage(TurnStage.PLAYER_DECK);
        gameService.save(game2);
        BadRequestException exception = assertThrows(BadRequestException.class, () ->  actionService.exchangeCard(giver, receiver, card));
        assertEquals("It is not the player actions turn", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H19, as a player I want to be able to exchange cards with other players")
    @Description("Should not exchange cards with another player, not in the same city")
    void shouldNotExchangeCardsNotInSameCity() {
        String giverName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        String receiverName = game2.getCharactersOrder().get((game2.getCharacterIndicator()+1)%2);
        Character giver = game2.getCharacters().stream().filter(c-> c.getName().equals(giverName)).findFirst().orElseThrow();
        Character receiver = game2.getCharacters().stream().filter(c-> c.getName().equals(receiverName)).findFirst().orElseThrow();
        Card card =  giver.getCards().stream().filter(c-> c instanceof CityCard || c instanceof EventCard).findFirst().orElseThrow();
        giver.setActualCity(game2.getCityByName("Tegucigalpa"));
        characterService.save(giver);
        BadRequestException exception = assertThrows(BadRequestException.class, () ->  actionService.exchangeCard(giver, receiver, card));
        assertEquals("The characters are not in the same city", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H19, as a player I want to be able to exchange cards with other players")
    @Description("Should not exchange cards with another player, not in possession of the card")
    void shouldNotExchangeCardsNotInPossession() {
        String giverName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        String receiverName = game2.getCharactersOrder().get((game2.getCharacterIndicator()+1)%2);
        Character giver = game2.getCharacters().stream().filter(c-> c.getName().equals(giverName)).findFirst().orElseThrow();
        Character receiver = game2.getCharacters().stream().filter(c-> c.getName().equals(receiverName)).findFirst().orElseThrow();
        Card card= game2.getCards().stream().filter((c-> c instanceof CityCard && ((CityCard) c).getName().equals("Atlanta"))).findFirst().orElseThrow();
        if(giver.getCards().contains(card)){
            giver.getCards().remove(card);
            card.setCharacter(null);
            characterService.save(giver);
            cardService.save(card);
        }
        BadRequestException exception = assertThrows(BadRequestException.class, () ->  actionService.exchangeCard(giver, receiver, card));
        assertEquals("The character does not have the card", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H19, as a player I want to be able to exchange cards with other players")
    @Description("Should not exchange cards, receiver has maximum number of cards")
    void shouldNotExchangeCardsReceiverHasMaxCards() {
        String giverName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        String receiverName = game2.getCharactersOrder().get((game2.getCharacterIndicator()+1)%2);
        Character giver = game2.getCharacters().stream().filter(c-> c.getName().equals(giverName)).findFirst().orElseThrow();
        Character receiver = game2.getCharacters().stream().filter(c-> c.getName().equals(receiverName)).findFirst().orElseThrow();
        Card card =  giver.getCards().stream().filter(c-> c instanceof CityCard || c instanceof EventCard).findFirst().orElseThrow();
        receiver.setCards(new ArrayList<>(List.of(new CityCard(), new CityCard(), new CityCard(), new CityCard(), new CityCard(), new CityCard())));
        characterService.save(receiver);
        BadRequestException exception = assertThrows(BadRequestException.class, () ->  actionService.exchangeCard(giver, receiver, card));
        assertEquals("The receiver already has the maximum number of cards available at the moment", exception.getMessage());
    }
    @Test
    @Transactional
    @Story("H20, as a player I want to be able to discard cards")
    @Description("Should discard a card")
    void shouldDiscardCard() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        Card card = actualCharacterTurn.getCards().stream().filter(c-> c instanceof CityCard || c instanceof EventCard).findFirst().orElseThrow();
        actionService.discardCard(actualCharacterTurn.getId(), card.getId());
        assertFalse(actualCharacterTurn.getCards().contains(card));
        assertNull(card.getCharacter());
        assertTrue(card.getDiscarded());
    }
    @Test
    @Transactional
    @Story("H20, as a player I want to be able to discard cards")
    @Description("Should not discard a card, not in your turn")
    void shouldNotDiscardCardNotYourTurn() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        Card card = actualCharacterTurn.getCards().stream().filter(c-> c instanceof CityCard || c instanceof EventCard).findFirst().orElseThrow();
        game2.updateCharacterIndicator();
        gameService.save(game2);
        BadRequestException exception = assertThrows(BadRequestException.class, () ->actionService.discardCard(actualCharacterTurn.getId(), card.getId()));
        assertEquals("It is not your turn", exception.getMessage());
    }
    @Test
    @Transactional
    @Story("H20, as a player I want to be able to discard cards")
    @Description("Should not discard a card, not in possession of the card")
    void shouldNotDiscardCardNotInPossession() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        Card card = actualCharacterTurn.getCards().get(0);
        card.setCharacter(null);
        actualCharacterTurn.getCards().remove(card);
        BadRequestException exception = assertThrows(BadRequestException.class, () -> actionService.discardCard(actualCharacterTurn.getId(), card.getId()));
        assertEquals("The card does not belong to the character", exception.getMessage());
    }
    @Test
    @Transactional
    @Story("H20, as a player I want to be able to discard cards")
    @Description("Should not discard a card, card not found")
    void shouldNotDiscardCardNotFound() {
        String actualCharacterTurnName = game2.getCharactersOrder().get(game2.getCharacterIndicator());
        Character actualCharacterTurn = game2.getCharacters().stream().filter(c-> c.getName().equals(actualCharacterTurnName)).findFirst().orElseThrow();
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> actionService.discardCard(actualCharacterTurn.getId(), 999));
        assertEquals("Card not found", exception.getMessage());
    }
    @Test
    @Transactional
    @Story("H20, as a player I want to be able to discard cards")
    @Description("Should not discard a card, character not found")
    void shouldNotDiscardCardCharacterNotFound() {
        Card card = game2.getCards().stream().filter(c-> c instanceof CityCard || c instanceof EventCard).findFirst().orElseThrow();
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> actionService.discardCard(999, card.getId()));
        assertEquals("Character not found", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should allow the player to start the process of moving a pawn to any city when the event card 'Airlift' is used")
    void shouldStartMovePlayerToAnyCityEventCard() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard airliftCard = new EventCard();
        airliftCard.setName("Airlift");
        airliftCard.setDescription("Move 1 pawn to any city.");
        airliftCard.setBack("EventBackImage");
        airliftCard.setImage("AirliftImage");
        airliftCard.setGame(game);
        airliftCard.setDiscarded(false);
        cardService.save(airliftCard);

        Character character = getTestCharacter();

        ActionResponse response = actionService.useEventCard(game, airliftCard, character.getId());

        assertFalse(airliftCard.getDiscarded());
        assertEquals(character.getEventCardSelected(), airliftCard.getId());
        assertTrue(character.getAwaitingPlayerSelection());
        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "waiting_player_selection");
        assertEquals(response.getMessage(), "Selecciona el jugador que desea mover de ciudad.");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should allow the player to select a pawn to move it to any city and await to select destination when the event card 'Airlift' have been used")
    void shouldSelectPlayerToAnyCityEventCard() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard airliftCard = new EventCard();
        airliftCard.setName("Airlift");
        airliftCard.setDescription("Move 1 pawn to any city.");
        airliftCard.setBack("EventBackImage");
        airliftCard.setImage("AirliftImage");
        airliftCard.setGame(game);
        airliftCard.setDiscarded(false);
        cardService.save(airliftCard);

        Character character = getTestCharacter();
        Character characterToMove = getSecondTestCharacter();

        actionService.useEventCard(game, airliftCard, character.getId());
        ActionResponse response = actionService.selectPlayerToMoveEventCard(game, character.getId(), characterToMove.getId());

        assertFalse(airliftCard.getDiscarded());
        assertEquals(character.getEventCardSelected(), airliftCard.getId());
        assertFalse(character.getAwaitingPlayerSelection());
        assertTrue(character.getAwaitingCitySelection());
        assertEquals(character.getIdPlayerSelected(), characterToMove.getId());
        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "waiting_city_selection");
        assertEquals(response.getMessage(), "Selecciona la ciudad de destino para el personaje.");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should not allow the player to select a pawn to move it to any city and await to select destination when the event card 'Airlift' have been used")
    void shouldNotSelectPlayerToAnyCityEventCard() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard airliftCard = new EventCard();
        airliftCard.setName("Airlift");
        airliftCard.setDescription("Move 1 pawn to any city.");
        airliftCard.setBack("EventBackImage");
        airliftCard.setImage("AirliftImage");
        airliftCard.setGame(game);
        airliftCard.setDiscarded(false);
        cardService.save(airliftCard);

        Character character = getTestCharacter();
        character.setAwaitingPlayerSelection(false);
        Character characterToMove = getSecondTestCharacter();

        ActionResponse response = actionService.selectPlayerToMoveEventCard(game, character.getId(), characterToMove.getId());

        assertFalse(airliftCard.getDiscarded());
        assertNull(character.getEventCardSelected());
        assertFalse(character.getAwaitingPlayerSelection());
        assertFalse(character.getAwaitingCitySelection());
        assertNull(character.getIdPlayerSelected());
        assertFalse(response.isSuccess());
        assertEquals(response.getStatus(), "no_player_pending");
        assertEquals(response.getMessage(), "El jugador no está pendiente de seleccionar personaje para mover");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should allow the player to move itself to any city after the event card 'Airlift' is used, without creating the request")
    void shouldMovePlayerToAnyCityEventCard() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard airliftCard = new EventCard();
        airliftCard.setName("Airlift");
        airliftCard.setDescription("Move 1 pawn to any city.");
        airliftCard.setBack("EventBackImage");
        airliftCard.setImage("AirliftImage");
        airliftCard.setGame(game);
        airliftCard.setDiscarded(false);
        cardService.save(airliftCard);

        Character character = getTestCharacter();
        City city = game.getCities().stream().filter(c -> !c.getCharacters().contains(character)).findFirst().orElseThrow();

        actionService.useEventCard(game, airliftCard, character.getId());
        actionService.selectPlayerToMoveEventCard(game, character.getId(), character.getId());
        ActionResponse response = actionService.handleMoveCharacter(character.getId(), city.getName(), game.getId());

        assertTrue(airliftCard.getDiscarded());
        assertNull(character.getEventCardSelected());
        assertNull(character.getIdPlayerSelected());
        assertFalse(character.getAwaitingCitySelection());
        assertEquals(character.getActualCity().getName(), city.getName());
        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "character_moved");
        assertEquals(response.getMessage(), "Personaje movido con éxito a " + city.getName() + ".");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should not allow the player to move itself to any city after the event card 'Airlift' is used, without creating the request")
    void shouldNotMovePlayerToAnyCityEventCard() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard airliftCard = new EventCard();
        airliftCard.setName("Airlift");
        airliftCard.setDescription("Move 1 pawn to any city.");
        airliftCard.setBack("EventBackImage");
        airliftCard.setImage("AirliftImage");
        airliftCard.setGame(game);
        airliftCard.setDiscarded(false);
        cardService.save(airliftCard);

        Character character = getTestCharacter();
        City city = game.getCities().stream().filter(c -> !c.getCharacters().contains(character)).findFirst().orElseThrow();

        actionService.useEventCard(game, airliftCard, character.getId());
        actionService.selectPlayerToMoveEventCard(game, character.getId(), character.getId());

        character.setAwaitingCitySelection(false);
        ActionResponse response = actionService.handleMoveCharacter(character.getId(), city.getName(), game.getId());

        assertFalse(airliftCard.getDiscarded());
        assertFalse(character.getAwaitingCitySelection());
        assertNotNull(character.getEventCardSelected());
        assertNotNull(character.getIdPlayerSelected());
        assertNotEquals(character.getActualCity().getName(), city.getName());
        assertFalse(response.isSuccess());
        assertEquals(response.getStatus(), "no_destiny_pending");
        assertEquals(response.getMessage(), "No hay destino pendiente de selección para este personaje.");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should allow the player to create the request to move another player to any city after the event card 'Airlift' is used")
    void shouldCreateRequestToMovePlayerToAnyCityEventCard() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard airliftCard = new EventCard();
        airliftCard.setName("Airlift");
        airliftCard.setDescription("Move 1 pawn to any city.");
        airliftCard.setBack("EventBackImage");
        airliftCard.setImage("AirliftImage");
        airliftCard.setGame(game);
        airliftCard.setDiscarded(false);
        cardService.save(airliftCard);

        Character character = getTestCharacter();
        Character characterToMove = getSecondTestCharacter();
        City city = game.getCities().stream().filter(c -> !c.getCharacters().contains(characterToMove)).findFirst().orElseThrow();

        actionService.useEventCard(game, airliftCard, character.getId());
        actionService.selectPlayerToMoveEventCard(game, character.getId(), characterToMove.getId());
        ActionResponse response = actionService.handleMoveCharacter(character.getId(), city.getName(), game.getId());

        assertFalse(airliftCard.getDiscarded());
        assertNotNull(character.getEventCardSelected());
        assertNotNull(character.getIdPlayerSelected());
        assertFalse(character.getAwaitingCitySelection());
        assertNotEquals(characterToMove.getActualCity().getName(), city.getName());
        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "request_created");
        assertEquals(response.getMessage(), "Petición de movimiento creada.");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should move the selected player to any city after the event card 'Airlift' is used, after the request is accepted")
    void shouldAcceptRequestToMovePlayerToAnyCityEventCard() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard airliftCard = new EventCard();
        airliftCard.setName("Airlift");
        airliftCard.setDescription("Move 1 pawn to any city.");
        airliftCard.setBack("EventBackImage");
        airliftCard.setImage("AirliftImage");
        airliftCard.setGame(game);
        airliftCard.setDiscarded(false);
        cardService.save(airliftCard);

        Character character = getTestCharacter();
        Character characterToMove = getSecondTestCharacter();
        City city = game.getCities().stream().filter(c -> !c.getCharacters().contains(characterToMove)).findFirst().orElseThrow();

        actionService.useEventCard(game, airliftCard, character.getId());
        actionService.selectPlayerToMoveEventCard(game, character.getId(), characterToMove.getId());

        MoveCityRequestDTO createdRequest = moveCityRequestService.createMoveCityRequest(character, character.getIdPlayerSelected(), city, game.getId());

        ActionResponse response = actionService.acceptMoveCityPlayer(createdRequest.getId(), RequestStatus.ACCEPTED);

        assertTrue(airliftCard.getDiscarded());
        assertNull(character.getEventCardSelected());
        assertNull(character.getIdPlayerSelected());
        assertEquals(characterToMove.getActualCity().getName(), city.getName());
        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "character_moved");
        assertEquals(response.getMessage(), "Personaje movido con éxito a " + city.getName() + ".");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should move the selected player to any city after the event card 'Airlift' is used, after the request is accepted")
    void shouldCancelRequestToMovePlayerToAnyCityEventCard() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard airliftCard = new EventCard();
        airliftCard.setName("Airlift");
        airliftCard.setDescription("Move 1 pawn to any city.");
        airliftCard.setBack("EventBackImage");
        airliftCard.setImage("AirliftImage");
        airliftCard.setGame(game);
        airliftCard.setDiscarded(false);
        cardService.save(airliftCard);

        Character character = getTestCharacter();
        Character characterToMove = getSecondTestCharacter();
        City city = game.getCities().stream().filter(c -> !c.getCharacters().contains(characterToMove)).findFirst().orElseThrow();

        actionService.useEventCard(game, airliftCard, character.getId());
        actionService.selectPlayerToMoveEventCard(game, character.getId(), characterToMove.getId());

        MoveCityRequestDTO createdRequest = moveCityRequestService.createMoveCityRequest(character, character.getIdPlayerSelected(), city, game.getId());

        ActionResponse response = actionService.cancelMoveCityPlayer(createdRequest.getId(), RequestStatus.REJECTED);

        assertFalse(airliftCard.getDiscarded());
        assertNull(character.getEventCardSelected());
        assertNull(character.getIdPlayerSelected());
        assertNotEquals(characterToMove.getActualCity().getName(), city.getName());
        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "move_request_cancelled");
        assertEquals(response.getMessage(), "Petición de movimiento rechazada con éxito.");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should give the player two more actions when the event card 'Borrowed Time' is active")
    void shouldPlayerHaveTwoMoreActions() {
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_ACTIONS);
        if(getTestCharacter().getName().equals("Generalist")){
            game2.setActionsLeft(5);
        }
        else{
            game2.setActionsLeft(4);
        }
        gameService.save(game2);

        EventCard borrowedTimeCard = new EventCard();
        borrowedTimeCard.setName("Borrowed Time");
        borrowedTimeCard.setDescription("The current player can do 2 additional actions this turn.");
        borrowedTimeCard.setGame(game2);
        borrowedTimeCard.setDiscarded(false);
        borrowedTimeCard.setBack("ruta/a/la/imagen/del/reverso.jpg");
        borrowedTimeCard.setImage("ruta/a/la/imagen/del/frente.jpg");
        cardService.save(borrowedTimeCard);

        ActionResponse response = actionService.useEventCard(game2, borrowedTimeCard, getTestCharacter().getId());

        if(getTestCharacter().getName().equals("Generalist")){
            assertEquals(7, game2.getActionsLeft(), "The actions left should increase by 2.");
        }
        else{
            assertEquals(6, game2.getActionsLeft(), "The actions left should increase by 2.");
        }

        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "turns_added");
        assertEquals(response.getMessage(), "Turnos añadidos con éxito al jugador.");
        assertEquals(TurnStage.PLAYER_ACTIONS, game2.getTurnStage(), "The turn stage should remain PLAYER_ACTIONS.");
        assertTrue(borrowedTimeCard.getDiscarded(), "The event card should be discarded after use.");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should not give the player two more actions when the event card 'Borrowed Time' is used")
    void shouldNotPlayerHaveTwoMoreActions() {
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.INFECTION_DECK);
        if(getTestCharacter().getName().equals("Generalist")){
            game2.setActionsLeft(5);
        }
        else{
            game2.setActionsLeft(4);
        }
        gameService.save(game2);

        EventCard borrowedTimeCard = new EventCard();
        borrowedTimeCard.setName("Borrowed Time");
        borrowedTimeCard.setDescription("The current player can do 2 additional actions this turn.");
        borrowedTimeCard.setGame(game2);
        borrowedTimeCard.setDiscarded(false);
        borrowedTimeCard.setBack("ruta/a/la/imagen/del/reverso.jpg");
        borrowedTimeCard.setImage("ruta/a/la/imagen/del/frente.jpg");
        cardService.save(borrowedTimeCard);

        ActionResponse response = actionService.useEventCard(game2, borrowedTimeCard, getTestCharacter().getId());

        if(getTestCharacter().getName().equals("Generalist")){
            assertEquals(5, game2.getActionsLeft(), "The actions left should increase by 2.");
        }
        else{
            assertEquals(4, game2.getActionsLeft(), "The actions left should increase by 2.");
        }

        assertFalse(response.isSuccess());
        assertEquals(response.getStatus(), "not_the_time");
        assertEquals(response.getMessage(), "No es el momento de usar esta carta de evento.");
        assertEquals(TurnStage.INFECTION_DECK, game2.getTurnStage(), "The turn stage should remain PLAYER_ACTIONS.");
        assertFalse(borrowedTimeCard.getDiscarded(), "The event card should not be discarded if the use has not succesfully completed.");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should successfully put the player in awaiting state when the event card 'Remote Treatment' is active")
    void shouldPutPlayerAwaitingRemovalVirus() {
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game2);

        EventCard remoteTreatmentCard = new EventCard();
        remoteTreatmentCard.setName("Remote Treatment");
        remoteTreatmentCard.setDescription("Return any 2 cubes from the board to the supply.");
        remoteTreatmentCard.setBack("RemoteTreatmentBack");
        remoteTreatmentCard.setImage("RemoteTreatmentImage");
        remoteTreatmentCard.setGame(game2);
        remoteTreatmentCard.setDiscarded(false);
        cardService.save(remoteTreatmentCard);

        ActionResponse response = actionService.useEventCard(game2, remoteTreatmentCard, getTestCharacter().getId());

        assertFalse(remoteTreatmentCard.getDiscarded());
        assertTrue(getTestCharacter().getAwaitingVirusSelection());
        assertEquals(getTestCharacter().getNumberVirusSelection(), 2);
        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "waiting_virus_selection");
        assertEquals(response.getMessage(), "Seleccione 2 cubos de virus para devolver al suministro.");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should remove the first cube selected by the player from the board when the event card 'Remote Treatment' is used")
    void shouldRemoveTwoCubesFromBoardFirstVirus() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game2);

        EventCard remoteTreatmentCard = new EventCard();
        remoteTreatmentCard.setName("Remote Treatment");
        remoteTreatmentCard.setDescription("Return any 2 cubes from the board to the supply.");
        remoteTreatmentCard.setBack("RemoteTreatmentBack");
        remoteTreatmentCard.setImage("RemoteTreatmentImage");
        remoteTreatmentCard.setGame(game);
        remoteTreatmentCard.setDiscarded(false);
        cardService.save(remoteTreatmentCard);

        // La ciudad puede ser cualquiera, pero debe tener al menos 2 virus
        City city = game.getCities().stream().filter(c -> c.getName().equals("Atlanta")).findFirst().orElseThrow();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        city.getViruses().clear();
        cityVirusService.addVirus(city, virus, 3);

        CityVirus cityVirus = city.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        actionService.useEventCard(game, remoteTreatmentCard, getTestCharacter().getId());

        ActionResponse response = actionService.selectVirusToReturnEventCard(getTestCharacter().getId(), game, city.getName(), cityVirus.getVirus().getId());

        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "virus_removed_card");
        assertEquals(response.getMessage(), "1 virus eliminado con éxito. Seleccione otro virus para eliminar.");
        assertEquals(2, cityVirus.getQuantity());
        assertTrue(getTestCharacter().getAwaitingVirusSelection());
        assertEquals(getTestCharacter().getNumberVirusSelection(), 1);
        assertFalse(remoteTreatmentCard.getDiscarded());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should remove the first and the second cube selected by the player from the board when the event card 'Remote Treatment' is used")
    void shouldRemoveTwoCubesFromBoardSecondVirus() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game2);

        EventCard remoteTreatmentCard = new EventCard();
        remoteTreatmentCard.setName("Remote Treatment");
        remoteTreatmentCard.setDescription("Return any 2 cubes from the board to the supply.");
        remoteTreatmentCard.setBack("RemoteTreatmentBack");
        remoteTreatmentCard.setImage("RemoteTreatmentImage");
        remoteTreatmentCard.setGame(game);
        remoteTreatmentCard.setDiscarded(false);
        cardService.save(remoteTreatmentCard);

        // La ciudad puede ser cualquiera, pero debe tener al menos 2 virus
        City city = game.getCities().stream().filter(c -> c.getName().equals("Atlanta")).findFirst().orElseThrow();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        city.getViruses().clear();
        cityVirusService.addVirus(city, virus, 3);

        CityVirus cityVirus = city.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        actionService.useEventCard(game, remoteTreatmentCard, getTestCharacter().getId());
        actionService.selectVirusToReturnEventCard(getTestCharacter().getId(), game, city.getName(), cityVirus.getVirus().getId());

        ActionResponse response = actionService.selectVirusToReturnEventCard(getTestCharacter().getId(), game, city.getName(), cityVirus.getVirus().getId());

        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "remote_treatment_used");
        assertEquals(response.getMessage(), "La carta de evento ha sido utilizada con éxito, 2 virus eliminados.");
        assertEquals(1, cityVirus.getQuantity());
        assertFalse(getTestCharacter().getAwaitingVirusSelection());
        assertEquals(getTestCharacter().getNumberVirusSelection(), 0);
        assertNull(getTestCharacter().getEventCardSelected());
        assertTrue(remoteTreatmentCard.getDiscarded());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should remove the first and the second cube selected by the player from the board when the event card 'Remote Treatment' is used, but not let him remove any more viruses")
    void shouldNotRemoveOneCubeFromBoardThirdVirus() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game2);

        EventCard remoteTreatmentCard = new EventCard();
        remoteTreatmentCard.setName("Remote Treatment");
        remoteTreatmentCard.setDescription("Return any 2 cubes from the board to the supply.");
        remoteTreatmentCard.setBack("RemoteTreatmentBack");
        remoteTreatmentCard.setImage("RemoteTreatmentImage");
        remoteTreatmentCard.setGame(game);
        remoteTreatmentCard.setDiscarded(false);
        cardService.save(remoteTreatmentCard);

        // La ciudad puede ser cualquiera, pero debe tener al menos 2 virus
        City city = game.getCities().stream().filter(c -> c.getName().equals("Atlanta")).findFirst().orElseThrow();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        city.getViruses().clear();
        cityVirusService.addVirus(city, virus, 3);

        CityVirus cityVirus = city.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        actionService.useEventCard(game, remoteTreatmentCard, getTestCharacter().getId());

        actionService.selectVirusToReturnEventCard(getTestCharacter().getId(), game, city.getName(), cityVirus.getVirus().getId());
        actionService.selectVirusToReturnEventCard(getTestCharacter().getId(), game, city.getName(), cityVirus.getVirus().getId());

        ActionResponse response = actionService.selectVirusToReturnEventCard(getTestCharacter().getId(), game, city.getName(), cityVirus.getVirus().getId());

        assertFalse(response.isSuccess());
        assertEquals(response.getStatus(), "no_virus_pending");
        assertEquals(response.getMessage(), "No hay virus pendientes de eliminación para este personaje.");
        assertEquals(1, cityVirus.getQuantity());
        assertFalse(getTestCharacter().getAwaitingVirusSelection());
        assertEquals(getTestCharacter().getNumberVirusSelection(), 0);
        assertTrue(remoteTreatmentCard.getDiscarded());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should not let the player remove a not existent virus from a city")
    void shouldNotRemoveOneCubeFromBoardNoExistentVirus() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game2);

        EventCard remoteTreatmentCard = new EventCard();
        remoteTreatmentCard.setName("Remote Treatment");
        remoteTreatmentCard.setDescription("Return any 2 cubes from the board to the supply.");
        remoteTreatmentCard.setBack("RemoteTreatmentBack");
        remoteTreatmentCard.setImage("RemoteTreatmentImage");
        remoteTreatmentCard.setGame(game);
        remoteTreatmentCard.setDiscarded(false);
        cardService.save(remoteTreatmentCard);

        // La ciudad puede ser cualquiera, pero debe tener al menos 2 virus
        City city = game.getCities().stream().filter(c -> c.getViruses().isEmpty()).findFirst().orElseThrow();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        city.getViruses().clear();
        cityVirusService.addVirus(city, virus, 0);

        CityVirus cityVirus = city.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        actionService.useEventCard(game, remoteTreatmentCard, getTestCharacter().getId());

        ActionResponse response = actionService.selectVirusToReturnEventCard(getTestCharacter().getId(), game, city.getName(), cityVirus.getVirus().getId());

        assertFalse(response.isSuccess());
        assertEquals(response.getStatus(), "no_viruses");
        assertEquals(response.getMessage(), "No hay virus de este tipo en la ciudad.");
        assertEquals(0, cityVirus.getQuantity());
        assertTrue(getTestCharacter().getAwaitingVirusSelection());
        assertEquals(getTestCharacter().getNumberVirusSelection(), 2);
        assertFalse(remoteTreatmentCard.getDiscarded());
        assertNotNull(getTestCharacter().getEventCardSelected());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should put in active the game trait to skip the Infection Cards Step when the event card 'One Quiet Night' is used")
    void shouldSkipDrawInfectionCardInPlayerActions() {
        Game game2 = createGameToTestStealingCards();
        game2.setTurnStage(TurnStage.PLAYER_ACTIONS); // Empezamos en PLAYER_ACTIONS
        gameService.save(game2);

        EventCard oneQuietNightCard = new EventCard();
        oneQuietNightCard.setName("One Quiet Night");
        oneQuietNightCard.setDescription("Skip the Draw Infection Cards Step this turn.");
        oneQuietNightCard.setBack("OneQuietNight");
        oneQuietNightCard.setImage("OneQuietNight");
        oneQuietNightCard.setGame(game2);
        oneQuietNightCard.setDiscarded(false);
        cardService.save(oneQuietNightCard);

        // Ejecutar la carta de evento
        ActionResponse response = actionService.useEventCard(game2, oneQuietNightCard, getTestCharacter().getId());

        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "skip_infection");
        assertEquals(response.getMessage(), "'One Quiet Night' utilizada correctamente.");
        assertTrue(oneQuietNightCard.getDiscarded());
        assertTrue(game2.getQuietNightActive());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("After using 'One Quiet Night', should skip the Draw Infection Cards Step this turn, because 'Logistics failure' is not active")
    void shouldSkipDrawInfectionCardInPlayerDeck() {
        Game game = createGameToTestStealingCards();
        game.setTurnStage(TurnStage.PLAYER_DECK); // Empezamos en PLAYER_DECK
        game.setCardsInfectionCounter(0);
        gameService.save(game);

        EventCard oneQuietNightCard = new EventCard();
        oneQuietNightCard.setName("One Quiet Night");
        oneQuietNightCard.setDescription("Skip the Draw Infection Cards Step this turn.");
        oneQuietNightCard.setBack("OneQuietNight");
        oneQuietNightCard.setImage("OneQuietNight");
        oneQuietNightCard.setGame(game);
        oneQuietNightCard.setDiscarded(false);
        cardService.save(oneQuietNightCard);

        // Ejecutar la carta de evento
        ActionResponse response = actionService.useEventCard(game, oneQuietNightCard, getTestCharacter().getId());

        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "skip_infection");
        assertEquals(response.getMessage(), "'One Quiet Night' utilizada correctamente.");
        assertTrue(oneQuietNightCard.getDiscarded());
        assertTrue(game.getQuietNightActive());

        game.setTurnStage(TurnStage.INFECTION_DECK);
        actionService.stealInfectionCard(game);
        List<InfectionCard> cards = game.getCards().stream().filter(c-> c instanceof InfectionCard && c.getDiscarded()).map(c-> (InfectionCard) c).toList();

        assertEquals(6, cards.size());
        assertEquals(TurnStage.PLAYER_ACTIONS, game.getTurnStage());
        assertFalse(game.getQuietNightActive());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("After using 'One Quiet Night', should skip the Draw Infection Cards Step once this turn, because 'Logistics failure' is active")
    void shouldSkipOneInfectionPhaseWithCrisis() {
        Game game = createHeroicGameToTestStealingCards();
        game.setTurnStage(TurnStage.INFECTION_DECK); // Empezamos en PLAYER_DECK
        game.setCardsInfectionCounter(0);
        gameService.save(game);

        EventCard oneQuietNightCard = new EventCard();
        oneQuietNightCard.setName("One Quiet Night");
        oneQuietNightCard.setDescription("Skip the Draw Infection Cards Step this turn.");
        oneQuietNightCard.setBack("OneQuietNight");
        oneQuietNightCard.setImage("OneQuietNight");
        oneQuietNightCard.setGame(game);
        oneQuietNightCard.setDiscarded(false);
        cardService.save(oneQuietNightCard);

        // Ejecutar la carta de evento
        ActionResponse response = actionService.useEventCard(game, oneQuietNightCard, getTestCharacter().getId());

        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "skip_infection");
        assertEquals(response.getMessage(), "'One Quiet Night' utilizada correctamente.");
        assertTrue(oneQuietNightCard.getDiscarded());
        assertTrue(game.getQuietNightActive());

        CrisisCard crisisCard = new CrisisCard();
        if(game.getCards().stream().anyMatch(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Logistics Failure"))) {
            crisisCard = (CrisisCard) game.getCards().stream().filter(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Logistics Failure")).findFirst().get();
        }
        else {
            crisisCard.setName("Logistics Failure");
            crisisCard.setDescription("The next infection phase will steal 2 cards");
            crisisCard.setBack("back");
            crisisCard.setImage("image");
            crisisCard.setGame(game);
            cardService.save(crisisCard);
            game.getCards().add(crisisCard);
            gameService.save(game);
        }
        crisisCard.setActive(true);
        cardService.save(crisisCard);

        actionService.stealInfectionCard(game);
        actionService.stealInfectionCard(game);
        List<InfectionCard> cards = game.getCards().stream().filter(c-> c instanceof InfectionCard && c.getDiscarded()).map(c-> (InfectionCard) c).toList();

        assertEquals(8, cards.size());
        assertEquals(TurnStage.PLAYER_ACTIONS, game.getTurnStage());
        assertFalse(game.getQuietNightActive());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("After using 'One Quiet Night', should skip the Draw Infection Cards Step once this turn, because 'Logistics failure' is active, and draw 4 cards because of the game state")
    void shouldSkipOneInfectionPhaseWithCrisisShouldDrawFour() {
        Game game = createHeroicGameToTestStealingCards();
        game.setTurnStage(TurnStage.INFECTION_DECK); // Empezamos en PLAYER_DECK
        game.setInfectionLevel(4);
        game.setCardsInfectionCounter(0);
        gameService.save(game);

        EventCard oneQuietNightCard = new EventCard();
        oneQuietNightCard.setName("One Quiet Night");
        oneQuietNightCard.setDescription("Skip the Draw Infection Cards Step this turn.");
        oneQuietNightCard.setBack("OneQuietNight");
        oneQuietNightCard.setImage("OneQuietNight");
        oneQuietNightCard.setGame(game);
        oneQuietNightCard.setDiscarded(false);
        cardService.save(oneQuietNightCard);

        // Ejecutar la carta de evento
        ActionResponse response = actionService.useEventCard(game, oneQuietNightCard, getTestCharacter().getId());

        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "skip_infection");
        assertEquals(response.getMessage(), "'One Quiet Night' utilizada correctamente.");
        assertTrue(oneQuietNightCard.getDiscarded());
        assertTrue(game.getQuietNightActive());

        CrisisCard crisisCard = new CrisisCard();
        if(game.getCards().stream().anyMatch(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Logistics Failure"))) {
            crisisCard = (CrisisCard) game.getCards().stream().filter(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Logistics Failure")).findFirst().get();
        }
        else {
            crisisCard.setName("Logistics Failure");
            crisisCard.setDescription("The next infection phase will steal 2 cards");
            crisisCard.setBack("back");
            crisisCard.setImage("image");
            crisisCard.setGame(game);
            cardService.save(crisisCard);
            game.getCards().add(crisisCard);
            gameService.save(game);
        }
        crisisCard.setActive(true);
        cardService.save(crisisCard);

        actionService.stealInfectionCard(game);
        actionService.stealInfectionCard(game);
        actionService.stealInfectionCard(game);
        actionService.stealInfectionCard(game);
        List<InfectionCard> cards = game.getCards().stream().filter(c-> c instanceof InfectionCard && c.getDiscarded()).map(c-> (InfectionCard) c).toList();

        assertEquals(10, cards.size());
        assertEquals(TurnStage.PLAYER_ACTIONS, game.getTurnStage());
        assertFalse(game.getQuietNightActive());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("After using 'One Quiet Night', should skip the Draw Infection Cards Step once this turn, because 'Logistics failure' is active, and draw just 2 cards because of the game state")
    void shouldSkipOneInfectionPhaseWithCrisisNotDrawMore() {
        Game game = createHeroicGameToTestStealingCards();
        game.setTurnStage(TurnStage.INFECTION_DECK); // Empezamos en PLAYER_DECK
        game.setCardsInfectionCounter(0);
        gameService.save(game);

        EventCard oneQuietNightCard = new EventCard();
        oneQuietNightCard.setName("One Quiet Night");
        oneQuietNightCard.setDescription("Skip the Draw Infection Cards Step this turn.");
        oneQuietNightCard.setBack("OneQuietNight");
        oneQuietNightCard.setImage("OneQuietNight");
        oneQuietNightCard.setGame(game);
        oneQuietNightCard.setDiscarded(false);
        cardService.save(oneQuietNightCard);

        // Ejecutar la carta de evento
        ActionResponse response = actionService.useEventCard(game, oneQuietNightCard, getTestCharacter().getId());

        assertTrue(response.isSuccess());
        assertEquals(response.getStatus(), "skip_infection");
        assertEquals(response.getMessage(), "'One Quiet Night' utilizada correctamente.");
        assertTrue(oneQuietNightCard.getDiscarded());
        assertTrue(game.getQuietNightActive());

        CrisisCard crisisCard = new CrisisCard();
        if(game.getCards().stream().anyMatch(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Logistics Failure"))) {
            crisisCard = (CrisisCard) game.getCards().stream().filter(c -> c instanceof CrisisCard && ((CrisisCard) c).getName().equals("Logistics Failure")).findFirst().get();
        }
        else {
            crisisCard.setName("Logistics Failure");
            crisisCard.setDescription("The next infection phase will steal 2 cards");
            crisisCard.setBack("back");
            crisisCard.setImage("image");
            crisisCard.setGame(game);
            cardService.save(crisisCard);
            game.getCards().add(crisisCard);
            gameService.save(game);
        }
        crisisCard.setActive(true);
        cardService.save(crisisCard);

        actionService.stealInfectionCard(game);
        actionService.stealInfectionCard(game);
        assertThrows(BadRequestException.class, () -> {
            actionService.stealInfectionCard(game);
        });
        List<InfectionCard> cards = game.getCards().stream().filter(c-> c instanceof InfectionCard && c.getDiscarded()).map(c-> (InfectionCard) c).toList();

        assertEquals(8, cards.size());
        assertEquals(TurnStage.PLAYER_ACTIONS, game.getTurnStage());
        assertFalse(game.getQuietNightActive());
    }

    private void modifyCards(Character actualCharacterTurn) {
        actualCharacterTurn.getCards().removeAll(actualCharacterTurn.getCards().stream().filter(card->card instanceof CityCard && ((CityCard) card).getColour().equals(Colour.BLUE)).toList());
        List<Card> cards =game2.getCards().stream().filter(card->card instanceof CityCard
            && ((CityCard) card).getColour().equals(Colour.BLUE)
            && card.getCharacter()== actualCharacterTurn).toList();
        cards.forEach(card-> card.setCharacter(null));
        cardService.saveAll(cards);
        characterService.save(actualCharacterTurn);
        actualCharacterTurn.getCards().addAll(game2.getCards().stream().filter(card->card instanceof CityCard
            && ((CityCard) card).getColour().equals(Colour.BLUE)
            && card.getCharacter()==null).limit(4).toList());
        actualCharacterTurn.getCards().forEach(card-> card.setCharacter(actualCharacterTurn));
        characterService.save(actualCharacterTurn);
        cardService.saveAll(actualCharacterTurn.getCards());
    }

    private Card makeCharacterContainsCard(Character character, Game game){
        CityCard cardToExchange = game.getCards().stream().filter(card-> card instanceof CityCard && ((CityCard) card).getName().equals(character.getActualCity().getName())).map(card-> (CityCard) card).findFirst().orElseThrow();
        if( cardToExchange.getCharacter()== null || !cardToExchange.getCharacter().getName().equals(character.getName())){
            cardToExchange.setCharacter(character);
            character.getCards().add(cardToExchange);
            characterService.save(character);
            cardService.save(cardToExchange);
        }
        return cardToExchange;
    }
}
