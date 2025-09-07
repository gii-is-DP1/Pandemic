package es.us.dp1.l3_04_24_25.pandemic.model.user;

import es.us.dp1.l3_04_24_25.pandemic.model.statistic.AchievementDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Statistics;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UserDTO {
    private Integer id;
    private String username;
    private String authority;
    private Statistics statistics;
    private String profileImage;
    private Boolean hasSeenNewAchievement;
    private List<AchievementDTO> achievements;
}
