package es.us.dp1.l3_04_24_25.pandemic.model.game;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import es.us.dp1.l3_04_24_25.pandemic.model.NamedEntity;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.social.ChatMessage;
import es.us.dp1.l3_04_24_25.pandemic.model.city.BoardGraph;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.TurnStage;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@EqualsAndHashCode(of = {"id"})
@Entity
@Table(name = "Games")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class Game extends NamedEntity {

    // times
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    public Duration getDuration() {
        if(startTime == null || endTime == null) return null;
        return Duration.between(startTime, endTime);
    }

    //users
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinTable(name= "matches",joinColumns = @JoinColumn(
        name = "game_id", referencedColumnName = "id"),
        inverseJoinColumns = @JoinColumn(
            name = "user_id", referencedColumnName = "id"),uniqueConstraints = @UniqueConstraint(columnNames={"game_id", "user_id"} ))
    private List<User> match;
    private Integer creatorId;

    // lobby & general info
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private StatusGame status;
    @Column(name="is_private")
    @NotNull
    private Boolean isPrivate;
    private String codeLobby;

    // game info
    @Column(name = "victory")
    private Boolean victory;
    @Column(name = "difficulty")
    @Enumerated(EnumType.STRING)
    @NotNull
    private Difficulty difficulty;

    // game dynamics
    @Column(name = "quietNightActive")
    private Boolean quietNightActive;

    // game dynamics info
    @Column(name = "infection_level")
    private Integer infectionLevel;
    @Column(name = "outbreak_level")
    private Integer outbreakLevel;

    // board
    @OneToMany(fetch = FetchType.EAGER, mappedBy = "game", cascade = CascadeType.ALL)
    private Set<City> cities = new HashSet<>();
    @Transient
    @JsonIgnore
    private BoardGraph boardGraph;

    // cards
    @OneToMany(mappedBy = "game",fetch = FetchType.EAGER, cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    private List<Card> cards = new ArrayList<>();

    // characters and turns
    @OneToMany(mappedBy = "game", fetch = FetchType.EAGER, cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    private List<Character> characters = new ArrayList<>();
    @Column(name = "characterIndicator")
    private Integer characterIndicator; // thought to keep track of whose turn it is
    @Column(name ="actionsLeft")
    private Integer actionsLeft;    // thought to keep track of how many actions are left in the turn
    @Column(name="playerDeckCardVisible", nullable = false, columnDefinition = "boolean default false")
    private Boolean playerDeckCardVisible = false;
    @Column(name="infectionDeckCardVisible", nullable = false, columnDefinition = "boolean default false")
    private Boolean infectionDeckCardVisible = false;
    @Column(name="turnStage")
    @Enumerated(EnumType.STRING)
    private TurnStage turnStage;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "game_id")
    private List<ChatMessage> messages= new ArrayList<>();

    private Integer cardsToSteal=2;
    private Integer cardsInfectionCounter=0;
    public City getCityByName(String cityName) {
        return cities.stream()
            .filter(city -> city.getName().equals(cityName))
            .findFirst()
            .orElse(null);
    }
    @Column(name = "charactersOrder")
    @ElementCollection
    private List<String> charactersOrder = new ArrayList<>();
    public void addCity(City city){
        this.cities.add(city);
    }

    public String generateCodeLobby() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder code;

        code = new StringBuilder(8);
        for (int i = 0; i < 8; i++) {
            int index = random.nextInt(characters.length());
            code.append(characters.charAt(index));
        }
        return code.toString();
    }

    // updates the next turn's character
    public void updateCharacterIndicator() {
        if (characterIndicator.equals(characters.size()-1)) characterIndicator = 0;
        else characterIndicator++;
    }
    public void addCharacter(Character character) {
        characters.add(character);
    }
}
