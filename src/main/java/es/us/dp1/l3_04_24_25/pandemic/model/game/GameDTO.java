package es.us.dp1.l3_04_24_25.pandemic.model.game;

import es.us.dp1.l3_04_24_25.pandemic.model.cards.CardDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.character.CharacterDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.social.ChatMessage;
import es.us.dp1.l3_04_24_25.pandemic.model.city.CityDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.virus.VirusDTO;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.TurnStage;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class GameDTO {
    private Integer id;
    private String name;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer creatorId;
    private List<ChatMessage> messages;
    private StatusGame status;
    private Boolean isPrivate;
    private String codeLobby;
    private Boolean isVictory;
    private Difficulty difficulty;
    private Boolean quietNightActive;
    private Integer infectionLevel;
    private Integer outbreakLevel;
    private Set<CityDTO> cities;
    private List<CardDTO> cards;
    private List<CharacterDTO> characters;
    private Integer characterIndicator;
    private Integer actionsLeft;
    private TurnStage turnStage;
    private List<VirusDTO> viruses;
    private List<String> charactersOrder;
    private Boolean playerCardDeckVisible;
    private Boolean infectionCardDeckVisible;
}
