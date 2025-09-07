package es.us.dp1.l3_04_24_25.pandemic.statistics;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CityCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CrisisCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EpidemicCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EventCard;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Achievement;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Statistics;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.repositories.statistic.StatisticsRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.statistic.AchievementService;
import es.us.dp1.l3_04_24_25.pandemic.services.statistic.StatisticsService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
@Epic("Statistics Management")
@Feature("Statistics Service")
@ExtendWith(MockitoExtension.class)
public class StatisticServiceTest {

    @Mock
    private StatisticsRepository statisticsRepository;

    @Mock
    private User user;

    @Mock
    private Character character;

    @Mock
    private Statistics statistics;

    @Mock
    private Game game;

    @Mock
    private CityCard cityCard;

    @Mock
    private EventCard eventCard;

    @Mock
    private Card card;

    @InjectMocks
    private StatisticsService statisticsService;
    @Mock
    private AchievementService achievementService;

    @Mock
    private UserService userService;

    @BeforeEach
    void setUp() {
        when(user.getStatistics()).thenReturn(statistics);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set total matches")
    void testSetTotalMatches() {
        when(statistics.getTotalMatches()).thenReturn(5);
        when(achievementService.getAchievementByName("Experiencia basica")).thenReturn(Optional.of(new Achievement()));
        when(achievementService.getAchievementByName("Explorador")).thenReturn(Optional.of(new Achievement()));
        statisticsService.setTotalMatches(user);
        verify(statistics).setTotalMatches(6);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set initial player deck cards drawn")
    void testSetInitialPlayerDeckCardsDrawn() {
        when(user.getCharacters()).thenReturn(List.of(character));
        when(character.getCards()).thenReturn(List.of(cityCard, eventCard));
        when(statistics.getCityCardDrawn()).thenReturn(2);
        when(statistics.getEventCardDrawn()).thenReturn(1);
        statisticsService.setInitialPlayerDeckCardsDrawn(user);
        verify(statistics).setCityCardDrawn(3);
        verify(statistics).setEventCardDrawn(2);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set characters average")
    void testSetCharactersAverage() {
        when(user.getCharacters()).thenReturn(List.of(character));
        when(character.getName()).thenReturn("Generalist");
        when(statisticsRepository.findAverageTimesGeneralistByUser(anyInt())).thenReturn(5.0);
        statisticsService.setCharactersAverage(user);
        verify(statistics).setAverageTimesGeneralist(5.0);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set first and last turn")
    void testSetFirstAndLastTurn() {
        when(user.getCharacters()).thenReturn(List.of(character));
        when(character.getName()).thenReturn("Generalist");
        when(game.getCharacters()).thenReturn(List.of(character));
        when(game.getCharactersOrder()).thenReturn(List.of("Generalist", "Medic"));
        when(statistics.getFirstTurns()).thenReturn(1);
        when(statistics.getLastTurns()).thenReturn(1);

        statisticsService.setFirstAndLastTurn(game, user);
        verify(statistics).setFirstTurns(2);
        verify(statistics).setLastTurns(2);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set difficulty most played")
    void testSetDifficultyMostPlayed() {
        when(statisticsRepository.findMostPlayedDifficultyByUser(anyInt())).thenReturn(List.of(Difficulty.STANDARD));
        statisticsService.setDifficultyMostPlayed(user);
        verify(statistics).setDifficultyMostPlayed(Difficulty.STANDARD);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set removed viruses")
    void testSetRemovedViruses() {
        when(statistics.getVirusesRemoved()).thenReturn(10);
        when(achievementService.getAchievementByName(anyString())).thenReturn(Optional.of(new Achievement()));
        when(userService.saveUser(user)).thenReturn(user);
        statisticsService.setRemovedViruses(user, 5);
        verify(statistics).setVirusesRemoved(15);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set times moved to neighboring city")
    void testSetTimesMovedNeighbouringCity() {
        when(statistics.getTimesMovedNeighbouringCity()).thenReturn(3);
        when(achievementService.getAchievementByName("Paso a Paso")).thenReturn(Optional.of(new Achievement()));
        statisticsService.setTimesMovedNeighbouringCity(user);
        verify(statistics).setTimesMovedNeighbouringCity(4);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set times direct flight")
    void testSetTimesDirectFlight() {
        when(statistics.getTimesDirectFlight()).thenReturn(2);
        when(achievementService.getAchievementByName("Sobrevolando el Problema")).thenReturn(Optional.of(new Achievement()));
        statisticsService.setTimesDirectFlight(user);
        verify(statistics).setTimesDirectFlight(3);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set times charter flight")
    void testSetTimesCharterFlight() {
        when(statistics.getTimesCharterFlight()).thenReturn(1);
        when(achievementService.getAchievementByName("Sobrevolando el Problema")).thenReturn(Optional.of(new Achievement()));
        statisticsService.setTimesCharterFlight(user);
        verify(statistics).setTimesCharterFlight(2);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set vaccines discovered")
    void testSetVaccinesDiscovered() {
        when(statistics.getVaccinesDiscovered()).thenReturn(4);
        when(achievementService.getAchievementByName("Ingeniero de la Salud")).thenReturn(Optional.of(new Achievement()));
        statisticsService.setVaccinesDiscovered(user);
        verify(statistics).setVaccinesDiscovered(5);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set cards discarded")
    void testSetCardsDiscarded() {
        when(statistics.getCardsDiscarded()).thenReturn(6);
        statisticsService.setCardsDiscarded(user);
        verify(statistics).setCardsDiscarded(7);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set cards exchanged")
    void testSetCardsExchanged() {
        when(statistics.getCardsExchanged()).thenReturn(3);
        statisticsService.setCardsExchanged(user);
        verify(statistics).setCardsExchanged(4);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set players moved")
    void testSetPlayersMoved() {
        when(statistics.getPlayersMoved()).thenReturn(2);
        statisticsService.setPlayersMoved(user);
        verify(statistics).setPlayersMoved(3);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set time played")
    void testSetTimePlayed() {
        when(game.getDuration()).thenReturn(java.time.Duration.ofMinutes(30));
        when(game.getMatch()).thenReturn(List.of(user));
        when(statistics.getTotalMinutesPlayed()).thenReturn(120);
        statisticsService.setTimePlayed(game);
        verify(statistics).setTotalMinutesPlayed(150);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set city cards played")
    void testSetCityCardsPlayed() {
        when(statistics.getCityCardsPlayed()).thenReturn(5);
        statisticsService.setCityCardsPlayed(user, 3);
        verify(statistics).setCityCardsPlayed(8);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set event cards played")
    void testSetEventCardsPlayed() {
        when(statistics.getEventCardsPlayed()).thenReturn(2);
        statisticsService.setEventCardsPlayed(user);
        verify(statistics).setEventCardsPlayed(3);
    }

    @Test
    @Story("H24, as a player I want the game to keep track of my statistics so that I can see my progress")
    @Description("Should set correspondent type of card drawn")
    void testSetCorrespondentTypeOfCardDrawn() {
        if (card instanceof CityCard) {
            statisticsService.setCorrespondentTypeOfCardDrawn(user, card);
            verify(statistics).setCityCardDrawn(anyInt());
        } else if (card instanceof EventCard) {
            statisticsService.setCorrespondentTypeOfCardDrawn(user, card);
            verify(statistics).setEventCardDrawn(anyInt());
        } else if (card instanceof CrisisCard) {
            statisticsService.setCorrespondentTypeOfCardDrawn(user, card);
            verify(statistics).setCrisisCardDrawn(anyInt());
        } else if (card instanceof EpidemicCard) {
            statisticsService.setCorrespondentTypeOfCardDrawn(user, card);
            verify(statistics).setEpidemicCardDrawn(anyInt());
        } else {
            statisticsService.setCorrespondentTypeOfCardDrawn(user, card);
            verify(statistics).setInfectionsCardDrawn(anyInt());
        }
    }
}
