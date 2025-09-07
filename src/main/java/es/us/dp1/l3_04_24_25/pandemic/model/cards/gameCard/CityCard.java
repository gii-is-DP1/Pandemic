package es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard;

import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Type;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Entity // Indica que esta es una entidad persistente
@DiscriminatorValue("City") // Especifica el tipo de carta
public class CityCard extends GameCard { // Hereda de GameCard

    @Column(name = "name", nullable = true) // Puede ser nulo para cartas que no son de ciudad
    private String name;

    @Column(name = "population", nullable = true) // Puede ser nulo para cartas que no son de ciudad
    private Integer population;

    @Enumerated(EnumType.STRING)
    @Column(name = "cityColour", nullable = true) // Puede ser nulo para cartas que no son de ciudad ni de infección
    private Colour colour;

    // Constructor
    public CityCard() {
        super(); // Llama al constructor de GameCard
    }

    // Constructor adicional para facilitar la creación de instancias
    public CityCard(String image, String back, Boolean discarded, Type type, String name, Integer population, Colour colour) {
        super.setImage(image);
        super.setBack(back);
        super.setDiscarded(discarded);
        super.setType(type);
        this.name = name;
        this.population = population;
        this.colour = colour;
    }
}
