package es.us.dp1.l3_04_24_25.pandemic.model.statistic;

import es.us.dp1.l3_04_24_25.pandemic.model.BaseEntity;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity(name = "Statistics")
public class Statistics extends BaseEntity {
    @Column(name="total_matches", nullable = false, columnDefinition = "int default 0")
    private Integer totalMatches = 0;

    @Column(name="win_matches_average", nullable = false, columnDefinition = "varchar(255) default '0.0'")
    private String winMatchesAverage = "0.0";

    @Column(name="left_matches_average", nullable = false, columnDefinition = "int default 0")
    private Double leftMatchesAverage = 0.0;

    @Column(name="times_moved_neighbouring_city", nullable = false, columnDefinition = "int default 0")
    private Integer timesMovedNeighbouringCity = 0;

    @Column(name= "times_direct_flight", nullable = false, columnDefinition = "int default 0")
    private Integer timesDirectFlight = 0;

    @Column(name="times_charter_flight", nullable = false, columnDefinition = "int default 0")
    private Integer timesCharterFlight = 0;

    @Column(name="viruses_removed", nullable = false, columnDefinition = "int default 0")
    private Integer virusesRemoved = 0;

    @Column(name="city_cards_played", nullable = false, columnDefinition = "int default 0")
    private Integer cityCardsPlayed = 0;

    @Column(name="event_cards_played", nullable = false, columnDefinition = "int default 0")
    private Integer eventCardsPlayed = 0;

    @Column(name = "infections_card_drawn", nullable = false, columnDefinition = "int default 0")
    private Integer infectionsCardDrawn = 0;

    @Column(name = "crisis_card_drawn", nullable = false, columnDefinition = "int default 0")
    private Integer crisisCardDrawn = 0;

    @Column(name="epidemic_card_drawn", nullable = false, columnDefinition = "int default 0")
    private Integer epidemicCardDrawn = 0;

    @Column(name="city_card_drawn", nullable = false, columnDefinition = "int default 0")
    private Integer cityCardDrawn = 0;

    @Column(name="event_card_drawn", nullable = false, columnDefinition = "int default 0")
    private Integer eventCardDrawn = 0;

    @Column(name = "vaccines_discovered", nullable = false, columnDefinition = "int default 0")
    private Integer vaccinesDiscovered = 0;

    @Column(name="cards_discarded", nullable = false, columnDefinition = "int default 0")
    private Integer cardsDiscarded = 0;

    @Column(name="cards_exchanged", nullable = false, columnDefinition = "int default 0")
    private Integer cardsExchanged = 0;

    @Column(name="total_minutes_played", nullable = false, columnDefinition = "int default 0")
    private Integer totalMinutesPlayed = 0;

    @Column(name="first_turns", nullable = false, columnDefinition = "int default 0")
    private Integer firstTurns = 0;

    @Column(name="last_turns", nullable = false, columnDefinition = "int default 0")
    private Integer lastTurns = 0;


    @Column(name="players_moved", nullable = false, columnDefinition = "int default 0")
    private Integer playersMoved = 0;

    @Column(name = "average_times_medic", nullable = false, columnDefinition = "double default 0")
    private Double averageTimesMedic = 0.0;

    @Column(name = "average_times_researcher", nullable = false, columnDefinition = "double default 0")
    private Double averageTimesResearcher = 0.0;

    @Column(name = "average_times_generalist", nullable = false, columnDefinition = "double default 0")
    private Double averageTimesGeneralist = 0.0;

    @Column(name = "average_times_dispatcher", nullable = false, columnDefinition = "double default 0")
    private Double averageTimesDispatcher = 0.0;
    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty_most_played")
    private Difficulty difficultyMostPlayed;
}
