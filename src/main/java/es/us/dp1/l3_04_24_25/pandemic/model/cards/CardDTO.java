package es.us.dp1.l3_04_24_25.pandemic.model.cards;

import es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class CardDTO {
    private Integer id;
    private String back;
    private String image;
    private Boolean discarded;
    private Integer gameId;
    private Integer characterId;


    public static CardDTO getPlayerHandCardDTO(Card card) {
        CardDTO dto;

        // city card
        if(card instanceof CityCard){
            dto = new CityCardDTO();
            ((CityCardDTO) dto).setType(((CityCard) card).getType());
            ((CityCardDTO) dto).setName(((CityCard) card).getName());
            ((CityCardDTO) dto).setPopulation(((CityCard) card).getPopulation());
            ((CityCardDTO) dto).setColour(((CityCard) card).getColour());

        // event card
        } else {
            dto = new EventCardDTO();
            ((EventCardDTO) dto).setType(((EventCard) card).getType());
            ((EventCardDTO) dto).setDescription(((EventCard) card).getDescription());
            ((EventCardDTO) dto).setName(((EventCard) card).getName());
        }

        dto.setId(card.getId());
        dto.setBack(card.getBack());
        dto.setImage(card.getImage());
        dto.setDiscarded(card.getDiscarded());
        dto.setGameId(card.getGame().getId());
        if(card.getCharacter()!=null)
            dto.setCharacterId(card.getCharacter().getId());

        return dto;
    }
}
