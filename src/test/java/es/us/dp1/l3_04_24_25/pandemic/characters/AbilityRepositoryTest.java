package es.us.dp1.l3_04_24_25.pandemic.characters;

import es.us.dp1.l3_04_24_25.pandemic.model.character.Ability;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.repositories.character.AbilityRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.character.CharacterRepository;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@Epic("Game Management")
@Feature("Ability Repository")
public class AbilityRepositoryTest {
    @Autowired
    private AbilityRepository abilityRepository;
    @Autowired
    private CharacterRepository characterRepository;
    private Character character;
    private Character character2;
    private Ability ability;

    @BeforeEach
    void setUp() {
        character = new Character();
        character.setName("Test");
        characterRepository.save(character);
        character2 = new Character();
        character2.setName("Test2");
        characterRepository.save(character2);
        ability = new Ability();
        ability.setCharacter(character);
        abilityRepository.save(ability);
        Ability ability2 = new Ability();
        ability2.setCharacter(character2);
        abilityRepository.save(ability2);
        character.getAbilities().add(ability);
        character2.getAbilities().add(ability2);
        characterRepository.save(character);
        characterRepository.save(character2);
    }

    @Test
    @Transactional
    @Story("H14, as a player I want the game to assign abilities to a character, so I can play.")
    @Description("Should find an ability by id")
    void findById() {
        Ability foundAbility = abilityRepository.findById(ability.getId()).get();
        assertEquals(ability, foundAbility);
    }

    @Test
    @Transactional
    @Story("H14, as a player I want the game to assign abilities to a character, so I can play.")
    @Description("Should find abilities by character name")
    void findAbilitiesByCharacterName() {
        assertEquals(1, abilityRepository.findAbilitiesByCharacterName(character.getName()).size());
        assertEquals(1, abilityRepository.findAbilitiesByCharacterName(character2.getName()).size());
    }
}
