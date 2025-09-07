package es.us.dp1.l3_04_24_25.pandemic.model.character;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AbilityDTO {
    private Integer id;
    private Boolean cost;
    private String description;
    private Integer characterId;
}
