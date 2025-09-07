package es.us.dp1.l3_04_24_25.pandemic.model.virus;

import es.us.dp1.l3_04_24_25.pandemic.model.BaseEntity;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.Colour;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Entity
@EqualsAndHashCode(callSuper = true)

public class Virus extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name ="colour", nullable = false)
    private Colour colour;

    @Column(name = "number", nullable = false)
    private Integer number;

    @Column(name="discovered_cure", nullable = false)
    private Boolean discoveredCure;

    @ManyToOne
    @JoinColumn(name = "game_id")
    private Game game;
}
