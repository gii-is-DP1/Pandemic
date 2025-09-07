package es.us.dp1.l3_04_24_25.pandemic.model.cards.infectionCard;

import es.us.dp1.l3_04_24_25.pandemic.model.cards.CardDTO;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InfectionCardDTO extends CardDTO {
    private Colour colour;
    private String nameCity;
}
