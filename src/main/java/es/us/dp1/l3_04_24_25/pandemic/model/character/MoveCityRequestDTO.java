package es.us.dp1.l3_04_24_25.pandemic.model.character;

import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MoveCityRequestDTO {
    private Integer id;
    private int senderId;
    private int receiverId;
    private int cityId;
    private int gameId;
    private RequestStatus status;
}
