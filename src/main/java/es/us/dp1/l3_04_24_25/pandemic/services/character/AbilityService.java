package es.us.dp1.l3_04_24_25.pandemic.services.character;

import es.us.dp1.l3_04_24_25.pandemic.model.character.Ability;
import es.us.dp1.l3_04_24_25.pandemic.model.character.AbilityDTO;
import es.us.dp1.l3_04_24_25.pandemic.repositories.character.AbilityRepository;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import org.jpatterns.gof.BuilderPattern;
import org.jpatterns.gof.PrototypePattern;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
// Se aplica el patrón Builder y prototipe para la creación de objetos de la clase Ability
@BuilderPattern.ConcreteBuilder
@PrototypePattern.ConcretePrototype
public class AbilityService {
    private final AbilityRepository abilityRepository;
    private final CharacterService characterService;
    @Autowired
    public AbilityService(AbilityRepository abilityRepository, CharacterService characterService) {
        this.abilityRepository = abilityRepository;
        this.characterService = characterService;
    }


// INITIALIZING

    public void initializeAbilities(Game game){
        List<Character> gameCharacters = game.getCharacters();
        for(Character character : gameCharacters){
            List<Ability> originalAbilities = abilityRepository.findAbilitiesByCharacterName(character.getName());
            List<Ability> newAbilities = new ArrayList<>();
            for (Ability originalAbility : originalAbilities) {
                Ability newAbility = new Ability();
                BeanUtils.copyProperties(originalAbility, newAbility, "id", "character"); // Exclude ID and character
                newAbility.setId(null); // Ensure the new ability has a unique ID
                newAbility.setCharacter(character);
                newAbilities.add(newAbility);
                abilityRepository.save(newAbility);
            }
            character.setAbilities(newAbilities);
            characterService.save(character);
        }
    }


// DTOs

    public AbilityDTO mapAbilityToDTO(Ability ability){
        AbilityDTO dto = new AbilityDTO();
        dto.setId(ability.getId());
        dto.setCost(ability.getCost());
        dto.setDescription(ability.getDescription());
        dto.setCharacterId(ability.getCharacter().getId());
        return dto;
    }
}
