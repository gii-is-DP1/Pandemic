package es.us.dp1.l3_04_24_25.pandemic.model.cards;

import com.fasterxml.jackson.annotation.JsonBackReference;
import es.us.dp1.l3_04_24_25.pandemic.model.BaseEntity;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "card_type", discriminatorType = DiscriminatorType.STRING)
public abstract class Card extends BaseEntity {

    @Column(name = "image", nullable = false) // Imagen no sea nula
    private String image;

    @Column(name = "back", nullable = false)
    private String back;

    @Column(name = "discarded", nullable = false) //  No sea nulo
    private Boolean discarded = false; // Asignar valor predeterminado

    @ManyToOne
    @JoinColumn(name = "game_id") // Foreign key to Game
    private Game game;

    @ManyToOne
    @JsonBackReference
    @JoinColumn(name = "character_id")  // Foreign key to Character
    private Character character;

}
