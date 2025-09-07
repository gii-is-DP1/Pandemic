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
@Entity
@DiscriminatorValue("Epidemic") // Especifica el tipo de carta
public class EpidemicCard extends GameCard{
    @Column(name = "description", columnDefinition="TEXT")
    private String description;
    public EpidemicCard() {
        super(); // Llama al constructor de GameCard
    }
    public EpidemicCard(String image, String back, Boolean discarded, Type type, String description) {
        super.setImage(image);
        super.setBack(back);
        super.setDiscarded(discarded);
        super.setType(type);
        this.description = description;
    }

}
