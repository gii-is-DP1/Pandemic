package es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard;

import es.us.dp1.l3_04_24_25.pandemic.util.enums.Type;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Entity // Indica que esta es una entidad persistente
@DiscriminatorValue("Crisis") // Especifica el tipo de carta
public class CrisisCard extends GameCard { // Hereda de GameCard

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT") // Define la columna como de tipo TEXT
    private String description;

    @Column(name = "active", nullable = true) // Puede ser nulo para cartas que no son de crisis
    private Boolean active;

    // Constructor
    public CrisisCard() {
        super(); // Llama al constructor de GameCard
    }

    // Constructor adicional para facilitar la creación de instancias
    public CrisisCard(String image, String back, Boolean discarded, Type type, String description, Boolean active) {
        super.setImage(image);
        super.setBack(back);
        super.setDiscarded(discarded);
        super.setType(type);
        this.description = description;
        this.active = active;
    }
}
