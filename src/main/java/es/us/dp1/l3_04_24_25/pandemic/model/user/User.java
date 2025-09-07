package es.us.dp1.l3_04_24_25.pandemic.model.user;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import es.us.dp1.l3_04_24_25.pandemic.model.social.FriendRequest;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Achievement;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Statistics;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import es.us.dp1.l3_04_24_25.pandemic.model.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import es.us.dp1.l3_04_24_25.pandemic.model.character.Character;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "appusers")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "id")
public class User extends BaseEntity {

	@Column(unique = true)
	String username;

	String password;
    @Column(name="count_games_left", nullable = false, columnDefinition = "int default 0")
    private Integer countGamesLeft = 0;

	@NotNull
	@ManyToOne(optional = false)
	@JoinColumn(name = "authority")
	Authorities authority;
    @Column(name = "profile_picture")
    private String profilePictureUrl;

	public Boolean hasAuthority(String auth) {
		return authority.getAuthority().equals(auth);
	}
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.DETACH, CascadeType.MERGE, CascadeType.PERSIST, CascadeType.REFRESH})
    @JoinTable(
        name = "user_friends",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "friend_id")
    )
    private List<User> friends = new ArrayList<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "users_achievements", joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "achievement_id"))
    private List<Achievement> achievements;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Character> characters= new ArrayList<>();

	public Boolean hasAnyAuthority(String... authorities) {
		Boolean cond = false;
		for (String auth : authorities) {
			if (auth.equals(authority.getAuthority()))
				cond = true;
		}
		return cond;
	}
    @OneToMany(mappedBy = "receiver", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Set<FriendRequest> receivedFriendRequests = new HashSet<>();

    @OneToMany(mappedBy = "sender", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private Set<FriendRequest> sentFriendRequests = new HashSet<>();
    @OneToOne(cascade = CascadeType.ALL,orphanRemoval = true)
    @JoinColumn(name = "statistics_id", referencedColumnName = "id")
    private Statistics statistics;
    @Column(name="login_count", nullable = false)
    private int loginCount = 0;
    @Column(name = "has_seen_new_achievement", nullable = false)
    private Boolean hasSeenNewAchievement = true;
    public void addFriend(User friend) {
        this.friends.add(friend);
        friend.getFriends().add(this);
    }
    public void removeFriend(User friend) {
        this.friends.remove(friend);
        friend.getFriends().remove(this);
    }
    public void addSentFriendRequest(FriendRequest request) {
        this.sentFriendRequests.add(request);
    }
    public void addReceivedFriendRequest(FriendRequest request) {
        this.receivedFriendRequests.add(request);
    }
    public void removeSentFriendRequest(FriendRequest request) {
        this.sentFriendRequests.remove(request);
    }
    public void removeReceivedFriendRequest(FriendRequest request) {
        this.receivedFriendRequests.remove(request);
    }
    public void addCharacter(Character character) {
        this.characters.add(character);
    }

}
