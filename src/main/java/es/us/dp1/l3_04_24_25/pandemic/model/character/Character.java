package es.us.dp1.l3_04_24_25.pandemic.model.character;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import es.us.dp1.l3_04_24_25.pandemic.model.NamedEntity;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true, exclude = {"actualCity", "game", "user", "abilities"})
@Entity
@Table(name = "Characters"/*,uniqueConstraints = @UniqueConstraint({"game_id","username"})*/)
public class Character extends NamedEntity {
    @Column(name="characterImage")
    private String characterImage;
    @Column(name="actionsImage")
    private String actionsImage;
    @Column(name = "is_selected_to_exchange", nullable = false)
    private Boolean isSelectedToExchange = false;
    @Column(name="exchangeProposalAccepted")
    private Boolean isExchangeProposalAccepted;
    // secondary primary key
    @ManyToOne
    @JoinColumn(name = "gameId")
    private Game game;
    @ManyToOne
    @JoinColumn(name = "userId")
    private User user;

    // cards in hand
    @OneToMany(mappedBy = "character", fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<Card> cards = new ArrayList<>();

    // special abilities
    @OneToMany(mappedBy = "character", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<Ability> abilities = new ArrayList<>();

    // city the character is at
    @ManyToOne
    @JoinColumn(name = "cityId", referencedColumnName = "id")
    private City actualCity;

    // is awaiting for a city selection
    @Column(name = "awaitingCitySelection")
    private Boolean awaitingCitySelection = false;

    @Column(name = "cardSelectedForFlight")
    private Integer cardSelectedForFlight;

    @Column(name = "awaitingVirusSelection")
    private Boolean awaitingVirusSelection = false;

    @Column(name = "numberVirusSelection")
    private Integer numberVirusSelection;

    @Column (name = "eventCardSelected")
    private Integer eventCardSelected;

    @Column (name = "awaitingPlayerSelection")
    private Boolean awaitingPlayerSelection = false;

    @Column (name = "idPlayerSelected")
    private Integer IdPlayerSelected;

    @Column(name="idCitySelected")
    private Integer idCitySelected;

}
