package es.us.dp1.l3_04_24_25.pandemic.model.social;

import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExchangeRequestDTO {
    private Integer id;
    private int senderId;
    private String senderName;
    private int receiverId;
    private String receiverName;
    private int cardId;
    private String cardName;
    private int gameId;
    private RequestStatus status;
}
