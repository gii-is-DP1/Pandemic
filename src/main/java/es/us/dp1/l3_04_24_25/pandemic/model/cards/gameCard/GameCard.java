package es.us.dp1.l3_04_24_25.pandemic.model.cards.gameCard;

import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Type;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@DiscriminatorValue("Game") // Especifica el tipo de carta
public class GameCard extends Card {

    @Enumerated(EnumType.STRING)
    @Column(name = "type") // Puede ser nulo para cartas que no son de juego, es decir cartas de infección
    private Type type;

    // Constructor
    public GameCard() {
        super(); // Llama al constructor de Card
    }

    // Constructor adicional para facilitar la creación de instancias
    public GameCard(String image, String back, Boolean discarded, Type type) {
        super.setImage(image);
        super.setBack(back);
        super.setDiscarded(discarded);
        this.type = type;
    }

}
