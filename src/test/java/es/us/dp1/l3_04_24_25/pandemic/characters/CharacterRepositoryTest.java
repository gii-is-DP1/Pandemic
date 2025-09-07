package es.us.dp1.l3_04_24_25.pandemic.characters;

import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.repositories.character.CharacterRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@Epic("Game Management")
@Feature("Character Repository")
public class CharacterRepositoryTest {
    @Autowired
    private CharacterRepository characterRepository;
    @Autowired
    private GameRepository gameRepository;
    private Game game;
    private Character character;

    @BeforeEach
    void setUp() {

        game= new Game();
        game.setIsPrivate(true);
        game.setStatus(StatusGame.LOBBY);
        game.setName("Test game");
        game.setDifficulty(Difficulty.BEGINNER);
        game.setCodeLobby("1234");
        gameRepository.save(game);
        character= new Character();
        character.setGame(game);
        characterRepository.save(character);
        Character character2 = new Character();
        characterRepository.save(character2);
        game.setCharacters(new ArrayList<>());
        game.getCharacters().add(character);
        gameRepository.save(game);
    }

    @Test
    @Transactional
    @Story("H14, as a player I want the game to assign characters to a game, assign one to me and find them so I can play.")
    @Description("Should find character by ID")
    void findById() {
        Character foundCharacter = characterRepository.findById(character.getId()).get();
        assertEquals(character, foundCharacter);
    }

    @Test
    @Story("H14, as a player I want the game to assign characters to a game, assign one to me and find them so I can play.")
    @Transactional
    @Description("Should find characters by game")
    void findByGame() {
        assertEquals(1, characterRepository.findByGame(game).size());
    }

    @Test
    @Transactional
    @Story("H14, as a player I want the game to assign characters to a game, assign one to me and find them so I can play.")
    @Description("Should find unassigned characters")
    void findUnassignedCharacters() {
        List<Character> unassignedCharacters = characterRepository.findUnassignedCharacters();
        assertEquals(6, unassignedCharacters.size());
    }
}
