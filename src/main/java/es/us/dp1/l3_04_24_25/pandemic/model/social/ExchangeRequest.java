package es.us.dp1.l3_04_24_25.pandemic.model.social;

import es.us.dp1.l3_04_24_25.pandemic.model.BaseEntity;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import es.us.dp1.l3_04_24_25.pandemic.model.cards.Card;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
@Table(name = "exchange_request")
public class ExchangeRequest extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private Character sender;

    @ManyToOne
    @JoinColumn(name = "receiver_id", nullable = false)
    private Character receiver;

    @ManyToOne
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @Column(nullable = false)
    private Integer gameId;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;
}
