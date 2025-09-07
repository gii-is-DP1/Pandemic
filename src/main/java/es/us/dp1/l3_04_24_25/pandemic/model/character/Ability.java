package es.us.dp1.l3_04_24_25.pandemic.model.character;

import com.fasterxml.jackson.annotation.JsonBackReference;
import es.us.dp1.l3_04_24_25.pandemic.model.BaseEntity;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode(callSuper = true, exclude = {"character"})
@Entity
@Table(name = "Abilities")
public class Ability extends BaseEntity {

    @Column(name = "cost")
    private Boolean cost;

    @Column(name = "description", columnDefinition="TEXT")
    private String description;

    @ManyToOne
    @JoinColumn(name = "character_id")
    @JsonBackReference
    private Character character;
}
