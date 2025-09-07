package es.us.dp1.l3_04_24_25.pandemic.services.statistic;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CityCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.CrisisCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EpidemicCard;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.EventCard;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Achievement;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Statistics;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.repositories.statistic.StatisticsRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatisticsService {
    private final StatisticsRepository statisticsRepository;
    private final UserService userService;
    private final AchievementService achievementService;
    @Autowired
    public StatisticsService(StatisticsRepository statisticsRepository, UserService userService, AchievementService achievementService) {
        this.statisticsRepository = statisticsRepository;
        this.userService = userService;
        this.achievementService = achievementService;
    }
    public void saveStatistics(Statistics statistics) {
        statisticsRepository.save(statistics);
    }
    public void setTotalMatches(User user){
        user.getStatistics().setTotalMatches(user.getStatistics().getTotalMatches() + 1);
        Achievement achievement = achievementService.getAchievementByName("Experiencia basica")
            .orElseThrow(() -> new ResourceNotFoundException("Achievement", "name", "Experiencia basica"));
        Achievement achievement2 = achievementService.getAchievementByName("Explorador")
            .orElseThrow(() -> new ResourceNotFoundException("Achievement", "name", "Explorador"));
        if(user.getStatistics().getTotalMatches()==achievement.getThreshold()){
            user.getAchievements().add(achievement);
            user.setHasSeenNewAchievement(false);
            userService.saveUser(user);
        }
        if(user.getStatistics().getTotalMatches()==achievement2.getThreshold()){

            user.getAchievements().add(achievement2);
            user.setHasSeenNewAchievement(false);
            userService.saveUser(user);
        }
    }
    public void setInitialPlayerDeckCardsDrawn(User user){
        List<Card> cityCards = user.getCharacters().get(user.getCharacters().size()-1).getCards().stream().filter(card -> (card instanceof CityCard)).toList();
        List<Card> eventCards = user.getCharacters().get(user.getCharacters().size()-1).getCards().stream().filter(card -> (card instanceof EventCard)).toList();
        user.getStatistics().setCityCardDrawn(user.getStatistics().getCityCardDrawn() + cityCards.size());
        user.getStatistics().setEventCardDrawn(user.getStatistics().getEventCardDrawn() + eventCards.size());
    }
    public void setCharactersAverage(User user){
        switch (user.getCharacters().get(user.getCharacters().size()-1).getName()){
            case "Generalist":
                user.getStatistics().setAverageTimesGeneralist(statisticsRepository.findAverageTimesGeneralistByUser(user.getId()));
                break;
            case "Medic":
                user.getStatistics().setAverageTimesMedic(statisticsRepository.findAverageTimesMedicByUser(user.getId()));
                break;
            case "Researcher":
                user.getStatistics().setAverageTimesResearcher(statisticsRepository.findAverageTimesResearcherByUser(user.getId()));
                break;
            case "Dispatcher":
                user.getStatistics().setAverageTimesDispatcher(statisticsRepository.findAverageTimesDispatcherByUser(user.getId()));
                break;
        }
    }
    public void setFirstAndLastTurn(Game game, User user){
        if(game.getCharactersOrder().get(0).contains(user.getCharacters().get(user.getCharacters().size()-1).getName())){
            user.getStatistics().setFirstTurns(user.getStatistics().getFirstTurns() + 1);
        }
        if(game.getCharactersOrder().get(game.getCharacters().size()-1).contains(user.getCharacters().get(user.getCharacters().size()-1).getName())){
            user.getStatistics().setLastTurns(user.getStatistics().getLastTurns() + 1);
        }
    }
    public void setDifficultyMostPlayed(User user){
        user.getStatistics().setDifficultyMostPlayed(statisticsRepository.findMostPlayedDifficultyByUser(user.getId()).get(0));
    }
    private Long calculateWonMatches(User user){
        return Math.round((Double.parseDouble(user.getStatistics().getWinMatchesAverage())*user.getStatistics().getTotalMatches()));
    }
    public void setWinMatches(Game game){
        for(User user: game.getMatch()) {
            user.getStatistics().setWinMatchesAverage(statisticsRepository.findAverageWinRateByUser(user.getId()).toString());
            saveStatistics(user.getStatistics());
            Achievement achievement = achievementService.getAchievementByName("Experto")
                .orElseThrow(() -> new ResourceNotFoundException("Achievement", "name", "Experto"));
            if(calculateWonMatches(user)==achievement.getThreshold()){
                user.getAchievements().add(achievement);
                user.setHasSeenNewAchievement(false);
                userService.saveUser(user);
            }
        }
    }
    public void setRemovedViruses(User user, Integer quantity){
        user.getStatistics().setVirusesRemoved(user.getStatistics().getVirusesRemoved() + quantity);
        Achievement achievement = achievementService.getAchievementByName("Erradicador de Epidemias")
            .orElseThrow(() -> new ResourceNotFoundException("Achievement", "name", "Erradicador de Epidemias"));
        if(user.getStatistics().getVirusesRemoved() >= achievement.getThreshold() && !user.getAchievements().contains(achievement)){
            user.getAchievements().add(achievement);
            user.setHasSeenNewAchievement(false);
            userService.saveUser(user);
        }
    }
    public void setTimesMovedNeighbouringCity(User user){
        user.getStatistics().setTimesMovedNeighbouringCity(user.getStatistics().getTimesMovedNeighbouringCity() + 1);
        Achievement achievement = achievementService.getAchievementByName("Paso a Paso")
            .orElseThrow(() -> new ResourceNotFoundException("Achievement", "name", "Paso a Paso"));
        if(user.getStatistics().getTimesMovedNeighbouringCity() == achievement.getThreshold()) {
            user.getAchievements().add(achievement);
            user.setHasSeenNewAchievement(false);
            userService.saveUser(user);
        }
    }
    private void unlockFlightAchievement(User user){
        Achievement achievement = achievementService.getAchievementByName("Sobrevolando el Problema")
            .orElseThrow(() -> new ResourceNotFoundException("Achievement", "name", "Sobrevolando el Problema"));
        if(user.getStatistics().getTimesDirectFlight()+user.getStatistics().getTimesCharterFlight() == achievement.getThreshold()) {
            user.getAchievements().add(achievement);
            user.setHasSeenNewAchievement(false);
            userService.saveUser(user);
        }
    }
    public void setTimesDirectFlight(User user){
        user.getStatistics().setTimesDirectFlight(user.getStatistics().getTimesDirectFlight() + 1);
        unlockFlightAchievement(user);
    }
    public void setTimesCharterFlight(User user){
        user.getStatistics().setTimesCharterFlight(user.getStatistics().getTimesCharterFlight() + 1);
        unlockFlightAchievement(user);
    }
    public void setVaccinesDiscovered(User user){
        user.getStatistics().setVaccinesDiscovered(user.getStatistics().getVaccinesDiscovered() + 1);
        Achievement achievement = achievementService.getAchievementByName("Ingeniero de la Salud")
            .orElseThrow(() -> new ResourceNotFoundException("Achievement", "name", "Ingeniero de la Salud"));
        if(user.getStatistics().getVaccinesDiscovered() == achievement.getThreshold()) {
            user.getAchievements().add(achievement);
            user.setHasSeenNewAchievement(false);
            userService.saveUser(user);
        }
    }
    public void setCardsDiscarded(User user){
        user.getStatistics().setCardsDiscarded(user.getStatistics().getCardsDiscarded() + 1);
    }
    public void setCardsExchanged(User user){
        user.getStatistics().setCardsExchanged(user.getStatistics().getCardsExchanged() + 1);
    }
    public void setPlayersMoved(User user) {
        user.getStatistics().setPlayersMoved(user.getStatistics().getPlayersMoved() + 1);
    }
    public void setTimePlayed(Game game){
        Integer time = (int) game.getDuration().toMinutes();
        for(User user: game.getMatch()) {
            user.getStatistics().setTotalMinutesPlayed(user.getStatistics().getTotalMinutesPlayed() + time);
            saveStatistics(user.getStatistics());
        }
    }
    public void setCityCardsPlayed(User user, Integer quantity){
        user.getStatistics().setCityCardsPlayed(user.getStatistics().getCityCardsPlayed() + quantity);
    }
    public void setEventCardsPlayed(User user){
        user.getStatistics().setEventCardsPlayed(user.getStatistics().getEventCardsPlayed() + 1);
    }
    public void setCorrespondentTypeOfCardDrawn(User user, Card card){
        if(card instanceof CityCard){
            setCityCardDrawn(user);
        }else if(card instanceof EventCard){
            setEventCardDrawn(user);
        }else if (card instanceof CrisisCard){
            setCrisisCardDrawn(user);
        }
        else if(card instanceof EpidemicCard){
            setEpidemicCardDrawn(user);
        }
        else {
            setInfectionsCardDrawn(user);
        }
    }
    private void setInfectionsCardDrawn(User user){
        user.getStatistics().setInfectionsCardDrawn(user.getStatistics().getInfectionsCardDrawn() + 1);
    }
    private void setCrisisCardDrawn(User user){
        user.getStatistics().setCrisisCardDrawn(user.getStatistics().getCrisisCardDrawn() + 1);
    }
    private void setEpidemicCardDrawn(User user){
        user.getStatistics().setEpidemicCardDrawn(user.getStatistics().getEpidemicCardDrawn() + 1);
    }
    private void setCityCardDrawn(User user){
        user.getStatistics().setCityCardDrawn(user.getStatistics().getCityCardDrawn() + 1);
    }
    private void setEventCardDrawn(User user){
        user.getStatistics().setEventCardDrawn(user.getStatistics().getEventCardDrawn() + 1);
    }
    public Statistics getStatistics(Integer userId){
        User user = userService.findUserNotDTO(userId);
        return user.getStatistics();
    }
}
