package es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard;

import es.us.dp1.l3_04_24_25.pandemic.model.cards.CardDTO;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Type;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CityCardDTO extends CardDTO {
    private Type type;
    private String name;
    private Integer population;
    private Colour colour;
}
