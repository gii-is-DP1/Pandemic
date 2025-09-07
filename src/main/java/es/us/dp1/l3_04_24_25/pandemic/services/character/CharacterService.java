package es.us.dp1.l3_04_24_25.pandemic.services.character;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CityCard;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.character.CharacterDTO;
import es.us.dp1.l3_04_24_25.pandemic.repositories.character.CharacterRepository;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;

import org.jpatterns.gof.BuilderPattern;
import org.jpatterns.gof.PrototypePattern;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
// Se aplica el patrón Builder y Prototype para la creación de objetos de la clase Character
@BuilderPattern.ConcreteBuilder
@PrototypePattern.ConcretePrototype
public class CharacterService {

    private final CharacterRepository characterRepository;
    private final UserService userService;

    @Autowired
    public CharacterService(CharacterRepository characterRepository,
                            UserService userService) {
        this.characterRepository = characterRepository;
        this.userService = userService;

    }

// REPOSITORY QUERIES

    public void save(Character character) { characterRepository.save(character); }
    public Character findById(int id) {
        return characterRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Character not found"));
    }
    public List<Character> findAll() { return characterRepository.findAll(); }
    public List<Character> findByGame(Game game) { return characterRepository.findByGame(game); }

    public Character findByUserAndGame(String name, Integer gameId) {
        return characterRepository.findByUserAndGame(name, gameId).orElseThrow(()->new ResourceNotFoundException("Character not found"));
    }

// INITIALIZING

    public void initializeCharacters(Game game) {
        List<User> lobby = game.getMatch();
        List<Character> characters = characterRepository.findUnassignedCharacters();
        Collections.shuffle(characters);

        City atlanta = game.getCityByName("Atlanta");
        if (atlanta == null) {
            throw new IllegalStateException("City of Atlanta not found in the game's graph.");
        }

        for (int i = 0; i < lobby.size(); i++) {
            User player = lobby.get(i);
            Character originalCharacter = characters.get(i);

            // Clone the character for this game
            Character character = new Character();
            BeanUtils.copyProperties(originalCharacter, character, "id", "abilities", "cityCards", "eventCards","turns"); // Exclude ID and collections
            character.setId(null); // Ensure the new character has a unique ID
            character.setUser(player);
            character.setGame(game);
            character.setActualCity(atlanta);
            atlanta.addCharacter(character);
            character.setAbilities(new ArrayList<>()); // Initialize as empty
            character.setCards(new ArrayList<>()); // Initialize as empty
            character.setAwaitingCitySelection(false);
            character.setCardSelectedForFlight(null);
            character.setAwaitingVirusSelection(false);
            character.setNumberVirusSelection(null);
            character.setEventCardSelected(null);
            character.setAwaitingPlayerSelection(false);
            character.setIdPlayerSelected(null);
            character.setIdCitySelected(null);

            // Save the cloned character
            characterRepository.save(character);
            player.addCharacter(character);
            userService.saveUserForGame(player);
            game.getCharacters().add(character);
        }
    }

    public List<Character> getCharacterOrder(Game game) {
        Map<Character,Integer> characterTopCardPopulation = new HashMap<>();
        for (Character character : findByGame(game)) {
            List<Integer> populations = character.getCards().stream()
                .filter(card -> card instanceof CityCard)
                .map(city -> ((CityCard) city).getPopulation())
                .sorted(Comparator.reverseOrder())
                .toList();
            if (populations.isEmpty()) characterTopCardPopulation.put(character,0);
            else characterTopCardPopulation.put(character,populations.get(0));
        }
        return characterTopCardPopulation.entrySet().stream()
            .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
            .map(Map.Entry::getKey)
            .toList();
    }

// DTOs

    // maybe create a module for DTOs
    public CharacterDTO mapCharacterToDTO(Character character){
        return new CharacterDTO(character);
    }
}
