package es.us.dp1.l3_04_24_25.pandemic.model.social;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import es.us.dp1.l3_04_24_25.pandemic.model.BaseEntity;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
@Getter
@Setter
@Entity
@Table(name = "friend_requests")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class FriendRequest extends BaseEntity {

    @ManyToOne
    @JoinColumn(name = "sender_id")
    private User sender;

    @ManyToOne
    @JoinColumn(name = "receiver_id")
    private User receiver;

    @Enumerated(EnumType.STRING)
    private RequestStatus status;
}
