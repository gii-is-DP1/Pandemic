package es.us.dp1.l3_04_24_25.pandemic.model.character;

import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.CardDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class CharacterDTO {
    private Integer id;
    private String name;
    private Integer gameId;
    private Integer userId;
    private Integer cityId;
    private String cityName;
    private String characterImage;
    private String actionsImage;
    private List<AbilityDTO> abilities;
    private List<CardDTO> cards;
    private Boolean awaitingCitySelection;
    private Integer cardSelectedForFlight;
    private Boolean isSelected_for_exchange;
    private Boolean isExchangeProposalAccepted;
    private Boolean awaitingVirusSelection;
    private Integer numberVirusSelection;
    private Integer eventCardSelected;
    private Boolean awaitingPlayerSelection;
    private Integer idPlayerSelected;
    private Integer idCitySelected;
    public CharacterDTO(Character character) {
        this.id = character.getId();
        this.name = character.getName();
        this.gameId = character.getGame()==null?null:character.getGame().getId();
        this.userId = character.getUser()==null?null:character.getUser().getId();
        this.cityId = character.getActualCity().getId();
        this.cityName = character.getActualCity().getName();
        this.characterImage = character.getCharacterImage();
        this.actionsImage = character.getActionsImage();
        this.awaitingCitySelection = character.getAwaitingCitySelection();
        this.cardSelectedForFlight = character.getCardSelectedForFlight();
        this.isSelected_for_exchange = character.getIsSelectedToExchange();
        this.isExchangeProposalAccepted = character.getIsExchangeProposalAccepted() != null && character.getIsExchangeProposalAccepted();
        this.awaitingVirusSelection = character.getAwaitingVirusSelection();
        this.numberVirusSelection = character.getNumberVirusSelection();
        this.eventCardSelected = character.getEventCardSelected();
        this.awaitingPlayerSelection = character.getAwaitingPlayerSelection();
        this.idPlayerSelected = character.getIdPlayerSelected();
        this.idCitySelected = character.getIdCitySelected();

        List<AbilityDTO> abilities = new ArrayList<>();
        for (Ability ability : character.getAbilities()) {
            AbilityDTO abilityDTO = new AbilityDTO();
            abilityDTO.setId(ability.getId());
            abilityDTO.setCost(ability.getCost());
            abilityDTO.setDescription(ability.getDescription());
            abilityDTO.setCharacterId(ability.getCharacter().getId());

            abilities.add(abilityDTO);
        }
        this.abilities = abilities;

        List<CardDTO> cards = new ArrayList<>();
        for (Card card : character.getCards())
            cards.add(CardDTO.getPlayerHandCardDTO(card));
        this.cards = cards;
    }
}
