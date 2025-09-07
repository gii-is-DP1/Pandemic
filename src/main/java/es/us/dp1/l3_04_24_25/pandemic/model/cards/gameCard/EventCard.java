package es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard;


import es.us.dp1.l3_04_24_25.pandemic.util.enums.Type;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
@Entity
@DiscriminatorValue("Event") // Especifica el tipo de carta
public class EventCard extends GameCard{

    @Column(name = "description", columnDefinition="TEXT")
    private String description;
    @Column(name = "name")
    private String name;
    // Constructor
    public EventCard() {
        super(); // Llama al constructor de GameCard
    }

    // Constructor adicional para facilitar la creación de instancias
    public EventCard(String image, String back, Boolean discarded, Type type, String description, String name) {
        super.setImage(image);
        super.setBack(back);
        super.setDiscarded(discarded);
        super.setType(type);
        this.description = description;
        this.name = name;
    }
}
