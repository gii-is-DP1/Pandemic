package es.us.dp1.l3_04_24_25.pandemic.model.social;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InvitationMessageDTO {
    private Integer id;
    private String message;
    private String senderUserName;
    private String receiverUserName;

}
