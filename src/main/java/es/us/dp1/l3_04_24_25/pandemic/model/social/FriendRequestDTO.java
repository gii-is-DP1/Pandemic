package es.us.dp1.l3_04_24_25.pandemic.model.social;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FriendRequestDTO {
    // Getters and setters
    private Integer id;
    private String senderUsername;
    private String receiverUsername;
    private String status;

}
