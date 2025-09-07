package es.us.dp1.l3_04_24_25.pandemic.model.social;

import es.us.dp1.l3_04_24_25.pandemic.model.BaseEntity;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class InvitationMessage extends BaseEntity {
    private String message;
    @ManyToOne
    @JoinColumn(name="senderId")
    private User sender;
    @ManyToOne
    @JoinColumn(name="receiverId")
    private User receiver;


}
