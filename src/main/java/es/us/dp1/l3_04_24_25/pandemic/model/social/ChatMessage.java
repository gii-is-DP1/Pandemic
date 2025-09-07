package es.us.dp1.l3_04_24_25.pandemic.model.social;

import es.us.dp1.l3_04_24_25.pandemic.model.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class ChatMessage extends BaseEntity {
    @NotEmpty(message = "You have to write a message")
    private String message;
    private String username;
    private String timestamp;
    public ChatMessage(String username, String message, String timestamp) {
        this.message = message;
        this.username = username;
        this.timestamp = timestamp;
    }
    public static ChatMessage of(String username, String message, String timestamp) {
        return new ChatMessage(username, message, timestamp);
    }

    public ChatMessage() {

    }
}
