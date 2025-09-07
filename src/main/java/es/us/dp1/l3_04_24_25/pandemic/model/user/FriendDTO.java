package es.us.dp1.l3_04_24_25.pandemic.model.user;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FriendDTO {
    private Integer id;
    private String username;
    public FriendDTO(Integer id, String username) {
        this.id = id;
        this.username = username;
    }
}
