package es.us.dp1.l3_04_24_25.pandemic.model.cards.infectionCard;

import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Entity
@DiscriminatorValue("Infection") // Especifica el tipo de carta
public class InfectionCard extends Card { // Hereda de Card

    @Enumerated(EnumType.STRING)
    @Column(name="infectionColour")
    private Colour colour; // Color de infección

    @Column(name="nameCity")
    private String nameCity; // Nombre de la ciudad

    // Constructor
    public InfectionCard() {
        super(); // Llama al constructor de Card
    }
}
