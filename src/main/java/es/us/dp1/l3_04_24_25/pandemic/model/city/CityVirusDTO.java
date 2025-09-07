package es.us.dp1.l3_04_24_25.pandemic.model.city;

import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CityVirusDTO {
    private Integer id;
    private Integer virusId;
    private Colour colour;
    private Integer quantity;
    private Integer gameId;
    private Integer cityId;

    public CityVirusDTO() {}

    public CityVirusDTO(CityVirus cityVirus) {
        this.id = cityVirus.getId();
        this.virusId = cityVirus.getVirus().getId();
        this.colour = cityVirus.getVirus().getColour();
        this.quantity = cityVirus.getQuantity();
        this.gameId = cityVirus.getGame().getId();
        this.cityId = cityVirus.getCity().getId();
    }
}
