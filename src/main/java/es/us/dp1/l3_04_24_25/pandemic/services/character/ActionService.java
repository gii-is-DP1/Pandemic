package es.us.dp1.l3_04_24_25.pandemic.services.character;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.BadRequestException;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CityCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CrisisCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EpidemicCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EventCard;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.character.MoveCityRequest;
import es.us.dp1.l3_04_24_25.pandemic.model.character.MoveCityRequestDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.city.CityVirus;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.Virus;
import es.us.dp1.l3_04_24_25.pandemic.repositories.cards.CardRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.cards.CardService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityService;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityVirusService;
import es.us.dp1.l3_04_24_25.pandemic.services.game.GameService;
import es.us.dp1.l3_04_24_25.pandemic.services.virus.VirusService;
import es.us.dp1.l3_04_24_25.pandemic.util.ActionResponse;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.TurnStage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;


@Service
public class ActionService {

    private static final Logger logger = LoggerFactory.getLogger(ActionService.class);

    private final CardRepository cardRepository;
    private final CharacterService characterService;
    private final CityService cityService;
    private final CardService cardService;
    private final GameService gameService;
    private final CityVirusService cityVirusService;
    private final VirusService virusService;
    private final MoveCityRequestService moveCityRequestService;
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public ActionService(CardRepository cardRepository, CharacterService characterService, CityService cityService, CardService cardService,
                         GameService gameService, CityVirusService cityVirusService, VirusService virusService, MoveCityRequestService moveCityRequestService, SimpMessagingTemplate messagingTemplate) {
        this.cardRepository = cardRepository;
        this.characterService = characterService;
        this.cityService = cityService;
        this.cardService = cardService;
        this.gameService = gameService;
        this.cityVirusService = cityVirusService;
        this.virusService = virusService;
        this.moveCityRequestService = moveCityRequestService;
        this.messagingTemplate = messagingTemplate;
    }


// MOVEMENT

    private void updateGame(Character character, Game game) {
        characterService.save(character);
        game.setActionsLeft(game.getActionsLeft() - 1);
        gameService.save(game);
        if (game.getActionsLeft() <= 0) {
            // Para evitar que se reseten las acciones antes de robar cartas, estas se resetean tras el robo de cartas de infeccion
            game.setTurnStage(TurnStage.PLAYER_DECK);
            game.setCardsToSteal(2);
            gameService.save(game);
        }
        gameService.save(game);
    }

    private boolean updateCardAndCharacterAfterMovement(Game game, Character character, City destination, CityCard cardToUse) {
        character.getActualCity().deleteCharacter(character);
        character.setActualCity(destination);
        character.getCards().remove(cardToUse);
        cardToUse.setDiscarded(true);
        cardToUse.setCharacter(null);
        cardService.save(cardToUse);
        character.getGame().getCards().add(cardToUse);
        gameService.save(character.getGame());
        updateGame(character, game);
        return true;
    }

    //Move character to a neighboring city.
    @Transactional
    public ActionResponse moveCharacterNeighbourCity(int characterId, String cityName, Game game) {

        validateGameStateAndAction(characterId, cityName, game);

        Character character = characterService.findById(characterId);
        City destination = cityService.findCityByNameAndGame(cityName, game);
        logger.info("Comprobamos los datos antes del return1: " + character.getActualCity().getName());
        logger.info("Comprobamos los datos antes del return2: " + character.getActualCity().getConnectedCities());
        logger.info("Comprobamos los datos antes del return3: " + destination.getName());
        logger.info("Comprobamos los datos antes del return4: " + character.getActualCity().getConnectedCities().contains(destination));

        if(character.getActualCity().getConnectedCities().contains(destination)){
            logger.info("Salta true");
            character.getActualCity().deleteCharacter(character);
            character.setActualCity(destination);
            updateGame(character, game);
            removeVirusWhenMovingIfIsMedicAndVaccineDiscovered(character, destination);
            gameService.setTimesMovedNeighbouringCityNoCircularDependency(character.getUser());
            messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
            return new ActionResponse(true, "character_moved", "Personaje movido con éxito a " + cityName + ".");
        } else {
            logger.info("Salta false");
            return new ActionResponse(false, "non_neighbour_city", "La ciudad no es vecina.");
        }
    }

    private void removeVirusWhenMovingIfIsMedicAndVaccineDiscovered(Character character, City destination){
        if(character.getName().equals("Medic")){
            Set<CityVirus> cityViruses = destination.getViruses();
            List<Virus> viruses = cityViruses.stream().map(CityVirus::getVirus).toList();
            for(Virus virus : viruses){
                if(virus.getDiscoveredCure()){
                    CityVirus cityVirus = cityVirusService.getCityVirusByCityAndVirus(destination.getId(), virus.getId());
                    gameService.setRemovedVirusesNoCircularDependency(character.getUser(), cityVirus.getQuantity());
                    virus.setNumber(virus.getNumber() + cityVirus.getQuantity());
                    cityVirus.setQuantity(0);
                    cityVirusService.save(cityVirus);
                    virusService.save(virus);
                    gameService.save(character.getGame());
                }
            }
        }
    }
    //Move character to a city using a card.
    @Transactional
    public ActionResponse moveToCityFlying(int characterId, String cityName, Game game, int cardId) {

        //Comprobar que la acción es válida
        validateGameStateAndAction(characterId, cityName, game);
        validateCrisisNotActive(game);

        Card card = cardRepository.findById(cardId).orElseThrow(() -> new ResourceNotFoundException("Card not found"));

        String cityCardName = card instanceof CityCard ? ((CityCard) card).getName() : null;

        //Comprobar que la carta es válida
        if (cityCardName == null) {
            return new ActionResponse(false, "invalid_card", "La carta no es una CityCard válida.");
        }

        //Ramificación del flujo, en el caso de que coincidan carta y origen, volará a cualquier parte.
        //Si no coinciden, pasará al caso de volar a la ciudad de la carta.
        if (cityCardName.equals(cityName)) {
            Character character = characterService.findById(characterId);
            CityCard cardToUse = (CityCard) card; // ya que sabemos que es CityCard y cityCardName != null
            character.setAwaitingCitySelection(true);
            character.setCardSelectedForFlight(cardToUse.getId());
            characterService.save(character);
            messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
            //La función de ActionResponse es la de poner en espera al jugador para que seleccione la ciudad de destino.
            return new ActionResponse(true, "waiting_for_destination", "Selecciona la ciudad de destino.");
        } else {
            return moveToCityByCardNotPresent(characterId, cityCardName, game);
        }
    }

    //Move character to any city using the card of the city where the character is present.
    @Transactional
    public ActionResponse confirmFlightDestination(int characterId, String cityName, Game game) {

        Character character = characterService.findById(characterId);

        //Comprobar que el personaje efectivamente está esperando una selección de ciudad.
        if (!character.getAwaitingCitySelection()) {
            throw new IllegalStateException("No hay destino pendiente de selección para este personaje.");
        }

        CityCard cardToUse = (CityCard) cardRepository.findById(character.getCardSelectedForFlight())
            .orElseThrow(() -> new ResourceNotFoundException("Card not found"));

        // Ahora sí: mover usando moveToAnyCityWithCurrentCard o similar
        City destination = cityService.findCityByNameAndGame(cityName, game);

        boolean moved = updateCardAndCharacterAfterMovement(game, character, destination, cardToUse);
        if (moved) {
            // Si se ha movido, se quita de la espera al personaje.
            character.setAwaitingCitySelection(false);
            character.setCardSelectedForFlight(null);
            characterService.save(character);
            removeVirusWhenMovingIfIsMedicAndVaccineDiscovered(character, character.getActualCity());
            gameService.setTimesCharterFlightNoCircularDependency(character.getUser());
            gameService.setCityCardsPlayedNoCircularDependency(character.getUser(),1);
            messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
            return new ActionResponse(true, "character_moved", "Personaje movido con éxito a " + cityName + ".");
        }
        return new ActionResponse(false, "unable_to_move", "No se pudo mover el personaje.");
    }

    //Move character to a city using a card for that city, where the character is not present.
    @Transactional
    public ActionResponse moveToCityByCardNotPresent(int characterId, String cityName, Game game) {

        Character character = characterService.findById(characterId);
        City destination = cityService.findCityByNameAndGame(cityName, game);

        CityCard cardToUse = character.getCards().stream()
            .filter(card -> card instanceof CityCard)
            .map(card -> (CityCard) card)
            .filter(cityCard -> cityCard.getName().equals(destination.getName()) && !cityCard.getDiscarded())
            .findFirst()
            .orElse(null);

        if(cardToUse != null && !character.getActualCity().equals(destination)){
            updateCardAndCharacterAfterMovement(game, character, destination, cardToUse);
            removeVirusWhenMovingIfIsMedicAndVaccineDiscovered(character, destination);
            gameService.setTimesDirectFlightNoCircularDependency(character.getUser());
            gameService.setCityCardsPlayedNoCircularDependency(character.getUser(),1);
            messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
            return new ActionResponse(true, "character_moved", "Personaje movido con éxito a " + cityName + ".");
        } else {
            return new ActionResponse(false, "unable_to_move", "No se pudo mover el personaje.");
        }
    }
    public void moveCharacterToCity(Character character, City city, Principal principal) {
        if(!character.getGame().getTurnStage().equals(TurnStage.PLAYER_ACTIONS)) {
            throw new BadRequestException("It is not the player actions turn");
        }
        Character actualCharacterTurn = character.getGame().getCharacters().stream().filter(c-> c.getName()
            .equals(character.getGame().getCharactersOrder().get(character.getGame().getCharacterIndicator()))).findFirst().orElseThrow();
        if(!actualCharacterTurn.getUser().getUsername().equals(principal.getName())) {
            throw new BadRequestException("It is not your turn");
        }
        if(!actualCharacterTurn.getName().equals("Dispatcher")){
            throw new BadRequestException("Only the Dispatcher can move other characters");
        }
        City oldCity = character.getActualCity();
        character.getActualCity().deleteCharacter(character);
        cityService.save(oldCity);
        character.setActualCity(city);
        character.getActualCity().addCharacter(character);
        characterService.save(character);
        cityService.save(character.getActualCity());
        updateGame(character, character.getGame());
        gameService.setPlayersMovedNoCircularDependency(character.getGame().getCharacters().get(character.getGame().getCharacterIndicator()).getUser());
        messagingTemplate.convertAndSend("/topic/match/" + character.getGame().getId(), gameService.mapToDTO(character.getGame()));
    }

// DISCOVERING VACCINES

    // Metodo que permite a un jugador hacer una cura de un virus
    @Transactional
    public void makeVaccine(Character character, Colour colour) {
        City city = character.getActualCity();
        validateLocation(city);

        Virus virus = cityVirusService.getVirusByColour(colour, city.getGame());
        cityVirusService.validateVirusNotCured(virus);

        List<CityCard> cardsToMakeVaccine = getCityCardsForVaccine(character, colour);
        validateCardsForVaccine(cardsToMakeVaccine);
        validateIsPlayerTurn(character);

        discoverCure(virus, cardsToMakeVaccine, character);
        gameService.setVaccinesDiscoveredNoCircularDependency(character.getUser());

        gameService.setCityCardsPlayedNoCircularDependency(character.getUser(),4);
        messagingTemplate.convertAndSend("/topic/match/" + character.getGame().getId(), gameService.mapToDTO(character.getGame()));
    }

    private List<CityCard> getCityCardsForVaccine(Character character, Colour colour) {
        return character.getCards().stream()
            .filter(c -> c instanceof CityCard)
            .map(CityCard.class::cast)
            .filter(c -> c.getColour().equals(colour))
            .limit(4)
            .toList();
    }

    private void discoverCure(Virus virus, List<CityCard> cardsToMakeVaccine, Character character) {
        Game game = character.getGame();

        markCureDiscovered(virus);
        discardCards(cardsToMakeVaccine, character);
        updateGame(character, game);

        if (checkAllCuresDiscovered(game)) {
            gameService.markGameAsVictory(game);
        }
    }

    private void markCureDiscovered(Virus virus) {
        virus.setDiscoveredCure(true);
        virusService.save(virus);
    }

    private void discardCards(List<CityCard> cardsToMakeVaccine, Character character) {
        character.getCards().removeAll(cardsToMakeVaccine);
        characterService.save(character);
        cardsToMakeVaccine.forEach(card -> {
            card.setDiscarded(true);
            card.setCharacter(null);
            cardService.save(card);
            character.getGame().getCards().add(card);
        });
        gameService.save(character.getGame());
    }

    private boolean checkAllCuresDiscovered(Game game) {
        List<Virus> viruses = virusService.findByGame(game);
        return viruses.stream().allMatch(Virus::getDiscoveredCure);
    }


// CURING DISEASE

    // Metodo que permite a un jugador quitar viruses de una ciudad
    // Un jugador podra elegir que virus quitar de una ciudad
    @Transactional
    public ActionResponse removeCityViruses(Integer characterId, Integer virusId, Game game, String cityName) {

        Character character = characterService.findById(characterId);
        validateIsPlayerTurn(character);

        City city = cityService.findCityByNameAndGame(cityName, game);
        City actualCity = character.getActualCity();
        if(!actualCity.equals(city)){
            return new ActionResponse(false, "not_in_city", "El personaje no está en la ciudad correcta");
        }

        CityVirus cityVirus = cityVirusService.getCityVirusByCityAndVirus(city.getId(), virusId);
        Virus virus = virusService.findById(virusId);

        if (cityVirus.getQuantity() <= 0) {
            return new ActionResponse(false, "no_viruses", "No hay virus de este tipo en la ciudad");
        }

        int quantityToRemove = calculateQuantityToRemove(character, cityVirus.getQuantity(), cityVirus.getVirus());
        updateCityVirusAndVirus(cityVirus, virus, quantityToRemove);

        updateGame(character,character.getGame());
        messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
        return new ActionResponse(true, "virus_removed", "Virus eliminados con éxito");
    }

    private int calculateQuantityToRemove(Character character, int currentQuantity, Virus virus) {
        return character.getName().equals("Medic")  || virus.getDiscoveredCure() ? currentQuantity : 1;
    }

    private void updateCityVirusAndVirus(CityVirus cityVirus, Virus virus, int quantityToRemove) {
        cityVirus.setQuantity(cityVirus.getQuantity() - quantityToRemove);
        virus.setNumber(virus.getNumber() + quantityToRemove);

        cityVirusService.save(cityVirus);
        virusService.save(virus);
        gameService.setRemovedVirusesNoCircularDependency(gameService.actualCharacterTurn(virus.getGame()).getUser(), quantityToRemove);
    }



// EXCHANGING CARDS

    @Transactional
    public void exchangeCard(Character giver, Character receiver, Card card) {
        validateExchange(giver, receiver, card);

        performExchange(giver, receiver, card);

        updateGame(giver, giver.getGame());
        gameService.setCardsExchangedNoCircularDependency(giver.getUser());
        gameService.setCardsExchangedNoCircularDependency(receiver.getUser());
        messagingTemplate.convertAndSend("/topic/match/" + giver.getGame().getId(), gameService.mapToDTO(giver.getGame()));
    }

    private void performExchange(Character giver, Character receiver, Card card) {
        giver.getCards().remove(card);
        receiver.getCards().add(card);
        card.setCharacter(receiver);

        characterService.save(giver);
        characterService.save(receiver);
        cardService.save(card);
    }


    public void validateExchange(Character giver, Character receiver, Card card) {
        if(!giver.getGame().getTurnStage().equals(TurnStage.PLAYER_ACTIONS)) {
            throw new BadRequestException("It is not the player actions turn");
        }
        if (!giver.getCards().contains(card)) {
            throw new BadRequestException("The character does not have the card");
        }

        if (receiver.getCards().size() >= cardService.getMaxCardsPerPlayer(giver.getGame())) {
            throw new BadRequestException("The receiver already has the maximum number of cards available at the moment");
        }

        if (!giver.getActualCity().getName().equals(receiver.getActualCity().getName())) {
            throw new BadRequestException("The characters are not in the same city");
        }

        if (!(card instanceof CityCard cityCard)) {
            throw new BadRequestException("Only CityCards can be exchanged.");
        }

        if (!giver.getName().equals("Researcher")) {
            if (!giver.getActualCity().getName().equals(cityCard.getName())) {
                throw new BadRequestException("The character is not in the city of the card");
            }
        }

        validateIsPlayerTurn(giver);
    }


    // Este metodo será llamado por el frontend cuando un jugador quiera descartar una carta de su mazo
    @Transactional
    public void discardCard(Integer characterId, Integer cardId) {
        Character character = characterService.findById(characterId);
        Card card = cardService.findById(cardId);
        if(!character.getGame().getCharactersOrder().get(character.getGame().getCharacterIndicator())
            .equals(character.getName())) {
            throw new BadRequestException("It is not your turn");
        }
        if(card.getCharacter()==null || !card.getCharacter().getId().equals(characterId)){
            throw new BadRequestException("The card does not belong to the character");
        }
        character.getCards().remove(card);
        card.setCharacter(null);
        characterService.save(character);
        card.setDiscarded(true);
        cardService.save(card);
        gameService.setCardsDiscardedNoCircularDependency(character.getUser());
        messagingTemplate.convertAndSend("/topic/match/" + character.getGame().getId(), gameService.mapToDTO(character.getGame()));
    }

    @Transactional
    public void stealPlayerDeckCards(Game game, Character character, Principal principal) {

        cardService.stealPlayerDeckCard_Check(game);
        List<Card> PlayerDeckCards = new ArrayList<>(game.getCards().stream().filter(card-> (card instanceof CityCard || card instanceof EventCard
            || card instanceof  CrisisCard || card instanceof EpidemicCard) && !card.getDiscarded() && card.getCharacter()==null).toList());

        // Si la primera carta es EpidemicCard y la segunda es CrisisCard, las reordenamos
        if ( PlayerDeckCards.size()>1 &&PlayerDeckCards.get(0) instanceof EpidemicCard && PlayerDeckCards.get(1) instanceof CrisisCard) {
            Collections.swap(PlayerDeckCards, 0, 1);
        }
        // Si nos quedamos sin cartas en el mazo de juego, se acaba la partida
        if (PlayerDeckCards.isEmpty()) {
            cityVirusService.loseMatch(game);
        }
        else {
            List<Card> stolenCards = new ArrayList<>();

            for (int i = 0; i < game.getCardsToSteal(); i++) {
                Card card = PlayerDeckCards.get(i);
                stolenCards.add(card);
            }
            if (!stolenCards.isEmpty()) {
                // Se roba solo una carta la de indice 0, si habia 2 para robar, la que seria de indice 1, es decir la segunda,
                // la siguiente vez que se llame al metodo sera la de  indice 0, ya que la otra se descarto y el stream de player deck itera sobre unas cartas que siguen el mismo orden siempre
                if(!stolenCards.get(0).getImage().equals("/resources/images/cards/crisisCards/Contamination.jpg")) {
                    cardService.stealCorrespondentTypeOfCard(character, game, stolenCards.get(0));
                }
                else {
                    manageCrisis_Contamination(game, character, principal);

                    stolenCards.get(0).setDiscarded(true);
                    cardService.save(stolenCards.get(0));
                }
                gameService.setCorrespondentTypeOfCardDrawnNoCircularDependency(character.getUser(),stolenCards.get(0));
                if (game.getCardsToSteal() == 0) {
                    game.setTurnStage(TurnStage.INFECTION_DECK);
                    game.setCardsInfectionCounter(0);
                }
            }
        }
        gameService.save(game);
        messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
    }

    public void manageCrisis_Contamination(Game game, Character character, Principal principal) {
        if(!game.getTurnStage().equals(TurnStage.PLAYER_DECK)) {
            throw new BadRequestException("It is not the time to steal a crisis card");
        }
        Character characterActual = game.getCharacters().stream().filter(c-> c.getName()
            .equals(game.getCharactersOrder().get(game.getCharacterIndicator()))).findFirst().orElse(null);
        if(!characterActual.getUser().getUsername().equals(principal.getName())) {
            throw new BadRequestException("It is not your turn");
        }
        City centralCity = character.getActualCity();
        List<City> neighboringCities = centralCity.getConnectedCities();
        Virus virus = virusService.findByColour( cardService.findCardByColourOfTheCity(game,centralCity).getColour(), game
        );
        List<City> neighboringCitiesCopy = new ArrayList<>(neighboringCities);
        for (City neighboringCity : neighboringCitiesCopy) {
            cityVirusService.addVirusesToCity(neighboringCity, virus, 1, game,neighboringCity);
        }
        game.setCardsToSteal(game.getCardsToSteal()-1);
        gameService.save(game);
    }

    // general method that deals with stealing cards from the infection deck
    @Transactional
    public void stealInfectionCard(Game game) {
        int cardsToSteal = cardService.getCardsToSteal(game);
        int difference = Math.abs(game.getCardsInfectionCounter() - cardsToSteal);
        CrisisCard crisis = cardService.findLogisticsFailureCrisis(game);
        // Si está activa One Quiet Night
        if (game.getQuietNightActive()) {
            // Verificamos que se cumple si la crisis 'Logistics Failure' está activa
            if (crisis != null && crisis.getActive()) {
                if(difference > 1) {
                    cardService.infectCity(game);
                    game.setCardsInfectionCounter(game.getCardsInfectionCounter() + 1);
                    gameService.save(game);
                }
                else if (difference == 1) {
                    cardService.infectCity(game);
                    crisis.setActive(false);
                    cardService.save(crisis);
                    game.updateCharacterIndicator();
                    game.setTurnStage(TurnStage.PLAYER_ACTIONS);
                    game.setQuietNightActive(false);
                    if (game.getCharactersOrder().get(game.getCharacterIndicator()).equals("Generalist")) {
                        game.setActionsLeft(5);
                    } else {
                        game.setActionsLeft(4);
                    }
                    gameService.save(game);
                }
                else {
                    throw new IllegalStateException("The game is in an invalid state");
                }
            }
            // Si la crisis 'Logistics Failure' no está activa, la fase de infección no ocurre y en cualquier caso se salta al turno del siguiente jugador
            else{
                game.updateCharacterIndicator();
                game.setTurnStage(TurnStage.PLAYER_ACTIONS);
                game.setQuietNightActive(false);
                if (game.getCharactersOrder().get(game.getCharacterIndicator()).equals("Generalist")) {
                    game.setActionsLeft(5);
                } else {
                    game.setActionsLeft(4);
                }
                gameService.save(game);
            }
        }
        else{
            // Si no está activa One Quiet Night
            if (difference > 1) {
                // Marcar la carta como usada (o descartar, según la lógica) y guarda el estado actualizado
                cardService.infectCity(game);
                game.setCardsInfectionCounter(game.getCardsInfectionCounter() + 1);
                gameService.save(game);
            }
            // crisis event
            // if the crisis 'Logistics Failure' is active, the infection phase is done twice
            else if ((crisis != null && crisis.getActive()) && difference == 1) {
                cardService.infectCity(game);
                game.setCardsInfectionCounter(0);
                gameService.save(game);
                crisis.setActive(false);
                cardService.save(crisis);
            }
            // Una vez termina la fase de infección, se actualiza el número de acciones restantes, el indicador de personaje y la fase de turno
            else if ((crisis == null || !crisis.getActive()) && difference == 1) {
                cardService.infectCity(game);
                game.updateCharacterIndicator();
                game.setTurnStage(TurnStage.PLAYER_ACTIONS);
                game.setCardsInfectionCounter(game.getCardsInfectionCounter() + 1);
                gameService.save(game);

                if (game.getCharactersOrder().get(game.getCharacterIndicator()).equals("Generalist"))
                    game.setActionsLeft(5);
                else game.setActionsLeft(4);
                gameService.save(game);
            } else {
                throw new IllegalStateException("The game is in an invalid state");
            }
        }
        messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
    }

    // Esto es por si cancela el intercambio, es decir que cierre el modal, el handleClose ese vaya
    @Transactional
    public void cancelExchange(Character requester){
        requester.setIsExchangeProposalAccepted(false);
        characterService.save(requester);
        messagingTemplate.convertAndSend("/topic/match/" + requester.getGame().getId(), gameService.mapToDTO(requester.getGame()));
    }

    // Handle the use of event cards
    @Transactional
    public ActionResponse useEventCard(Game game, EventCard eventCard, Integer characterId) {

        switch (eventCard.getDescription()) {
            case "Move 1 pawn to any city." -> {
                Character character = characterService.findById(characterId);
                character.setAwaitingPlayerSelection(true);
                character.setEventCardSelected(eventCard.getId());
                characterService.save(character);
                gameService.setEventCardsPlayedNoCircularDependency(game.getCharacters().stream().filter(c->c.getName().equals(game.getCharactersOrder().get(game.getCharacterIndicator()))).findFirst().orElseThrow().getUser());
                messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
                return new ActionResponse(true, "waiting_player_selection", "Selecciona el jugador que desea mover de ciudad.");
            }
            case "The current player can do 2 additional actions this turn." -> {
                if(game.getTurnStage().equals(TurnStage.PLAYER_ACTIONS)){
                    game.setActionsLeft(game.getActionsLeft() + 2);
                    Character character = characterService.findById(characterId);
                    character.getCards().remove(eventCard);
                    eventCard.setCharacter(null);
                    characterService.save(character);
                    eventCard.setDiscarded(true);
                    cardService.save(eventCard);
                    gameService.setEventCardsPlayedNoCircularDependency(game.getCharacters().stream().filter(c->c.getName().equals(game.getCharactersOrder().get(game.getCharacterIndicator()))).findFirst().orElseThrow().getUser());
                    messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
                    return new ActionResponse(true, "turns_added", "Turnos añadidos con éxito al jugador.");
                } else {
                    return new ActionResponse(false, "not_the_time", "No es el momento de usar esta carta de evento.");
                }
            }
            case "Return any 2 cubes from the board to the supply." -> {
                Character character = characterService.findById(characterId);
                character.setAwaitingVirusSelection(true);
                character.setNumberVirusSelection(2);
                character.setEventCardSelected(eventCard.getId());
                characterService.save(character);
                gameService.setEventCardsPlayedNoCircularDependency(game.getCharacters().stream().filter(c->c.getName().equals(game.getCharactersOrder().get(game.getCharacterIndicator()))).findFirst().orElseThrow().getUser());
                messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
                return new ActionResponse(true, "waiting_virus_selection", "Seleccione 2 cubos de virus para devolver al suministro.");
            }
            case "Skip the Draw Infection Cards Step this turn." -> {
                game.setQuietNightActive(true);
                gameService.save(game);
                Character character = characterService.findById(characterId);
                character.getCards().remove(eventCard);
                characterService.save(character);
                eventCard.setCharacter(null);
                eventCard.setDiscarded(true);
                cardService.save(eventCard);
                messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
                return new ActionResponse(true, "skip_infection", "'One Quiet Night' utilizada correctamente.");
            }
            default -> {
                return new ActionResponse(false, "unknown_card", "Unknown event card: " + eventCard.getDescription());
            }
        }
    }

    // Select a character to move to any city using the event card Airlift.
    @Transactional
    public ActionResponse selectPlayerToMoveEventCard(Game game, Integer characterId, Integer characterToMoveId) {
        Character character = characterService.findById(characterId);
        if (!character.getAwaitingPlayerSelection()) {
            return new ActionResponse(false, "no_player_pending", "El jugador no está pendiente de seleccionar personaje para mover");
        }
        character.setAwaitingPlayerSelection(false);
        character.setAwaitingCitySelection(true);
        character.setIdPlayerSelected(characterToMoveId);
        characterService.save(character);
        messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
        return new ActionResponse(true, "waiting_city_selection", "Selecciona la ciudad de destino para el personaje.");
    }

    // Select a city to move character to any city using the event card Airlift.
    @Transactional
    public ActionResponse selectFlightDestinationEventCard(int characterId, String cityName, Game game) {

        Character character = characterService.findById(characterId);

        //Comprobar que el personaje efectivamente está esperando una selección de ciudad.
        if (character.getAwaitingCitySelection()) {
            City city = cityService.findCityByNameAndGame(cityName, game);
            character.setIdCitySelected(city.getId());
            character.setAwaitingCitySelection(false);
            characterService.save(character);
            messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
            return new ActionResponse(true, "waiting_handle_move", "Esperando a que el jugador seleccionado decida.");
        }
        else{
            return new ActionResponse(false, "no_destiny_pending", "No hay destino pendiente de selección para este personaje.");
        }
    }

    // Handle the move of a character to any city using the event card Airlift.
    @Transactional
    public ActionResponse handleMoveCharacter(Integer characterId, String cityName, Integer gameId) {

        Character character = characterService.findById(characterId);
        Game game = gameService.findGameById(gameId);
        City city = cityService.findCityByNameAndGame(cityName, game);

        if (character.getIdPlayerSelected() == null) {
            return new ActionResponse(false, "no_character_selected", "No hay personaje seleccionado.");
        }

        ActionResponse selectionResponse = selectFlightDestinationEventCard(characterId, cityName, game);
        if (!selectionResponse.isSuccess()) {
            return selectionResponse;
        }

        // Si éxito: mover directamente o crear solicitud
        if (character.getId().equals(character.getIdPlayerSelected())) {
            return moveCityPlayer(character, character, city);
        } else {
            MoveCityRequestDTO createdRequest = moveCityRequestService.createMoveCityRequest(character, character.getIdPlayerSelected(), city, gameId);
            // Notificar o lo que necesites
            messagingTemplate.convertAndSend("/topic/moveRequest/" + gameId, createdRequest);
            return new ActionResponse(true, "request_created", "Petición de movimiento creada.");
        }
    }

    @Transactional
    public ActionResponse acceptMoveCityPlayer(int requestId, RequestStatus status) {

        MoveCityRequest request = moveCityRequestService.findById(requestId);
        ActionResponse response;

        City city = request.getCity();
        Character sender = request.getSender();
        Character receiver = request.getReceiver();
        response = moveCityPlayer(sender, receiver, city);

        request.setStatus(status);
        moveCityRequestService.save(request);
        return response;
    }

    // Esto es por si cancela el intercambio, es decir que cierre el modal, el handleClose ese vaya
    @Transactional
    public ActionResponse cancelMoveCityPlayer(int requestId, RequestStatus status){

        MoveCityRequest request = moveCityRequestService.findById(requestId);
        request.getSender().setAwaitingCitySelection(false);
        request.getSender().setEventCardSelected(null);
        request.getSender().setIdPlayerSelected(null);
        request.setStatus(status);
        moveCityRequestService.save(request);
        characterService.save(request.getSender());
        messagingTemplate.convertAndSend("/topic/match/" + request.getSender().getGame().getId(), gameService.mapToDTO(request.getSender().getGame()));
        return new ActionResponse(true, "move_request_cancelled", "Petición de movimiento rechazada con éxito.");
    }

    @Transactional
    public ActionResponse moveCityPlayer(Character selector, Character characterToMove, City destination) {

        characterToMove.setActualCity(destination);
        ActionResponse response;

        if (characterToMove.getActualCity().equals(destination)) {
            // Si se ha movido, se quita de la espera al personaje, se descarta la carta y se actualiza la partida.
            selector.setAwaitingCitySelection(false);
            updateGameAfterEventCardUse(selector);
            selector.setIdPlayerSelected(null);
            characterService.save(selector);
            characterService.save(characterToMove);
            removeVirusWhenMovingIfIsMedicAndVaccineDiscovered(characterToMove, characterToMove.getActualCity());
            gameService.setTimesCharterFlightNoCircularDependency(characterToMove.getUser());
            response = new ActionResponse(true, "character_moved", "Personaje movido con éxito a " + destination + ".");
        }
        else{
            response = new ActionResponse(false, "unable_to_move", "No se pudo mover el personaje.");
        }

        gameService.setEventCardsPlayedNoCircularDependency(selector.getUser());
        gameService.setPlayersMovedNoCircularDependency(characterToMove.getUser());
        messagingTemplate.convertAndSend("/topic/match/" + selector.getGame().getId(), gameService.mapToDTO(selector.getGame()));
        return response;
    }

    @Transactional
    public ActionResponse selectVirusToReturnEventCard(Integer characterId, Game game, String cityName, Integer virusId) {
        Character character = characterService.findById(characterId);
        if (!character.getAwaitingVirusSelection()) {
            return new ActionResponse(false, "no_virus_pending", "No hay virus pendientes de eliminación para este personaje.");
        }
        City city = cityService.findCityByNameAndGame(cityName, game);
        Virus virus = virusService.findById(virusId);
        CityVirus cityVirus = cityVirusService.getCityVirusByCityAndVirus(city.getId(), virusId);

        if (cityVirus.getQuantity() <= 0) {
            return new ActionResponse(false, "no_viruses", "No hay virus de este tipo en la ciudad.");
        }
        updateCityVirusAndVirusEventCard(cityVirus, virus);
        character.setNumberVirusSelection(character.getNumberVirusSelection() - 1);
        if (character.getNumberVirusSelection() == 0) {
            character.setAwaitingVirusSelection(false);
            updateGameAfterEventCardUse(character);
            characterService.save(character);
            messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
            return new ActionResponse(true, "remote_treatment_used", "La carta de evento ha sido utilizada con éxito, 2 virus eliminados.");
        }
        messagingTemplate.convertAndSend("/topic/match/" + game.getId(), gameService.mapToDTO(game));
        return new ActionResponse(true, "virus_removed_card", "1 virus eliminado con éxito. Seleccione otro virus para eliminar.");
    }

// UTIL

    private void validateGameStateAndAction(int characterId, String cityName, Game game) {
        Character character = characterService.findById(characterId);
        boolean isPlayerTurn = game.getCharactersOrder().get(game.getCharacterIndicator()).
            equals(character.getName());
        isPlayerTurn(game, isPlayerTurn);
        // Valida si los objetos existen, aunque no los retorna
        cityService.findCityByNameAndGame(cityName, game);
    }

    private void validateIsPlayerTurn(Character character) {
        Game game = character.getGame();
        boolean isPlayerTurn = game.getCharactersOrder().get(game.getCharacterIndicator()).
            equals(character.getName());
        isPlayerTurn(game, isPlayerTurn);
    }

    public void validateIsInfectionStageAndCharacterTurn(Character character) {
        Game game = character.getGame();
        if (!game.getTurnStage().equals(TurnStage.INFECTION_DECK)) {
            throw new BadRequestException("It is not the infection deck turn");
        }
        if (!game.getCharactersOrder().get(game.getCharacterIndicator()).equals(character.getName())) {
            throw new BadRequestException("It is not your turn");
        }
    }

    private void isPlayerTurn(Game game, boolean isPlayerTurn) {
        boolean isPlayerActionTurn = game.getTurnStage().equals(TurnStage.PLAYER_ACTIONS);
        boolean areActionsLeft = game.getActionsLeft() > 0;
        if (!isPlayerActionTurn) {
            throw new BadRequestException("It is not the player actions turn");
        }
        else if (!isPlayerTurn) {
            throw new BadRequestException("It is not your turn");
        }
        if (!areActionsLeft) {
            throw new BadRequestException("No actions left for this turn.");
        }
    }

    private void validateCrisisNotActive(Game game) {

        // check if a crisis is active that prevents us from flying
        CrisisCard crisis_isActive = game.getCards().stream()
            .filter(c -> c instanceof CrisisCard)
            .filter(c -> ((CrisisCard) c).getName().equals("Planes Grounded"))
            .map(c -> (CrisisCard) c)
            .findFirst()
            .orElse(null);

        if (crisis_isActive != null && crisis_isActive.getActive()) {
            throw new BadRequestException("Planes are grounded, you cannot fly");
        }
    }

    private void validateLocation(City city) {
        if (!city.getName().equals("Atlanta")) {
            throw new BadRequestException("You must be in Atlanta to make a vaccine");
        }
    }

    private void validateCardsForVaccine(List<CityCard> cardsToMakeVaccine) {
        if (cardsToMakeVaccine.size() != 4) {
            throw new BadRequestException("You need 4 cards of the same colour to make a vaccine");
        }
    }
    private void updateCityVirusAndVirusEventCard(CityVirus cityVirus, Virus virus) {
        cityVirus.setQuantity(cityVirus.getQuantity() - 1);
        virus.setNumber(virus.getNumber() + 1);

        cityVirusService.save(cityVirus);
        virusService.save(virus);
        gameService.setRemovedVirusesNoCircularDependency(gameService.actualCharacterTurn(virus.getGame()).getUser(), 1);
    }

    private void updateGameAfterEventCardUse(Character selector) {
        Card card = cardService.findById(selector.getEventCardSelected());
        card.setCharacter(null);
        card.setDiscarded(true);
        cardService.save(card);
        selector.getCards().remove(card);
        selector.setEventCardSelected(null);
    }

}
