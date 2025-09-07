package es.us.dp1.l3_04_24_25.pandemic.controllers.character;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.BadRequestException;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EventCard;
import es.us.dp1.l3_04_24_25.pandemic.model.character.CharacterDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.services.cards.CardService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.ActionService;
import es.us.dp1.l3_04_24_25.pandemic.services.character.CharacterService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityService;
import es.us.dp1.l3_04_24_25.pandemic.services.game.GameService;
import es.us.dp1.l3_04_24_25.pandemic.util.ActionResponse;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/action")
@Tag(name = "Actions", description = "The Player Actions Management API")
public class ActionController {

    private final ActionService actionService;
    private final GameService gameService;
    private final CharacterService characterService;
    private final CardService cardService;
    private final CityService cityService;

    @Autowired
    public ActionController(ActionService actionService, GameService gameService,
                            CharacterService characterService, CardService cardService, CityService cityService) {
        this.actionService = actionService;
        this.gameService = gameService;
        this.characterService = characterService;
        this.cardService = cardService;
        this.cityService = cityService;
    }

    /**
     * Endpoint to move a character to a neighboring city.
     */
    @Operation(summary = "Move a character to a neighboring city", description = "Move a character to a neighboring city")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Character moved successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Not on your turn, not a valid city or not in the right turn stage", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game, city or character not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/movement/neighbor")
    public ResponseEntity<ActionResponse> moveToNeighboringCity(
        @Parameter(description = "Character ID that is going to move") @RequestParam int characterId,
        @Parameter(description = "City name to move to") @RequestParam String cityName,
        @Parameter(description = "Game ID of the game the character is in") @RequestParam int gameId

    ) {
        Game game = gameService.findGameById(gameId);
        ActionResponse response =  actionService.moveCharacterNeighbourCity(characterId, cityName, game);

        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Endpoint to move a character to a city using a card.
     */
    //Desde frontend se enviará el id del personaje, la ciudad actual del personaje, la partida y el id de la carta
    //La función de esto es generar un endpoint unificado para el vuelo, y no tener que hacer un endpoint para cada tipo de vuelo, con las validaciones en frontend que eso supondría
    //Además se generaba el problema de la selección a cualquier ciudad, que no estaba contemplado en el diseño original
    @Operation(summary = "Move a character to a city using a card", description = "Move a character to a city using a card")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Character moved successfully or waiting for the choice of city", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Not on your turn on not in the right turn stage", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game, city, character or cardId not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/movement/cardCity")
    public ResponseEntity<ActionResponse> moveToCityByCard(
        @Parameter(description = "Character ID that is going to move") @RequestParam int characterId,
        @Parameter(description = "City name to move to") @RequestParam String cityName,
        @Parameter(description = "Game ID of the game the character is in") @RequestParam int gameId,
        @Parameter(description = "Card to be used") @RequestParam int cardId
    ) {
        Game game = gameService.findGameById(gameId);
        ActionResponse response = actionService.moveToCityFlying(characterId, cityName, game, cardId);

        if (response.isSuccess()) {
            if ("waiting_for_destination".equals(response.getMessage())) {
                return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
            }
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @GetMapping("/character")
    public ResponseEntity<CharacterDTO> getCharacter(
        @RequestParam String name,
        @RequestParam Integer gameId
        ) {
        Character character = characterService.findByUserAndGame(name, gameId);
        return ResponseEntity.ok(new CharacterDTO(character));
    }

    /**
     * Endpoint to select the city where the player wants to move.
     */
    //Endpoint para la selección a cualquier ciudad, que ocurrirá mientras el jugador esté en el proceso de elección
    @Operation(summary = "Select a character to move it to any city using the event card 'Airlift'", description = "Select a character to any city using 'Airlift'")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Character selected successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Player not pending of selection of character", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game, character or selected character not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/movement/selectCharacter")
    public ResponseEntity<ActionResponse> selectCharacter(
        @RequestParam int gameId,
        @RequestParam int characterId,
        @RequestParam int selectedCharacterId
    ) {

        Game game = gameService.findGameById(gameId);

        ActionResponse response = actionService.selectPlayerToMoveEventCard(game, characterId, selectedCharacterId);

        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Endpoint to select the city where the player wants to move.
     */
    //Endpoint para la selección a cualquier ciudad, que ocurrirá mientras el jugador esté en el proceso de elección
    @Operation(summary = "Move a character to any city using 'Airlift'", description = "Move a character to any city using the event card 'Airlift'")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Character moved successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Not on your turn on not in the right turn stage", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game, city or character not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/movement/airlift")
    public ResponseEntity<ActionResponse> selectDestinationEventCard(
        @RequestParam int characterId,
        @RequestParam int gameId,
        @RequestParam String cityName
    ) {

        ActionResponse response = actionService.handleMoveCharacter(characterId, cityName, gameId);

        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Endpoint to select the city where the player wants to move.
     */
    //Endpoint para la selección a cualquier ciudad, que ocurrirá mientras el jugador esté en el proceso de elección
    @Operation(summary = "Move a character to any city  using the card of the current city", description = "Move a character to any city the card of the current city")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Character moved successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Not on your turn on not in the right turn stage", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game, city or character not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/movement/selectDestination")
    public ResponseEntity<ActionResponse> selectDestination(
        @RequestParam int characterId,
        @RequestParam int gameId,
        @RequestParam String cityName
    ) {

        Game game = gameService.findGameById(gameId);
        Character character = characterService.findById(characterId);
        ActionResponse response;

        if(character.getCardSelectedForFlight() != null){
            response = actionService.confirmFlightDestination(characterId, cityName, game);
        }
        else{
            response = new ActionResponse(false, "bad_request", "Request is not valid");
        }
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Endpoint para que un jugador utilice una carta de evento.
     */
    @Operation(summary = "A player uses an event card", description = "Allows a player to use the event card that he selects.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Event card used successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Not on your turn on not in the right turn stage", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game, character, virus, or cityName not found", content =  @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content =  @Content(schema = @Schema))
    })
    @PostMapping("/useEventCard")
    public ResponseEntity<ActionResponse> useEventCard(
        @RequestParam int gameId,
        @RequestParam int cardId,
        @RequestParam int characterId) {

            // Obtener el juego y la carta de evento
            Game game = gameService.findGameById(gameId);
            Card card = cardService.findById(cardId);

            // Llamar al método useEventCard para aplicar los efectos de la carta
            ActionResponse response = actionService.useEventCard(game, (EventCard) card, characterId);

            if (response.isSuccess()) {
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Endpoint para que un jugador elimine virus de su ciudad actual.
     */
    @Operation(summary = "Remove viruses from the current city", description = "Allows a player to remove viruses from their current city.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Viruses removed successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Not on your turn on not in the right turn stage", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game, character, virus, or cityName not found", content =  @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content =  @Content(schema = @Schema))
    })
    @PostMapping("/removeCityVirus")
    public ResponseEntity<ActionResponse> removeCityViruses(
        @RequestParam int characterId,
        @RequestParam int gameId,
        @RequestParam int virusId,
        @RequestParam String cityName
    ) {
        Game game = gameService.findGameById(gameId);
        Character character = characterService.findById(characterId);
        ActionResponse response;

        //Según el estado del jugador se distingue que clase de selección se está realizando
        if(character.getAwaitingVirusSelection()){
            response = actionService.selectVirusToReturnEventCard(characterId, game, cityName, virusId);
        }
        else {
            response = actionService.removeCityViruses(characterId, virusId, game, cityName);
        }
        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @Operation(summary = "Make a vaccine for a virus", description = "Allows a player to make a vaccine for a virus.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Vaccine made successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game, character, or virus not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/makeVaccine")
    public ResponseEntity<ActionResponse> makeVaccine(
        @RequestParam int characterId,
        @RequestParam String colour
    ) {
        try {
            Character character = characterService.findById(characterId);
            Colour virusColour = Colour.valueOf(colour.toUpperCase());
            actionService.makeVaccine(character, virusColour);
            return ResponseEntity.ok(new ActionResponse(true, "vaccine_made", "Vaccine made successfully."));
        } catch (BadRequestException | ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ActionResponse(false, "bad_request", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ActionResponse(false, "internal_error", "An internal error occurred."));
        }
    }

    @Operation(summary = "Discard a card", description = "Allows a player to discard a card from their hand.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Card discarded successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game, character, or card not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/discardCard")
    public ResponseEntity<ActionResponse> discardCard(
        @RequestParam int characterId,
        @RequestParam int cardId
    ) {
        try {
            actionService.discardCard(characterId, cardId);
            return ResponseEntity.ok(new ActionResponse(true, "card_discarded", "Card discarded successfully."));
        } catch (BadRequestException | ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ActionResponse(false, "bad_request", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ActionResponse(false, "internal_error", "An internal error occurred."));
        }
    }

    @Operation(summary = "Steal player deck card", description = "Steal cards from the player deck")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cards stolen successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game or character not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/stealPlayerDeckCard")
    public ResponseEntity<ActionResponse> stealPlayerDeckCards(
        @Parameter(description = "Character ID that is going to steal cards") @RequestParam int characterId,
        @Parameter(description = "Game ID of the game the character is in") @RequestParam int gameId,
        Principal principal
    ) {
        try {
            Character character = characterService.findById(characterId);
            Game game = gameService.findGameById(gameId);
            actionService.stealPlayerDeckCards(game, character,  principal);
            return ResponseEntity.ok(new ActionResponse(true, "cards_stolen", "Cards stolen successfully."));
        } catch (BadRequestException | ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ActionResponse(false, "bad_request", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ActionResponse(false, "internal_error", "An internal error occurred."));
        }
    }

    @Operation(summary = "Steal infection card", description = "Steal a card from the infection deck")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Infection card stolen successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/stealInfectionCard")
    public ResponseEntity<ActionResponse> stealInfectionCard(
        @Parameter(description = "Game ID of the game") @RequestParam int gameId, @Parameter(description = "Character ID that is going to steal the card") @RequestParam int characterId
    ) {
        try {
            Game game = gameService.findGameById(gameId);
            Character character = characterService.findById(characterId);
            actionService.validateIsInfectionStageAndCharacterTurn(character);
            actionService.stealInfectionCard(game);
            return ResponseEntity.ok(new ActionResponse(true, "infection_card_stolen", "Infection card stolen successfully."));
        } catch (BadRequestException | ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ActionResponse(false, "bad_request", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ActionResponse(false, "internal_error", "An internal error occurred."));
        }
    }

    @Operation(summary = "Move a character to a specified city", description = "Allows the Dispatcher to move a character to a specified city.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Character moved successfully", content = @Content(schema = @Schema(allOf = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Bad request", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "404", description = "Game, character, or city not found", content = @Content(schema = @Schema)),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content(schema = @Schema))
    })
    @PostMapping("/moveCharacterToCity")
    public ResponseEntity<ActionResponse> moveCharacterToCity(
        @Parameter(description = "Id of the character to move") @RequestParam int characterId,
        @Parameter(description = "Id of the city to move the character to") @RequestParam String cityName,
        Principal principal
    ) {
        try {
            Character character = characterService.findById(characterId);
            City city = cityService.findCityByNameAndGame(cityName, character.getGame());
            actionService.moveCharacterToCity(character, city, principal);
            return ResponseEntity.ok(new ActionResponse(true, "character_moved", "Character moved successfully."));
        } catch (BadRequestException | ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ActionResponse(false, "bad_request", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ActionResponse(false, "internal_error", "An internal error occurred."));
        }
    }

}
