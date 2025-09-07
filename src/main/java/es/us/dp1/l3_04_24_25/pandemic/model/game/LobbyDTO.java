package es.us.dp1.l3_04_24_25.pandemic.model.game;

import es.us.dp1.l3_04_24_25.pandemic.util.enums.Difficulty;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.StatusGame;
import lombok.Getter;
import lombok.Setter;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class LobbyDTO {
    private Integer id;
    private String name;
    private Integer creatorId;
    private Boolean isPrivate;
    private String codeLobby;
    private StatusGame status;
    private Difficulty difficulty;
    private List<String> match;
    private Boolean victory;
    private Duration duration;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

}
