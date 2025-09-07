package es.us.dp1.l3_04_24_25.pandemic.services.cards;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.BadRequestException;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.CardDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.*;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.infectionCard.InfectionCardDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.Virus;
import es.us.dp1.l3_04_24_25.pandemic.repositories.cards.CardRepository;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.infectionCard.InfectionCard;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.services.character.CharacterService;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.city.CityVirusService;
import es.us.dp1.l3_04_24_25.pandemic.services.virus.VirusService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.TurnStage;
import lombok.Getter;
import lombok.Setter;
import org.jpatterns.gof.BuilderPattern;
import org.jpatterns.gof.PrototypePattern;
import org.slf4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;

@Service
@Getter
@Setter
// Se aplica el patrón Builder y Prototype para la creación de objetos de la clase Card
@BuilderPattern.ConcreteBuilder
@PrototypePattern.ConcretePrototype
public class CardService {

    private final Logger logger = org.slf4j.LoggerFactory.getLogger(CardService.class);
    private final CardRepository cardRepository;
    private final CharacterService characterService;
    private final CityVirusService cityVirusService;
    private final VirusService virusService;
    private final GameRepository gameRepository;
    private final SimpMessagingTemplate messagingTemplate;



    @Autowired
    public CardService(CardRepository cardRepository, CharacterService characterService,
                       CityVirusService cityVirusService, VirusService virusService,
                       GameRepository gameRepository, SimpMessagingTemplate messagingTemplate) {
        this.cardRepository = cardRepository;
        this.characterService = characterService;
        this.cityVirusService = cityVirusService;
        this.virusService = virusService;
        this.gameRepository = gameRepository;
        this.messagingTemplate = messagingTemplate;

    }

// REPOSITORY QUERIES

    public void save(Card card){ cardRepository.save(card); }
    public Card findById(Integer id){
        return cardRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Card not found"));
    }
    public void saveAll(List<Card> cards) { cardRepository.saveAll(cards); }


// INITIALIZING
    public List<Card> initializeCards(Game game) {
        List<Card> unassignedCards = cardRepository.findUnassignedCards();
        Collections.shuffle(unassignedCards);

        int crisisCardsCount = determineCrisisCardsCount(game);

        List<Card> copiedCards = createAndAssignCards(unassignedCards, game, crisisCardsCount);

        distributeCardsToPlayers(game, copiedCards);

        return buildPlayerDeck(game, copiedCards, crisisCardsCount);
    }

    private int determineCrisisCardsCount(Game game) {
        return switch (game.getDifficulty()) {
            case BEGINNER -> 0;
            case STANDARD -> 3;
            case HEROIC -> 6;
        };
    }

    private List<Card> createAndAssignCards(List<Card> unassignedCards, Game game, int crisisCardsCount) {
        return unassignedCards.stream()
            .map(card -> copyCard(card, game, crisisCardsCount))
            .toList();
    }

    private void distributeCardsToPlayers(Game game, List<Card> copiedCards) {
        List<Card> playerCards = copiedCards.stream()
            .filter(card -> card instanceof CityCard || card instanceof EventCard)
            .collect(Collectors.toList());
        Collections.shuffle(playerCards);

        int cardsPerPlayer = game.getCharacters().size() == 2 ? 3 : 2;
        for (Character player : game.getCharacters()) {
            List<Card> dealtCards = new ArrayList<>();
            for (int i = 0; i < cardsPerPlayer; i++) {
                dealtCards.add(playerCards.remove(0));
                dealtCards.get(i).setCharacter(player);
            }
            player.setCards(dealtCards);
            characterService.save(player);
            cardRepository.saveAll(dealtCards);
        }
    }

    private List<Card> buildPlayerDeck(Game game, List<Card> copiedCards, int crisisCardsCount) {
        List<Card> playerCards = copiedCards.stream()
            .filter(card -> card instanceof CityCard || card instanceof EventCard)
            .collect(Collectors.toList());

        List<EpidemicCard> epidemicCards = copiedCards.stream()
            .filter(card -> card instanceof EpidemicCard)
            .map(card -> (EpidemicCard) card)
            .toList();

        List<CrisisCard> crisisCards = copiedCards.stream()
            .filter(card -> card instanceof CrisisCard)
            .map(card -> (CrisisCard) card)
            .toList();

        List<List<Card>> piles = divideIntoPiles(playerCards, epidemicCards);

        List<Card> playerDeck = stackPiles(piles);

        addCrisisCardsToDeck(playerDeck, crisisCards, crisisCardsCount);

        List<InfectionCard> infectionCards = copiedCards.stream()
            .filter(card -> card instanceof InfectionCard)
            .map(card -> (InfectionCard) card)
            .collect(Collectors.toList());

        Collections.shuffle(infectionCards);
        playerDeck.addAll(infectionCards);
        game.setCards(playerDeck);

        return playerDeck;
    }

    private List<List<Card>> divideIntoPiles(List<Card> playerCards, List<EpidemicCard> epidemicCards) {
        List<List<Card>> piles = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            piles.add(new ArrayList<>());
        }

        for (int i = 0; i < playerCards.size(); i++) {
            piles.get(i % 3).add(playerCards.get(i));
        }

        for (int i = 0; i < 3; i++) {
            piles.get(i).add(epidemicCards.get(i));
            Collections.shuffle(piles.get(i));
        }

        return piles;
    }

    private List<Card> stackPiles(List<List<Card>> piles) {
        List<Card> playerDeck = new ArrayList<>();
        for (List<Card> pile : piles) {
            playerDeck.addAll(pile);
        }
        return playerDeck;
    }

    private void addCrisisCardsToDeck(List<Card> playerDeck, List<CrisisCard> crisisCards, int crisisCardsCount) {
        List<CrisisCard> selectedCrisisCards = crisisCards.stream()
            .limit(crisisCardsCount)
            .collect(Collectors.toList());
        Collections.shuffle(selectedCrisisCards);
        playerDeck.addAll(selectedCrisisCards);
        Collections.shuffle(playerDeck);
    }


    private Card copyCard(Card card, Game game, int crisisCardsCount) {
        Card copy;
        switch (card.getClass().getSimpleName()) {
            case "CityCard" -> copy = new CityCard();
            case "EpidemicCard" -> copy = new EpidemicCard();
            case "EventCard" -> copy = new EventCard();
            case "CrisisCard" -> {
                if (crisisCardsCount <= 0) {
                    return null; // No crear más cartas de crisis si se ha alcanzado el límite
                }
                else {
                    copy = new CrisisCard();
                    crisisCardsCount--;
                }
            }
            case "InfectionCard" -> copy = new InfectionCard();
            default -> throw new IllegalArgumentException("Unknown card type: " + card.getClass());
        }
        BeanUtils.copyProperties(card, copy, "id");
        copy.setId(null);
        copy.setGame(game);
        cardRepository.save(copy);
        return copy;
    }

// DTOs
    public CardDTO mapCardToDTO(Card card){
        if(card instanceof CityCard){
            return mapCityCardToDTO((CityCard) card);
        } else if(card instanceof EventCard){
            return mapEventCardToDTO((EventCard) card);
        } else if(card instanceof CrisisCard){
            return mapCrisisCardToDTO((CrisisCard) card);
        } else if(card instanceof EpidemicCard){
            return mapEpidemicCardToDTO((EpidemicCard) card);
        } else if(card instanceof InfectionCard){
            return mapInfectionCardToDTO((InfectionCard) card);
        }
        return null;
    }
    private CityCardDTO mapCityCardToDTO(CityCard cityCard){
        CityCardDTO dto = new CityCardDTO();
        dto.setId(cityCard.getId());
        dto.setBack(cityCard.getBack());
        dto.setImage(cityCard.getImage());
        dto.setDiscarded(cityCard.getDiscarded());
        dto.setGameId(cityCard.getGame().getId());
        if(cityCard.getCharacter()!=null) {
            dto.setCharacterId(cityCard.getCharacter().getId());
        }
        dto.setType(cityCard.getType());
        dto.setName(cityCard.getName());
        dto.setPopulation(cityCard.getPopulation());
        dto.setColour(cityCard.getColour());
        return dto;
    }
    private EventCardDTO mapEventCardToDTO(EventCard eventCard){
        EventCardDTO dto = new EventCardDTO();
        dto.setId(eventCard.getId());
        dto.setBack(eventCard.getBack());
        dto.setImage(eventCard.getImage());
        dto.setDiscarded(eventCard.getDiscarded());
        dto.setName(eventCard.getName());
        dto.setGameId(eventCard.getGame().getId());
        if(eventCard.getCharacter()!=null) {
            dto.setCharacterId(eventCard.getCharacter().getId());
        }
        dto.setType(eventCard.getType());
        dto.setDescription(eventCard.getDescription());
        return dto;
    }
    private CrisisCardDTO mapCrisisCardToDTO(CrisisCard crisisCard){
        CrisisCardDTO dto = new CrisisCardDTO();
        dto.setId(crisisCard.getId());
        dto.setBack(crisisCard.getBack());
        dto.setImage(crisisCard.getImage());
        dto.setDiscarded(crisisCard.getDiscarded());
        dto.setGameId(crisisCard.getGame().getId());
        dto.setType(crisisCard.getType());
        dto.setDescription(crisisCard.getDescription());
        dto.setActive(crisisCard.getActive());
        return dto;
    }
    private EpidemicCardDTO mapEpidemicCardToDTO(EpidemicCard epidemicCard){
        EpidemicCardDTO dto = new EpidemicCardDTO();
        dto.setId(epidemicCard.getId());
        dto.setBack(epidemicCard.getBack());
        dto.setImage(epidemicCard.getImage());
        dto.setDiscarded(epidemicCard.getDiscarded());
        dto.setGameId(epidemicCard.getGame().getId());
        dto.setType(epidemicCard.getType());
        dto.setDescription(epidemicCard.getDescription());
        return dto;
    }
    private InfectionCardDTO mapInfectionCardToDTO(InfectionCard infectionCard) {
        InfectionCardDTO dto = new InfectionCardDTO();
        dto.setId(infectionCard.getId());
        dto.setBack(infectionCard.getBack());
        dto.setImage(infectionCard.getImage());
        dto.setDiscarded(infectionCard.getDiscarded());
        dto.setGameId(infectionCard.getGame().getId());
        dto.setColour(infectionCard.getColour());
        dto.setNameCity(infectionCard.getNameCity());
        return dto;
    }


// STEALING FROM PLAYER DECK

    // checks if it's a valid time to steal a card
    public void stealPlayerDeckCard_Check(Game game) {
        boolean isPlayerDeckState = game.getTurnStage().equals(TurnStage.PLAYER_DECK);
        if (!isPlayerDeckState) {
            throw new BadRequestException("It is not the time to steal a playable card");
        }

    }

    // general method that deals with stealing cards from the player deck
    public void stealCorrespondentTypeOfCard(Character character, Game game, Card card){
        if (card instanceof CityCard || card instanceof EventCard) {
            stealPlayableCard(character, game, card);
        }
        else if (card instanceof CrisisCard) {
            stealCrisisCard((CrisisCard) card, game); // Ya aplica el efecto de CrisisCard
        }
        else  {
            stealEpidemicCard((EpidemicCard) card, game); // Ya aplica el efecto de EpidemicCard
        }
        game.setCardsToSteal(game.getCardsToSteal()-1);
        gameRepository.save(game);
    }

    // case 1: city card or event card stolen
    private void stealPlayableCard(Character character, Game game, Card card) {
        // En el frontend habria que poner un modal por si un player tiene 6 cartas que pueda descartar
        if (character.getCards().size() < getMaxCardsPerPlayer(game)) {
            character.getCards().add(card);
            card.setCharacter(character);
            characterService.save(character);

        }
        // A este else solo se llega si el jugador no descarta una carta de su mazo, que por consecuencia se descarta la recien robada
        else {
            card.setDiscarded(true);
        }
        save(card);

        gameRepository.save(game);
    }

    // case 2: crisis card stolen
    // central method for crisis cards
    public void stealCrisisCard(CrisisCard crisisCard, Game game) {
        // deactivate active crisis
        List<CrisisCard> activeCrisisCards = game.getCards().stream()
            .filter(card -> card instanceof CrisisCard)
            .filter(card -> ((CrisisCard) card).getActive())
            .map(card -> (CrisisCard) card)
            .toList();
        // if there's more than 1 crisis active, throws an exception
        if (activeCrisisCards.size() > 1) throw new IllegalStateException();
            // if there is an active crisis, deactivates it
        else if (activeCrisisCards.size() == 1) {
            CrisisCard activeCrisisCard = activeCrisisCards.get(0);
            activeCrisisCard.setActive(false);
            save(activeCrisisCard);
        }

        // manage crisis depending on its type
        switch (crisisCard.getName()) {
            case "Hot Spot" -> {
                InfectionCard infectionCard = getBottomInfectionCard(game);
                City city = game.getCityByName(infectionCard.getNameCity());
                Virus virus = virusService.findByColour(getBottomInfectionCard(game).getColour(), game);
                cityVirusService.addVirusesToCity(city, virus, 3, game,city);
                infectionCard.setDiscarded(true);
                save(infectionCard);
            }

            case "Logistics Failure", "Planes Grounded" -> setsCrisisAsActive(crisisCard); // these crisis are dealt with in the appropiate methods, as doing so here would be too complex
            case "Limited Options" -> {
                setsCrisisAsActive(crisisCard);
                game.getCharacters().forEach(character -> {
                    if (character.getCards().size() >= 6) {
                        Random random = new Random();
                        int indexToDiscard = random.nextInt(character.getCards().size());
                        Card cardToDiscard = character.getCards().remove(indexToDiscard);
                        cardToDiscard.setDiscarded(true);
                        cardToDiscard.setCharacter(null);
                        save(cardToDiscard);
                        characterService.save(character);
                    }
                });
            }
            case "Sanitation Failure" -> manageCrisis_SanitationFailure(game);
            default -> throw new IllegalArgumentException();
        }

        // discard card
        markCardAsDiscarded(crisisCard);

        gameRepository.save(game);
    }
    // auxiliary methods for dealing with more complex crisis
    private void manageCrisis_SanitationFailure(Game game) {
        Integer infectionLevel = game.getInfectionLevel();
        if (infectionLevel < 4)
            game.setInfectionLevel(infectionLevel+1);
    }

    public CityCard findCardByColourOfTheCity(Game game, City city){
        CityCard card = game.getCards().stream()
            .filter(c -> c instanceof CityCard)
            .map(c -> (CityCard) c)
            .filter(c -> c.getName().equals(city.getName()))
            .findFirst()
            .orElse(null);
        if(card == null) {
            card = game.getCharacters().stream().flatMap(c->c.getCards().stream())
                .filter(c -> c instanceof CityCard)
                .map(c -> (CityCard) c)
                .filter(c -> c.getName().equals(city.getName()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("City card not found"));
        }
        return card;
    }

    // case 3: epidemic card stolen
    public void stealEpidemicCard(EpidemicCard card, Game game) {
        // STEP 1: increment infection method
        if(game.getInfectionLevel()<4) {
            game.setInfectionLevel(game.getInfectionLevel()+1);
        }

        // STEP 2: take the bottom card in the infection deck and place 3 viruses on it
        InfectionCard infectionCard = getBottomInfectionCard(game);
        City city = game.getCityByName(infectionCard.getNameCity());
        Virus virus = virusService.findByColour(infectionCard.getColour(), game);
        cityVirusService.addVirusesToCity(city, virus, 3, game,city);

        // STEP 3: shuffle the discarded infection deck and place it on top
        discardAndShuffleInfectionDeck(infectionCard, game);
        card.setDiscarded(true);
        save(card);

        gameRepository.save(game);
    }
    public void infectCity(Game game){
        InfectionCard selectedCard = getBottomInfectionCard(game);
        selectedCard.setDiscarded(true);
        save(selectedCard);
        // Infectar la ciudad de la carta de infección
        Colour c = selectedCard.getColour();
        Virus virus = virusService.findByColour(c, game);
        City city = game.getCityByName(selectedCard.getNameCity());
        cityVirusService.addVirusesToCity(city, virus,1, game,city);
    }

    public CrisisCard findLogisticsFailureCrisis(Game game) {
        return  game.getCards().stream()
            .filter(c -> c instanceof CrisisCard)
            .filter(c -> ((CrisisCard) c).getName().equals("Logistics Failure"))
            .map(c -> (CrisisCard) c)
            .findFirst()
            .orElse(null);
    }
    // auxiliary method that translates infection level to number of cards to steal
    public int getCardsToSteal(Game game) {
        boolean isInfectionDeckState = game.getTurnStage().equals(TurnStage.INFECTION_DECK);
        if(!isInfectionDeckState) {
            throw new BadRequestException("It is not the time to steal an infection card");
        }
        Integer infectionLevel = game.getInfectionLevel();
        return switch (infectionLevel) {
            case 1, 2 -> 2;
            case 3 -> 3;
            case 4 -> 4;
            default -> throw new IllegalStateException("Unexpected value: " + infectionLevel);
        };
    }


// UTIL

    // Descartar la carta de infección y reorganizar el mazo
    private void discardAndShuffleInfectionDeck(InfectionCard infectionCard, Game game) {
        markCardAsDiscarded(infectionCard);
        List<Card> infectionDeck = new ArrayList<>(getRemainingInfectionDeck(game));
        List<Card> infectionDiscardDeck = new ArrayList<>(getDiscardedInfectionDeck(game));

        shuffleDiscardedDeck(infectionDiscardDeck);
        resetDiscardedFlags(infectionDiscardDeck);

        updateInfectionDeck(game, infectionDeck, infectionDiscardDeck);
    }
    private InfectionCard shuffleInCaseNoInfectionCardsLeft(Game game){
        List<Card> infectionDeck = new ArrayList<>(getRemainingInfectionDeck(game));
        List<Card> infectionDiscardDeck = new ArrayList<>(getDiscardedInfectionDeck(game));

        shuffleDiscardedDeck(infectionDiscardDeck);
        resetDiscardedFlags(infectionDiscardDeck);

        updateInfectionDeck(game, infectionDeck, infectionDiscardDeck);
        return game.getCards().stream()
            .filter(c -> c instanceof InfectionCard && !c.getDiscarded())
            .map(c -> (InfectionCard) c)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No infection cards "));
    }
    // Obtener las cartas que no han sido descartadas del mazo de infección
    private List<Card> getRemainingInfectionDeck(Game game) {
        return game.getCards().stream()
            .filter(c -> c instanceof InfectionCard && !c.getDiscarded())
            .toList();
    }

    // Obtener las cartas descartadas del mazo de infección
    private List<Card> getDiscardedInfectionDeck(Game game) {
        return game.getCards().stream()
            .filter(c -> c instanceof InfectionCard && c.getDiscarded())
            .toList();
    }

    // Barajar el mazo de descartes
    private void shuffleDiscardedDeck(List<Card> infectionDiscardDeck) {
        Collections.shuffle(infectionDiscardDeck);
    }

    // Restablecer las banderas de descarte para las cartas
    private void resetDiscardedFlags(List<Card> infectionDiscardDeck) {
        infectionDiscardDeck.forEach(c -> c.setDiscarded(false));
    }

    // Actualizar el mazo de infección en el juego
    private void updateInfectionDeck(Game game, List<Card> infectionDeck, List<Card> infectionDiscardDeck) {
        // Crear el nuevo mazo combinando los descartes primero y luego el mazo restante
        List<Card> newInfectionDeck = new ArrayList<>(infectionDiscardDeck);
        newInfectionDeck.addAll(infectionDeck);

        // Actualizar las cartas en el juego con las nuevas cartas de infección
        List<Card> updatedDeck = new ArrayList<>(game.getCards().stream()
            .filter(c -> !(c instanceof InfectionCard))
            .toList());
        updatedDeck.addAll(newInfectionDeck);

        game.setCards(updatedDeck);
    }

    // checks the 'Limited Options' crisis and gives how many cards a player can have in their hand
    public int getMaxCardsPerPlayer(Game game) {
        // find relevant crisis card
        CrisisCard limitedOptions = (CrisisCard) game.getCards().stream()
            .filter(c -> c instanceof CrisisCard)
            .filter(c -> ((CrisisCard) c).getName().equals("Limited Options"))
            .findFirst().orElse(null);

        return limitedOptions!=null && limitedOptions.getActive() ? 5 : 6;
    }

    // Obtener la última carta del mazo de infección
    public InfectionCard getBottomInfectionCard(Game game) {
        return game.getCards().stream()
            .filter(c -> c instanceof InfectionCard && !c.getDiscarded())
            .map(c -> (InfectionCard) c)
            .findFirst()
            //.reduce((first, second) -> second)
            .orElseGet(() -> shuffleInCaseNoInfectionCardsLeft(game));
    }

    // sets the given card as discarded
    private void markCardAsDiscarded(Card card) {
        card.setDiscarded(true);
        save(card);
    }

    // sets a crisis card as active
    private void setsCrisisAsActive(CrisisCard card) {
        card.setActive(true);
        save(card);
    }

}
