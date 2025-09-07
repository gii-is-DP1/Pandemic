package es.us.dp1.l3_04_24_25.pandemic.social;

import es.us.dp1.l3_04_24_25.pandemic.model.social.FriendRequest;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.repositories.social.FriendRequestRepository;
import es.us.dp1.l3_04_24_25.pandemic.repositories.user.UserRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@Epic("Friends Management")
@Feature("Friend Request Repository")
public class FriendRequestRepositoryTest {
    @Autowired
    private FriendRequestRepository friendRequestRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    AuthoritiesService authService;
    private User user1;
    private User user2;
    private FriendRequest friendRequest;
    @Autowired
    private UserService userService;
    @BeforeEach
    void setUp() {
        Authorities auth = authService.findByAuthority("PLAYER");
        user1 = new User();
        user1.setUsername("Sam");
        user1.setPassword("1234");
        user1.setAuthority(auth);
        userRepository.save(user1);
        user2 = new User();
        user2.setUsername("Pepe");
        user2.setPassword("1234");
        user2.setAuthority(auth);
        userRepository.save(user2);
        friendRequest = new FriendRequest();
        friendRequest.setSender(user1);
        friendRequest.setReceiver(user2);
        friendRequest.setStatus(RequestStatus.PENDING);
        friendRequestRepository.save(friendRequest);
        FriendRequest friendRequest2 = new FriendRequest();
        friendRequest2.setSender(user2);
        friendRequest2.setReceiver(user1);
        friendRequest2.setStatus(RequestStatus.ACCEPTED);
        friendRequestRepository.save(friendRequest2);
    }

    @Test
    @Transactional
    @Story("H08, as a player I want to see my pending friend requests")
    @Description("Should find user requests pending")
    void findUserRequestsPending() {
        assertEquals(1, friendRequestRepository.findUserRequestsPending(user2).size());
    }

    @Test
    @Transactional
    @Story("H08, as a player I want to see my pending friend requests")
    @Description("Should find user sent requests")
    void findUserSentRequests() {
        assertEquals(1, friendRequestRepository.findUserSentRequests(user1).size());
    }

    @Test
    @Transactional
    @Story("H08, as a player I want to see my pending friend requests")
    @Description("Should find pending request between users")
    void findPendingRequestBetweenUsers() {
        assertEquals(friendRequest, friendRequestRepository.findPendingRequestBetweenUsers(user1, user2).get());
        assertFalse(friendRequestRepository.findPendingRequestBetweenUsers(user2, user1).isPresent());
    }
}
