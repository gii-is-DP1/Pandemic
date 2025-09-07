package es.us.dp1.l3_04_24_25.pandemic.characters;

import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.character.MoveCityRequest;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.repositories.character.CharacterRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.character.MoveCityRequestRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.city.CityRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.game.GameRepository;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import io.qameta.allure.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Epic("Game Management")
@Feature("Move City Request Repository")
public class MoveCityRequestRepositoryTest {

    @Autowired
    private MoveCityRequestRepository moveCityRequestRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private CharacterRepository characterRepository;

    @Autowired
    CityRepository cityRepository;

    private Game game;
    private Character character;
    private Character characterToMove;
    private City city;

    @BeforeEach
    @Step("Setting up the game, users, cities, characters and abilities")
    void setUp() {
        game = new Game();
        game.setName("Test Game");
        game.setDifficulty(Difficulty.BEGINNER);
        game.setIsPrivate(false);
        game.setMatch(new ArrayList<>());
        gameRepository.save(game);
        character = new Character();
        character.setGame(game);
        characterRepository.save(character);
        characterToMove = new Character();
        characterToMove.setGame(game);
        characterRepository.save(characterToMove);
        city = new City();
        city.setGame(game);
        cityRepository.save(city);
    }

    @Test
    @Transactional
    @Story("H22, as a player I want the game to correctly identify and execute an event")
    @Description("Should retrieve the list of pending requests to move another player to any city after the event card 'Airlift' is used")
    void shouldRetrievePendingMoveCityRequests() {

        MoveCityRequest request = new MoveCityRequest();
        request.setSender(character);
        request.setReceiver(characterToMove);
        request.setCity(city);
        request.setGameId(game.getId()); // Asociar al juego
        request.setStatus(RequestStatus.PENDING);
        MoveCityRequest savedRequest = moveCityRequestRepository.save(request);

        assertEquals(savedRequest.getGameId(), game.getId());
        assertEquals(savedRequest.getSender().getId(), character.getId());
        assertEquals(savedRequest.getReceiver().getId(), characterToMove.getId());
        assertEquals(savedRequest.getCity().getId(), city.getId());

        List<MoveCityRequest> pendingRequests = moveCityRequestRepository.findPendingRequestsByReceiverId(characterToMove.getId(), game.getId());

        assertEquals(1, pendingRequests.size());
    }
}
