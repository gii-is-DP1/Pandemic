package es.us.dp1.l3_04_24_25.pandemic.model.virus;

import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VirusDTO {
    private Integer id;
    private Colour colour;
    private Integer number;
    private Boolean discoveredCure;
    private Integer gameId;
}
