package es.us.dp1.l3_04_24_25.pandemic.characters;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import static org.hamcrest.Matchers.*;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CityCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EventCard;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.city.CityVirus;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.Virus;
import es.us.dp1.l3_04_24_25.pandemic.services.cards.CardService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.CharacterService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityVirusService;
import es.us.dp1.l3_04_24_25.pandemic.services.game.GameService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import es.us.dp1.l3_04_24_25.pandemic.services.virus.VirusService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.TurnStage;
import io.qameta.allure.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Epic("Game Management")
@Feature("Action End-to-End Tests")
public class ActionEndToEndTest {

    private static final Logger logger = LoggerFactory.getLogger(ActionEndToEndTest.class);

    @Autowired
    private UserService userService;

    @Autowired
    private GameService gameService;

    @Autowired
    private AuthoritiesService authService;

    @Autowired
    private CityService cityService;

    @Autowired
    private CityVirusService cityVirusService;

    @Autowired
    private CharacterService characterService;

    @Autowired
    private VirusService virusService;

    @Autowired
    private CardService cardService;

    @Autowired
    private MockMvc mockMvc;

    private Game game;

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

        // Inicializar ciudades y grafo del juego
        cityService.initializeGameCities(game);
        cityService.initializeGameCitiesGraph(game);
        virusService.initializeViruses(game);

        // Inicializar personajes y asociarlos a ciudades
        characterService.initializeCharacters(game);
        game.getCharactersOrder().addAll(game.getCharacters().stream().map(Character::getName).toList());
        gameService.save(game);
        //Añadir cartas a jugador
        cardService.initializeCards(game);
    }

    // Helper methods to retrieve test data
    private Character getTestCharacter() {
        Character character = game.getCharacters().get(0);
        character.getCards().forEach(card->{
            if(card instanceof CityCard && ((CityCard) card).getName().equals("Calgary")){
                card.setCharacter(null);
            }
        });
        List<CityCard> cards =character.getCards().stream().filter(card -> card instanceof CityCard).map(CityCard.class::cast).filter(card-> !Objects.equals(card.getName(), "Calgary")).toList();
        character.setCards(new ArrayList<>(cards));
        return character;
    }

    private Character getSecondTestCharacter() {
        return game.getCharacters().get(1);
    }

    private City getNonNeighborCity() {
        return game.getCities().stream()
            .filter(city -> !characterService.findById(getTestCharacter().getId())
                .getActualCity()
                .getConnectedCities()
                .contains(city))
            .filter(city -> !city.equals(getTestCharacter().getActualCity()))
            .findFirst()
            .orElseThrow();
    }

    private City getDestinationCity() {
        // Simular lógica para obtener una ciudad válida con una carta
        return cityService.findCityByNameAndGame("Calgary", game);
    }

    private City getAnyDestinationCityWithoutCurrentCityCard() {
        return game.getCities().stream()
            .filter(city -> !city.getName().equals(getTestCharacter().getActualCity().getName()))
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
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should successfully move character to a neighboring city")
    void shouldMoveCharacter() throws Exception { // Falla
        Character character = getTestCharacter();
        logger.info("Character ID: " + character.getId());
        logger.info("Game Id: " + game.getId());
        logger.info("Character ID: " + character.getActualCity().getName());
        logger.info("Ciudades vecinas "+ character.getActualCity().getConnectedCities().stream().map(City::getName).toList());

        mockMvc.perform(post("/api/v1/action/movement/neighbor")
                .param("characterId", String.valueOf(character.getId()))
                .param("cityName", "Washington")
                .param("gameId", String.valueOf(game.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("character_moved")))
            .andExpect(jsonPath("$.message", is("Personaje movido con éxito a " + "Washington" + ".")));

        Assertions.assertEquals(3, game.getActionsLeft());
    }


    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should fail to move character if not a neighboring city")
    void shouldFailToMoveToNonNeighborCity() throws Exception {

        Character character = getTestCharacter();
        City nonNeighborCity = getNonNeighborCity();

        mockMvc.perform(post("/api/v1/action/movement/neighbor")
                .param("characterId", String.valueOf(character.getId()))
                .param("cityName", nonNeighborCity.getName())
                .param("gameId", String.valueOf(game.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(false)))
            .andExpect(jsonPath("$.status", is("non_neighbour_city")))
            .andExpect(jsonPath("$.message", is("La ciudad no es vecina.")));

        assertNotEquals(nonNeighborCity.getName(), character.getActualCity().getName());
        assertEquals(4, game.getActionsLeft());
        }

    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should successfully move to the city matching the card")
    void shouldMoveToCityByCard_Success() throws Exception {
        Character character = getTestCharacter();
        Game game = character.getGame();
        City originCity = character.getActualCity();
        City destinationCity = getDestinationCity();

        // Crear y asignar una CityCard correspondiente
        CityCard cityCard = new CityCard();
        cityCard.setName(destinationCity.getName());
        cityCard.setGame(character.getGame());
        cityCard.setCharacter(character);
        cityCard.setDiscarded(false);
        cityCard.setBack("ruta/a/la/imagen/del/reverso.jpg");
        cityCard.setImage("ruta/a/la/imagen/del/frente.jpg");
        cardService.save(cityCard);
        character.getCards().add(cityCard);
        characterService.save(character);

        String requestBody = "{}";

        mockMvc.perform(post("/api/v1/action/movement/cardCity")
                .param("characterId", String.valueOf(character.getId()))
                .param("cityName", originCity.getName())
                .param("gameId", String.valueOf(game.getId()))
                .param("cardId", String.valueOf(cityCard.getId()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.status").value("character_moved"))
            .andExpect(jsonPath("$.message").value("Personaje movido con éxito a " + destinationCity.getName() + "."));

        // Obtener el estado actualizado del juego y del personaje
        Game updatedGame = gameService.findGameById(game.getId());
        Character updatedCharacter = characterService.findById(character.getId());

        assertEquals(destinationCity.getName(), updatedCharacter.getActualCity().getName(), "El personaje debería estar en la ciudad de destino.");
        assertEquals(3, updatedGame.getActionsLeft(), "Las acciones restantes deberían ser 3.");
    }


    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should fail to move character without the required city card")
    void shouldFailToMoveWithoutCard() throws Exception {
        Character character = getTestCharacter();
        Game game = character.getGame();
        City originCity = character.getActualCity();
        City destinationCity = getDestinationCity();

        // Crear y asignar una CityCard correspondiente
        CityCard cityCard = new CityCard();
        cityCard.setName(destinationCity.getName());
        cityCard.setGame(character.getGame());
        cityCard.setCharacter(character);
        cityCard.setDiscarded(false);
        cityCard.setBack("ruta/a/la/imagen/del/reverso.jpg");
        cityCard.setImage("ruta/a/la/imagen/del/frente.jpg");
        cardService.save(cityCard);
        //Eliminar la carta de la mano del jugador
        character.getCards().remove(cityCard);
        characterService.save(character);

        String requestBody = "{}";

        mockMvc.perform(post("/api/v1/action/movement/cardCity")
                .param("characterId", String.valueOf(character.getId()))
                .param("cityName", originCity.getName())
                .param("gameId", String.valueOf(game.getId()))
                .param("cardId", String.valueOf(cityCard.getId()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.success").value(false))
            .andExpect(jsonPath("$.status").value("unable_to_move"))
            .andExpect(jsonPath("$.message").value("No se pudo mover el personaje."));


        assertNotEquals(destinationCity.getName(), character.getActualCity().getName());
        assertEquals(4, game.getActionsLeft());
    }

    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should successfully initiate movement using the current city card and await destination selection")
    void shouldWaitToMoveToAnyCityUsingCurrentCard_Success() throws Exception {
        Character character = getTestCharacter();
        Game game = character.getGame();
        City currentCity = character.getActualCity();

        // Crear y asignar una CityCard que coincide con la ciudad actual del personaje
        CityCard cityCard = new CityCard();
        cityCard.setName(currentCity.getName());
        cityCard.setGame(character.getGame());
        cityCard.setCharacter(character);
        cityCard.setDiscarded(false);
        cityCard.setBack("ruta/a/la/imagen/del/reverso.jpg");
        cityCard.setImage("ruta/a/la/imagen/del/frente.jpg");
        cardService.save(cityCard);
        character.getCards().add(cityCard);
        characterService.save(character);

        String requestBody = "{}";

        // Paso 1: Iniciar la acción de mover a cualquier ciudad usando la carta actual
        mockMvc.perform(post("/api/v1/action/movement/cardCity")
                .param("characterId", String.valueOf(character.getId()))
                .param("cityName", currentCity.getName())
                .param("gameId", String.valueOf(game.getId()))
                .param("cardId", String.valueOf(cityCard.getId()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.status").value("waiting_for_destination"))
            .andExpect(jsonPath("$.message").value("Selecciona la ciudad de destino."));

        // Obtener el estado actualizado del juego y del personaje
        Game updatedGame = gameService.findGameById(game.getId());
        Character updatedCharacter = characterService.findById(character.getId());

        assertTrue(updatedCharacter.getAwaitingCitySelection(), "El personaje debería estar esperando la selección de destino.");
        assertEquals(cityCard.getId(), updatedCharacter.getCardSelectedForFlight(), "La carta seleccionada para el vuelo debería estar establecida.");
        assertEquals(4, updatedGame.getActionsLeft(), "Las acciones restantes deberían ser 4, no se ha consumido la acción.");
    }

    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should fail initiate movement using the current city card and await destination selection")
    void shouldWaitToMoveToAnyCityUsingCurrentCard_Fail() throws Exception {
        Character character = getTestCharacter();
        Game game = character.getGame();
        City currentCity = character.getActualCity();
        City destinationCity = getAnyDestinationCityWithoutCurrentCityCard();

        // Asegurarse de que el personaje no tiene una CityCard de la ciudad actual
        // En este ejemplo, crearemos una carta que no coincide con la ciudad actual
        CityCard cityCard = new CityCard();
        cityCard.setName(destinationCity.getName());
        cityCard.setGame(character.getGame());
        cityCard.setCharacter(character);
        cityCard.setDiscarded(false);
        cityCard.setBack("ruta/a/la/imagen/del/reverso.jpg");
        cityCard.setImage("ruta/a/la/imagen/del/frente.jpg");
        cardService.save(cityCard);
        character.getCards().add(cityCard);
        characterService.save(character);

        String requestBody = "{}";

        mockMvc.perform(post("/api/v1/action/movement/cardCity")
                .param("characterId", String.valueOf(character.getId()))
                .param("cityName", currentCity.getName())
                .param("gameId", String.valueOf(game.getId()))
                .param("cardId", String.valueOf(cityCard.getId()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(jsonPath("$.status", not("waiting_for_destination")))
            .andExpect(jsonPath("$.message", not("Selecciona la ciudad de destino.")));
    }


    @Test
    @Transactional
    @Story("H16, as a player I want to be able to move around the board")
    @Description("Should successfully initiate movement using the current city card, await destination selection and finally move to the selected city")
    void shouldMoveToAnyCityUsingCurrentCard_Success() throws Exception {
        Character character = getTestCharacter();
        Game game = character.getGame(); // Obtener el estado actualizado del juego
        City currentCity = character.getActualCity();
        City destinationCity = getAnyDestinationCityExcluding(currentCity);

        // Crear y asignar una CityCard que coincide con la ciudad actual del personaje
        CityCard cityCard = new CityCard();
        cityCard.setName(currentCity.getName());
        cityCard.setGame(character.getGame());
        cityCard.setCharacter(character);
        cityCard.setDiscarded(false);
        cityCard.setBack("ruta/a/la/imagen/del/reverso.jpg");
        cityCard.setImage("ruta/a/la/imagen/del/frente.jpg");
        cardService.save(cityCard);
        character.getCards().add(cityCard);
        characterService.save(character);

        String requestBody = "{}";

        // Paso 1: Iniciar la acción de mover a cualquier ciudad usando la carta actual
        mockMvc.perform(post("/api/v1/action/movement/cardCity")
                .param("characterId", String.valueOf(character.getId()))
                .param("cityName", currentCity.getName())
                .param("gameId", String.valueOf(game.getId()))
                .param("cardId", String.valueOf(cityCard.getId()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.status").value("waiting_for_destination"))
            .andExpect(jsonPath("$.message").value("Selecciona la ciudad de destino."));

        // Obtener el estado actualizado del juego y del personaje
        Game updatedGame = gameService.findGameById(game.getId());
        Character updatedCharacter = characterService.findById(character.getId());

        assertTrue(updatedCharacter.getAwaitingCitySelection(), "El personaje debería estar esperando la selección de destino.");
        assertEquals(cityCard.getId(), updatedCharacter.getCardSelectedForFlight(), "La carta seleccionada para el vuelo debería estar establecida.");
        assertEquals(4, updatedGame.getActionsLeft(), "Las acciones restantes deberían ser 4, no se ha consumido la acción.");

        // Paso 2: Confirmar la selección de destino
        mockMvc.perform(post("/api/v1/action/movement/selectDestination")
                .param("characterId", String.valueOf(character.getId()))
                .param("gameId", String.valueOf(game.getId()))
                .param("cityName", destinationCity.getName())
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.status").value("character_moved"))
            .andExpect(jsonPath("$.message").value("Personaje movido con éxito a " + destinationCity.getName() + "."));

        // Obtener el estado final del juego y del personaje
        Game finalGame = gameService.findGameById(game.getId());
        Character finalCharacter = characterService.findById(character.getId());

        assertEquals(destinationCity.getName(), finalCharacter.getActualCity().getName(), "El personaje debería estar en la ciudad de destino.");
        assertFalse(finalCharacter.getAwaitingCitySelection(), "El personaje no debería estar esperando la selección de destino.");
        assertNull(finalCharacter.getCardSelectedForFlight(), "La carta seleccionada para el vuelo no debería estar asignada.");
        assertEquals(3, finalGame.getActionsLeft(), "Las acciones restantes deberían ser 3.");
    }

    /**
     * Test para remover virus exitosamente de la ciudad actual del personaje.
     */
    @Test
    @Transactional
    @Story("H17, as a player I want to remove infection cubes from a city")
    @Description("Should successfully remove a virus from the player's current city")
    void shouldRemoveVirusesSuccessfully() throws Exception {
        // Datos de prueba
        Character character = getTestCharacter();
        characterService.save(character);
        Integer characterId = getTestCharacter().getId();
        Integer gameId = character.getGame().getId();
        City currentCity = character.getActualCity();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        if(currentCity.getViruses().isEmpty()) {
            cityVirusService.addVirus(currentCity, virus, 3);
        }
        CityVirus cityVirus = currentCity.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        // Realizar la solicitud POST
        mockMvc.perform(post("/api/v1/action/removeCityVirus")
                .param("characterId", String.valueOf(characterId))
                .param("gameId", String.valueOf(gameId))
                .param("virusId", String.valueOf(virus.getId()))
                .param("cityName", currentCity.getName())
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("virus_removed")))
            .andExpect(jsonPath("$.message", is("Virus eliminados con éxito")));
    }

    /**
     * Test para retornar un error si el personaje no está en la ciudad correcta.
     */
    @Test
    @Transactional
    @Story("H17, as a player I want to remove infection cubes from a city")
    @Description("Should fail to remove a virus if the player is not in the right city")
    void shouldReturnErrorWhenCharacterNotInCity() throws Exception {

        Character character = getTestCharacter();
        characterService.save(character);
        Integer gameId = character.getGame().getId();
        City currentCity = character.getActualCity();
        City city = game.getCities().stream().filter(c -> !c.getName().equals(character.getActualCity().getName())).findFirst().orElseThrow();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        if(currentCity.getViruses().isEmpty()) {
            cityVirusService.addVirus(currentCity, virus, 3);
        }
        CityVirus cityVirus = currentCity.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        // Realizar la solicitud POST
        mockMvc.perform(post("/api/v1/action/removeCityVirus")
                .param("characterId", String.valueOf(character.getId()))
                .param("gameId", String.valueOf(gameId))
                .param("virusId", String.valueOf(virus.getId()))
                .param("cityName", city.getName())
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(false)))
            .andExpect(jsonPath("$.status", is("not_in_city")))
            .andExpect(jsonPath("$.message", is("El personaje no está en la ciudad correcta")));
    }

    /**
     * Test para retornar un error si no hay suficientes virus en la ciudad.
     */
    @Test
    @Transactional
    @Story("H17, as a player I want to remove infection cubes from a city")
    @Description("Should fail to remove a virus if there is no virus in the player's current city")
    void shouldReturnErrorWhenNoVirusesInCity() throws Exception {

        Character character = getTestCharacter();
        characterService.save(character);
        Integer characterId = getTestCharacter().getId();
        Integer gameId = character.getGame().getId();
        City currentCity = character.getActualCity();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        if(currentCity.getViruses().isEmpty()) {
            cityVirusService.addVirus(currentCity, virus, 0);
        }
        CityVirus cityVirus = currentCity.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        // Realizar la solicitud POST
        mockMvc.perform(post("/api/v1/action/removeCityVirus")
                .param("characterId", String.valueOf(characterId))
                .param("gameId", String.valueOf(gameId))
                .param("virusId", String.valueOf(virus.getId()))
                .param("cityName", currentCity.getName())
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(false)))
            .andExpect(jsonPath("$.status", is("no_viruses")))
            .andExpect(jsonPath("$.message", is("No hay virus de este tipo en la ciudad")));
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should allow the player to start the process of moving a pawn to any city when the event card 'Airlift' is used")
    void shouldStartMovePlayerToAnyCityEventCard() throws Exception {

        Character character = getTestCharacter();
        Integer characterId = getTestCharacter().getId();
        Integer gameId = game.getId();

        Game game = character.getGame();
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

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        //Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(gameId))
                .param("cardId", String.valueOf(airliftCard.getId()))
                .param("characterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_player_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona el jugador que desea mover de ciudad.")));
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should allow the player to start the process of moving a pawn to any city when the event card 'Airlift' is used")
    void shouldSelectPlayerToAnyCityEventCard() throws Exception {

        Character character = getTestCharacter();
        Integer characterId = getTestCharacter().getId();
        Character characterToMove = getSecondTestCharacter();
        Integer gameId = game.getId();

        Game game = character.getGame();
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

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        // Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(gameId))
                .param("cardId", String.valueOf(airliftCard.getId()))
                .param("characterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_player_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona el jugador que desea mover de ciudad.")));

        // Post to mock the selection of the player to move
        mockMvc.perform(post("/api/v1/action/movement/selectCharacter")
                .param("gameId", String.valueOf(gameId))
                .param("characterId", String.valueOf(characterId))
                .param("selectedCharacterId", String.valueOf(characterToMove.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_city_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona la ciudad de destino para el personaje.")));

        assertFalse(airliftCard.getDiscarded());
        assertEquals(character.getEventCardSelected(), airliftCard.getId());
        assertFalse(character.getAwaitingPlayerSelection());
        assertTrue(character.getAwaitingCitySelection());
        assertEquals(character.getIdPlayerSelected(), characterToMove.getId());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should not allow the player to select a pawn to move it to any city and await to select destination when the event card 'Airlift' have been used")
    void shouldNotSelectPlayerToAnyCityEventCard() throws Exception {

        Character character = getTestCharacter();
        Integer characterId = getTestCharacter().getId();
        Character characterToMove = getSecondTestCharacter();
        Integer gameId = game.getId();

        Game game = character.getGame();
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

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        // Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(gameId))
                .param("cardId", String.valueOf(airliftCard.getId()))
                .param("characterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_player_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona el jugador que desea mover de ciudad.")));

        // Set the character await to false
        character.setAwaitingPlayerSelection(false);

        // Post to mock the creation of a reqeust to move the selected player to the selected city
        mockMvc.perform(post("/api/v1/action/movement/selectCharacter")
                .param("gameId", String.valueOf(gameId))
                .param("characterId", String.valueOf(characterId))
                .param("selectedCharacterId", String.valueOf(characterToMove.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(false)))
            .andExpect(jsonPath("$.status", is("no_player_pending")))
            .andExpect(jsonPath("$.message", is("El jugador no está pendiente de seleccionar personaje para mover")));

        assertFalse(airliftCard.getDiscarded());
        assertEquals(character.getEventCardSelected(), airliftCard.getId());
        assertFalse(character.getAwaitingPlayerSelection());
        assertFalse(character.getAwaitingCitySelection());
        assertNull(character.getIdPlayerSelected());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should allow the player to create a request to move a selected pawn to any city after the event card 'Airlift' is used")
    void shouldCreateRequestMovePlayerToAnyCityEventCard() throws Exception {

        Character character = getTestCharacter();
        Integer characterId = getTestCharacter().getId();
        Character characterToMove = getSecondTestCharacter();
        Integer gameId = game.getId();

        Game game = character.getGame();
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

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        // Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(gameId))
                .param("cardId", String.valueOf(airliftCard.getId()))
                .param("characterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_player_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona el jugador que desea mover de ciudad.")));

        // Post to mock the selection of the player to move
        mockMvc.perform(post("/api/v1/action/movement/selectCharacter")
                .param("gameId", String.valueOf(gameId))
                .param("characterId", String.valueOf(characterId))
                .param("selectedCharacterId", String.valueOf(characterToMove.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_city_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona la ciudad de destino para el personaje.")));

        City city = game.getCities().stream().filter(c -> !c.getName().equals(characterToMove.getActualCity().getName())).findFirst().orElseThrow();

        // Post to mock the creation of a request to move the selected player to the selected city
        mockMvc.perform(post("/api/v1/action/movement/airlift")
                .param("gameId", String.valueOf(gameId))
                .param("characterId", String.valueOf(characterId))
                .param("cityName", String.valueOf(city.getName()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("request_created")))
            .andExpect(jsonPath("$.message", is("Petición de movimiento creada.")));

        assertFalse(airliftCard.getDiscarded());
        assertNotNull(character.getEventCardSelected());
        assertNotNull(character.getIdPlayerSelected());
        assertFalse(character.getAwaitingCitySelection());
        assertNotEquals(characterToMove.getActualCity().getName(), city.getName());
    }


    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should not allow the player to create a request to move a pawn to any city after the event card 'Airlift' is used, because no character is selected")
    void shouldNotCreateRequestMovePlayerToAnyCityEventCard() throws Exception {

        Character character = getTestCharacter();
        Integer characterId = getTestCharacter().getId();
        Character characterToMove = getSecondTestCharacter();
        Integer gameId = game.getId();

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

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        // Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(gameId))
                .param("cardId", String.valueOf(airliftCard.getId()))
                .param("characterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_player_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona el jugador que desea mover de ciudad.")));

        City city = game.getCities().stream().filter(c -> !c.getName().equals(characterToMove.getActualCity().getName())).findFirst().orElseThrow();

        // Post to mock the creation of a request to move the selected player to the selected city
        mockMvc.perform(post("/api/v1/action/movement/airlift")
                .param("gameId", String.valueOf(gameId))
                .param("characterId", String.valueOf(characterId))
                .param("cityName", String.valueOf(city.getName()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(false)))
            .andExpect(jsonPath("$.status", is("no_character_selected")))
            .andExpect(jsonPath("$.message", is("No hay personaje seleccionado.")));

        System.out.println(characterToMove.getActualCity().getName());
        System.out.println(city.getName());
        System.out.println(!city.getCharacters().contains(characterToMove));

        assertFalse(airliftCard.getDiscarded());
        assertFalse(character.getAwaitingCitySelection());
        assertEquals(character.getEventCardSelected(), airliftCard.getId());
        assertNotEquals(character.getIdPlayerSelected(), characterToMove.getId());
        assertNotEquals(characterToMove.getActualCity().getName(), city.getName());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should allow the player to a selected pawn, if the selected player is itself, to any city after the event card 'Airlift' is used without the need of a request")
    void shouldMovePlayerToAnyCityWithoutRequestEventCard() throws Exception {

        Character character = getTestCharacter();
        Integer characterId = getTestCharacter().getId();
        Integer gameId = game.getId();

        Game game = character.getGame();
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

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        // Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(gameId))
                .param("cardId", String.valueOf(airliftCard.getId()))
                .param("characterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_player_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona el jugador que desea mover de ciudad.")));

        // Post to mock the selection of the player to move
        mockMvc.perform(post("/api/v1/action/movement/selectCharacter")
                .param("gameId", String.valueOf(gameId))
                .param("characterId", String.valueOf(characterId))
                .param("selectedCharacterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_city_selection")))
            .andExpect(jsonPath("$.message", is("Selecciona la ciudad de destino para el personaje.")));

        City city = game.getCities().stream().filter(c -> !c.getName().equals(character.getActualCity().getName())).findFirst().orElseThrow();

        // Post to mock the creation of a request to move the selected player to the selected city
        mockMvc.perform(post("/api/v1/action/movement/airlift")
                .param("gameId", String.valueOf(gameId))
                .param("characterId", String.valueOf(characterId))
                .param("cityName", String.valueOf(city.getName()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("character_moved")))
            .andExpect(jsonPath("$.message", is("Personaje movido con éxito a " + city.getName() + ".")));

        assertTrue(airliftCard.getDiscarded());
        assertNull(character.getEventCardSelected());
        assertNull(character.getIdPlayerSelected());
        assertFalse(character.getAwaitingCitySelection());
        assertEquals(character.getActualCity().getName(), city.getName());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should give the player two more actions when the event card 'Borrowed Time' is active")
    void shouldPlayerHaveTwoMoreActions() throws Exception {

        Character character = getTestCharacter();
        if(character.getName().equals("Generalist")){
            game.setActionsLeft(5);
        }
        else{
            game.setActionsLeft(4);
        }
        gameService.save(game);

        EventCard borrowedTimeCard = new EventCard();
        borrowedTimeCard.setName("Borrowed Time");
        borrowedTimeCard.setDescription("The current player can do 2 additional actions this turn.");
        borrowedTimeCard.setGame(game);
        borrowedTimeCard.setDiscarded(false);
        borrowedTimeCard.setBack("ruta/a/la/imagen/del/reverso.jpg");
        borrowedTimeCard.setImage("ruta/a/la/imagen/del/frente.jpg");
        cardService.save(borrowedTimeCard);

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        // Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(game.getId()))
                .param("cardId", String.valueOf(borrowedTimeCard.getId()))
                .param("characterId", String.valueOf(character.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("turns_added")))
            .andExpect(jsonPath("$.message", is("Turnos añadidos con éxito al jugador.")));

        if(getTestCharacter().getName().equals("Generalist")){
            assertEquals(7, game.getActionsLeft(), "The actions left should increase by 2.");
        }
        else{
            assertEquals(6, game.getActionsLeft(), "The actions left should increase by 2.");
        }

        assertEquals(TurnStage.PLAYER_ACTIONS, game.getTurnStage(), "The turn stage should remain PLAYER_ACTIONS.");
        assertTrue(borrowedTimeCard.getDiscarded(), "The event card should be discarded after use.");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should not give the player two more actions when the event card 'Borrowed Time' is used")
    void shouldNotPlayerHaveTwoMoreActions() throws Exception {

        Character character = getTestCharacter();
        game.setTurnStage(TurnStage.INFECTION_DECK);
        if(character.getName().equals("Generalist")){
            game.setActionsLeft(5);
        }
        else{
            game.setActionsLeft(4);
        }
        gameService.save(game);

        EventCard borrowedTimeCard = new EventCard();
        borrowedTimeCard.setName("Borrowed Time");
        borrowedTimeCard.setDescription("The current player can do 2 additional actions this turn.");
        borrowedTimeCard.setGame(game);
        borrowedTimeCard.setDiscarded(false);
        borrowedTimeCard.setBack("ruta/a/la/imagen/del/reverso.jpg");
        borrowedTimeCard.setImage("ruta/a/la/imagen/del/frente.jpg");
        cardService.save(borrowedTimeCard);

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        // Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(game.getId()))
                .param("cardId", String.valueOf(borrowedTimeCard.getId()))
                .param("characterId", String.valueOf(character.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(false)))
            .andExpect(jsonPath("$.status", is("not_the_time")))
            .andExpect(jsonPath("$.message", is("No es el momento de usar esta carta de evento.")));

        if(getTestCharacter().getName().equals("Generalist")){
            assertEquals(5, game.getActionsLeft(), "The actions left should increase by 2.");
        }
        else{
            assertEquals(4, game.getActionsLeft(), "The actions left should increase by 2.");
        }

        assertEquals(TurnStage.INFECTION_DECK, game.getTurnStage(), "The turn stage should remain PLAYER_ACTIONS.");
        assertFalse(borrowedTimeCard.getDiscarded(), "The event card should not be discarded if the use has not succesfully completed.");
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should successfully put the player in awaiting state when the event card 'Remote Treatment' is active")
    void shouldPutPlayerAwaitingRemovalVirus() throws Exception {

        Character character = getTestCharacter();
        Integer characterId = getTestCharacter().getId();
        Integer gameId = game.getId();

        Game game = character.getGame();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard remoteTreatmentCard = new EventCard();
        remoteTreatmentCard.setName("Remote Treatment");
        remoteTreatmentCard.setDescription("Return any 2 cubes from the board to the supply.");
        remoteTreatmentCard.setBack("RemoteTreatmentBack");
        remoteTreatmentCard.setImage("RemoteTreatmentImage");
        remoteTreatmentCard.setGame(game);
        remoteTreatmentCard.setDiscarded(false);
        cardService.save(remoteTreatmentCard);

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        //Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(gameId))
                .param("cardId", String.valueOf(remoteTreatmentCard.getId()))
                .param("characterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_virus_selection")))
            .andExpect(jsonPath("$.message", is("Seleccione 2 cubos de virus para devolver al suministro.")));

        assertFalse(remoteTreatmentCard.getDiscarded());
        assertTrue(getTestCharacter().getAwaitingVirusSelection());
        assertEquals(getTestCharacter().getNumberVirusSelection(), 2);
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should remove the first cube selected by the player from the board when the event card 'Remote Treatment' is used")
    void shouldRemoveTwoCubesFromBoardFirstVirus() throws Exception {

        Character character = getTestCharacter();
        Integer characterId = getTestCharacter().getId();
        Integer gameId = game.getId();

        Game game = character.getGame();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard remoteTreatmentCard = new EventCard();
        remoteTreatmentCard.setName("Remote Treatment");
        remoteTreatmentCard.setDescription("Return any 2 cubes from the board to the supply.");
        remoteTreatmentCard.setBack("RemoteTreatmentBack");
        remoteTreatmentCard.setImage("RemoteTreatmentImage");
        remoteTreatmentCard.setGame(game);
        remoteTreatmentCard.setDiscarded(false);
        cardService.save(remoteTreatmentCard);

        City city = game.getCities().stream().filter(c -> c.getName().equals("Atlanta")).findFirst().orElseThrow();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        if(city.getViruses().isEmpty()) {
            cityVirusService.addVirus(city, virus, 3);
        }
        CityVirus cityVirus = city.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        //Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(gameId))
                .param("cardId", String.valueOf(remoteTreatmentCard.getId()))
                .param("characterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_virus_selection")))
            .andExpect(jsonPath("$.message", is("Seleccione 2 cubos de virus para devolver al suministro.")));

        //Post to mock the removal of 1 virus
        mockMvc.perform(post("/api/v1/action/removeCityVirus")
                .param("gameId", String.valueOf(gameId))
                .param("cityName", String.valueOf(city.getName()))
                .param("characterId", String.valueOf(characterId))
                .param("virusId", String.valueOf(virus.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("virus_removed_card")))
            .andExpect(jsonPath("$.message", is("1 virus eliminado con éxito. Seleccione otro virus para eliminar.")));

        assertEquals(2, cityVirus.getQuantity());
        assertTrue(getTestCharacter().getAwaitingVirusSelection());
        assertEquals(getTestCharacter().getNumberVirusSelection(), 1);
        assertFalse(remoteTreatmentCard.getDiscarded());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should remove the first and the second cube selected by the player from the board when the event card 'Remote Treatment' is used")
    void shouldRemoveTwoCubesFromBoardSecondVirus() throws Exception {

        Character character = getTestCharacter();
        Integer characterId = getTestCharacter().getId();
        Integer gameId = game.getId();

        Game game = character.getGame();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard remoteTreatmentCard = new EventCard();
        remoteTreatmentCard.setName("Remote Treatment");
        remoteTreatmentCard.setDescription("Return any 2 cubes from the board to the supply.");
        remoteTreatmentCard.setBack("RemoteTreatmentBack");
        remoteTreatmentCard.setImage("RemoteTreatmentImage");
        remoteTreatmentCard.setGame(game);
        remoteTreatmentCard.setDiscarded(false);
        cardService.save(remoteTreatmentCard);

        City city = game.getCities().stream().filter(c -> c.getName().equals("Atlanta")).findFirst().orElseThrow();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        if(city.getViruses().isEmpty()) {
            cityVirusService.addVirus(city, virus, 3);
        }
        CityVirus cityVirus = city.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        //Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(gameId))
                .param("cardId", String.valueOf(remoteTreatmentCard.getId()))
                .param("characterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_virus_selection")))
            .andExpect(jsonPath("$.message", is("Seleccione 2 cubos de virus para devolver al suministro.")));

        //Post to mock the removal of 1 virus
        mockMvc.perform(post("/api/v1/action/removeCityVirus")
                .param("gameId", String.valueOf(gameId))
                .param("cityName", String.valueOf(city.getName()))
                .param("characterId", String.valueOf(characterId))
                .param("virusId", String.valueOf(virus.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("virus_removed_card")))
            .andExpect(jsonPath("$.message", is("1 virus eliminado con éxito. Seleccione otro virus para eliminar.")));

        //Post to mock the removal of the second virus
        mockMvc.perform(post("/api/v1/action/removeCityVirus")
                .param("gameId", String.valueOf(gameId))
                .param("cityName", String.valueOf(city.getName()))
                .param("characterId", String.valueOf(characterId))
                .param("virusId", String.valueOf(virus.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("remote_treatment_used")))
            .andExpect(jsonPath("$.message", is("La carta de evento ha sido utilizada con éxito, 2 virus eliminados.")));

        assertEquals(1, cityVirus.getQuantity());
        assertFalse(getTestCharacter().getAwaitingVirusSelection());
        assertEquals(getTestCharacter().getNumberVirusSelection(), 0);
        assertNull(getTestCharacter().getEventCardSelected());
        assertTrue(remoteTreatmentCard.getDiscarded());
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should not let the player remove a not existent virus from a city")
    void shouldNotRemoveOneCubeFromBoardNoExistentVirus() throws Exception {

        Character character = getTestCharacter();
        Integer characterId = getTestCharacter().getId();
        Integer gameId = game.getId();

        Game game = character.getGame();
        game.setTurnStage(TurnStage.PLAYER_ACTIONS);
        gameService.save(game);

        EventCard remoteTreatmentCard = new EventCard();
        remoteTreatmentCard.setName("Remote Treatment");
        remoteTreatmentCard.setDescription("Return any 2 cubes from the board to the supply.");
        remoteTreatmentCard.setBack("RemoteTreatmentBack");
        remoteTreatmentCard.setImage("RemoteTreatmentImage");
        remoteTreatmentCard.setGame(game);
        remoteTreatmentCard.setDiscarded(false);
        cardService.save(remoteTreatmentCard);

        City city = game.getCities().stream().filter(c -> c.getViruses().isEmpty()).findFirst().orElseThrow();
        Virus virus = virusService.findByGame(game).stream().findFirst().orElseThrow();
        cityVirusService.addVirus(city, virus, 0);

        CityVirus cityVirus = city.getViruses().stream().findFirst().orElseThrow();
        cityVirusService.save(cityVirus);

        // Crear y asignar una carta de evento que permita mover a cualquier ciudad

        //Post to mock the use of the event card
        mockMvc.perform(post("/api/v1/action/useEventCard")
                .param("gameId", String.valueOf(gameId))
                .param("cardId", String.valueOf(remoteTreatmentCard.getId()))
                .param("characterId", String.valueOf(characterId))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(true)))
            .andExpect(jsonPath("$.status", is("waiting_virus_selection")))
            .andExpect(jsonPath("$.message", is("Seleccione 2 cubos de virus para devolver al suministro.")));

        //Post to mock the removal of 1 virus
        mockMvc.perform(post("/api/v1/action/removeCityVirus")
                .param("gameId", String.valueOf(gameId))
                .param("cityName", String.valueOf(city.getName()))
                .param("characterId", String.valueOf(characterId))
                .param("virusId", String.valueOf(virus.getId()))
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.success", is(false)))
            .andExpect(jsonPath("$.status", is("no_viruses")))
            .andExpect(jsonPath("$.message", is("No hay virus de este tipo en la ciudad.")));

        assertEquals(0, cityVirus.getQuantity());
        assertTrue(getTestCharacter().getAwaitingVirusSelection());
        assertEquals(getTestCharacter().getNumberVirusSelection(), 2);
        assertFalse(remoteTreatmentCard.getDiscarded());
        assertNotNull(getTestCharacter().getEventCardSelected());
    }

}
