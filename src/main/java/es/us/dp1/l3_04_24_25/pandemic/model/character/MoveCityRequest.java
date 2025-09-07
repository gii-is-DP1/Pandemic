package es.us.dp1.l3_04_24_25.pandemic.model.character;

import es.us.dp1.l3_04_24_25.pandemic.model.BaseEntity;
import es.us.dp1.l3_04_24_25.pandemic.model.city.City;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
@Entity
@Table(name = "move_city_request")
public class MoveCityRequest extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "sender_id", nullable = false)
    private Character sender;

    @ManyToOne
    @JoinColumn(name = "receiver_id", nullable = false)
    private Character receiver;

    @ManyToOne
    @JoinColumn(name = "city_id", nullable = false)
    private City city;

    @Column(nullable = false)
    private Integer gameId;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;
}
