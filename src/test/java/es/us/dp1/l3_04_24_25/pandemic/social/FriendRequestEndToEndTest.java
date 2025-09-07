package es.us.dp1.l3_04_24_25.pandemic.social;


import es.us.dp1.l3_04_24_25.pandemic.repositories.social.FriendRequestRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.social.FriendRequestService;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;

@SpringBootTest
@AutoConfigureMockMvc
@Epic("Friends Management")
@Feature("Friend Request End to End Tests")
public class FriendRequestEndToEndTest {
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private FriendRequestService friendRequestService;
    @Autowired
    private UserService userService;
    @Autowired
    private AuthoritiesService authService;
    private User user1;
    private User user2;
    @Autowired
    private FriendRequestRepository friendRequestRepository;

    @BeforeEach
    void setUp() {
        user1 = new User();
        user1.setUsername("Sam");
        user1.setPassword("1234");
        Authorities auth = authService.findByAuthority("PLAYER");
        user1.setAuthority(auth);
        userService.saveUser(user1);
        user2 = new User();
        user2.setUsername("Pepe");
        user2.setPassword("1234");
        user2.setAuthority(auth);
        userService.saveUser(user2);
    }
    @Test
    @Transactional
    @Story("H08, as a player I want to see my pending friend requests")
    @Description("Should get the friend requests a user sent")
    void shouldGetSentRequests() throws Exception {
        userService.setCurrentUser(user1);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        mockMvc.perform(get("/api/v1/friend-requests/sent/{senderId}", user1.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].senderUsername").value("Sam"))
                .andExpect(jsonPath("$[0].receiverUsername").value("Pepe"));
    }
    @Test
    @Transactional
    @Story("H08, as a player I want to see my pending friend requests")
    @Description("Should get the friend requests a user received")
    void shouldGetReceivedRequests() throws Exception {
        userService.setCurrentUser(user1);
        friendRequestService.sendFriendRequest(user2.getId(), user1.getId());
        mockMvc.perform(get("/api/v1/friend-requests/received/{receiverId}", user1.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sender.username").value("Pepe"))
                .andExpect(jsonPath("$[0].receiver.username").value("Sam"));
    }
    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should send a friend request correctly")
    void shouldSendFriendRequest() throws Exception {
        userService.setCurrentUser(user1);
        mockMvc.perform(post("/api/v1/friend-requests/send/{senderId}/{receiverId}", user1.getId(), user2.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sender.username").value("Sam"))
                .andExpect(jsonPath("$.receiver.username").value("Pepe"));
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should accept a friend request")
    void shouldAcceptFriendRequest() throws Exception {
        userService.setCurrentUser(user2);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        mockMvc.perform(put("/api/v1/friend-requests/accept/{requestId}", user2.getReceivedFriendRequests().iterator().next().getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"ACCEPTED\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should reject a friend request")
    void shouldRejectFriendRequest() throws Exception {
        userService.setCurrentUser(user2);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        mockMvc.perform(put("/api/v1/friend-requests/reject/{requestId}", user2.getReceivedFriendRequests().iterator().next().getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"REJECTED\""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"));
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not accept a friend request as the users are already friends")
    void shouldNotAcceptFriendRequestAlreadyFriends() throws Exception {
        userService.setCurrentUser(user2);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        friendRequestService.acceptFriendRequest(user2.getReceivedFriendRequests().iterator().next().getId(), RequestStatus.ACCEPTED);
        mockMvc.perform(put("/api/v1/friend-requests/accept/{requestId}", user2.getReceivedFriendRequests().iterator().next().getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"ACCEPTED\""))
                .andExpect(status().isConflict());
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not reject a friend request as the users are already friends")
    void shouldNotRejectFriendRequestAlreadyFriends() throws Exception {
        userService.setCurrentUser(user2);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        friendRequestService.acceptFriendRequest(user2.getReceivedFriendRequests().iterator().next().getId(), RequestStatus.ACCEPTED);
        mockMvc.perform(put("/api/v1/friend-requests/reject/{requestId}", user2.getReceivedFriendRequests().iterator().next().getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"REJECTED\""))
                .andExpect(status().isConflict());
    }
    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should not send a friend request as the users are already friends")
    void shouldNotSendFriendRequestAlreadyFriends() throws Exception {
        userService.setCurrentUser(user2);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        friendRequestService.acceptFriendRequest(user2.getReceivedFriendRequests().iterator().next().getId(), RequestStatus.ACCEPTED);
        mockMvc.perform(post("/api/v1/friend-requests/send/{senderId}/{receiverId}", user2.getId(), user1.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict());
    }
    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should not send a friend request as a similar request has already been sent")
    void shouldNotSendFriendRequestAlreadySent() throws Exception {
        userService.setCurrentUser(user1);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        mockMvc.perform(post("/api/v1/friend-requests/send/{senderId}/{receiverId}", user1.getId(), user2.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should not send a friend request as an inverted request has already been sent")
    void shouldNotSendFriendRequestSenderHasReceivedTheOtherUserRequest() throws Exception {
        userService.setCurrentUser(user1);
        friendRequestService.sendFriendRequest(user2.getId(), user1.getId());
        mockMvc.perform(post("/api/v1/friend-requests/send/{senderId}/{receiverId}", user1.getId(), user2.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isConflict());
    }

    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should not send a friend request to myself")
    void shouldNotSendFriendRequestSameUser() throws Exception {
        userService.setCurrentUser(user1);
        mockMvc.perform(post("/api/v1/friend-requests/send/{senderId}/{receiverId}", user1.getId(), user1.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should not send a friend request because the other user hasn't been found")
    void shouldNotSendFriendRequestReceiverNotFound() throws Exception {
        userService.setCurrentUser(user1);
        mockMvc.perform(post("/api/v1/friend-requests/send/{senderId}/{receiverId}", user1.getId(), 999)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should not send a friend request because the sender hasn't been found")
    void shouldNotSendFriendRequestSenderNotFound() throws Exception {
        userService.setCurrentUser(user1);
        mockMvc.perform(post("/api/v1/friend-requests/send/{senderId}/{receiverId}", 999, user2.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not accept a friend request because it cannot be found")
    void shouldNotAcceptFriendRequestNotFound() throws Exception {
        userService.setCurrentUser(user2);
        mockMvc.perform(put("/api/v1/friend-requests/accept/{requestId}", 999)
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"ACCEPTED\""))
                .andExpect(status().isNotFound());
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not reject a friend request because the request cannot be found")
    void shouldNotRejectFriendRequestNotFound() throws Exception {
        userService.setCurrentUser(user2);
        mockMvc.perform(put("/api/v1/friend-requests/reject/{requestId}", 999)
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"REJECTED\""))
                .andExpect(status().isNotFound());
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not accept a friend request because it's not a valid request")
    void shouldNotAcceptFriendRequestBadRequest() throws Exception {
        userService.setCurrentUser(user2);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        mockMvc.perform(put("/api/v1/friend-requests/accept/{requestId}", user2.getReceivedFriendRequests().iterator().next().getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"PENDING\""))
                .andExpect(status().isBadRequest());
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not reject a friend request because it's not a valid request")
    void shouldNotRejectFriendRequestBadRequest() throws Exception {
        userService.setCurrentUser(user2);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        mockMvc.perform(put("/api/v1/friend-requests/reject/{requestId}", user2.getReceivedFriendRequests().iterator().next().getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"PENDING\""))
                .andExpect(status().isBadRequest());
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should remove a pending friend request")
    void shouldRemoveFriendRequest() throws Exception {
        userService.setCurrentUser(user2);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        friendRequestService.acceptFriendRequest(user2.getReceivedFriendRequests().iterator().next().getId(), RequestStatus.ACCEPTED);
        mockMvc.perform(delete("/api/v1/friend-requests/delete/{requestId}", user2.getReceivedFriendRequests().iterator().next().getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not remove a pending friend request because it cannot be found")
    void shouldNotRemoveFriendRequestNotFound() throws Exception {
        userService.setCurrentUser(user2);
        mockMvc.perform(delete("/api/v1/friend-requests/delete/{requestId}", 999)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not remove a sent friend request because there is other request pending")
    void shouldNotRemoveFriendRequestPending() throws Exception {
        userService.setCurrentUser(user2);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        mockMvc.perform(delete("/api/v1/friend-requests/delete/{requestId}", user2.getReceivedFriendRequests().iterator().next().getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
    @Test
    @Transactional
    @Story("H05, as a player I want to remove my friends")
    @Description("Should remove an existing friend")
    void shouldRemoveFriends() throws Exception {
        userService.setCurrentUser(user2);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        friendRequestService.acceptFriendRequest(user2.getReceivedFriendRequests().iterator().next().getId(), RequestStatus.ACCEPTED);
        mockMvc.perform(delete("/api/v1/users/{userId}/friends/{friendId}/remove", user2.getId(), user1.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
    @Test
    @Transactional
    @Story("H05, as a player I want to remove my friends")
    @Description("Should not remove an existing friend because the relation cannot be found")
    void shouldNotRemoveFriendsNotFound() throws Exception {
        userService.setCurrentUser(user2);
        mockMvc.perform(delete("/api/v1/users/{userId}/friends/{friendId}/remove", 999, 999)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
    @Test
    @Transactional
    @Story("H05, as a player I want to remove my friends")
    @Description("Should not remove a friend relation because the user is neither of the players")
    void shouldNotRemoveOtherUserFriends() throws Exception {
        User user3 = new User();
        user3.setUsername("Paco");
        user3.setPassword("1234");
        Authorities auth = authService.findByAuthority("PLAYER");
        user3.setAuthority(auth);
        userService.saveUser(user3);
        userService.setCurrentUser(user1);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        userService.setCurrentUser(user2);
        friendRequestService.acceptFriendRequest(user2.getReceivedFriendRequests().iterator().next().getId(), RequestStatus.ACCEPTED);
        userService.setCurrentUser(user3);
        mockMvc.perform(delete("/api/v1/users/{userId}/friends/{friendId}/remove", user2.getId(), user1.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }
    @Test
    @Transactional
    @Story("H05, as a player I want to remove my friends")
    @Description("Should not remove a friend relation because the players aren't friends to begin with")
    void shouldNotRemoveFriendsNotFriends() throws Exception {
        userService.setCurrentUser(user2);
        mockMvc.perform(delete("/api/v1/users/{userId}/friends/{friendId}/remove", user2.getId(), user1.getId())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not accept a pending friend request because the players isn't the one who received the request")
    void shouldNotAcceptFriendRequestIfNotReceiver() throws Exception {
        userService.setCurrentUser(user1);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        mockMvc.perform(put("/api/v1/friend-requests/accept/{requestId}", user1.getSentFriendRequests().iterator().next().getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"ACCEPTED\""))
                .andExpect(status().isForbidden());
    }
    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not reject a pending friend request because the players isn't the one who received the request")
    void shouldNotRejectFriendRequestIfNotReceiver() throws Exception {
        userService.setCurrentUser(user1);
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        mockMvc.perform(put("/api/v1/friend-requests/reject/{requestId}", user1.getSentFriendRequests().iterator().next().getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content("\"REJECTED\""))
                .andExpect(status().isForbidden());
    }

}
