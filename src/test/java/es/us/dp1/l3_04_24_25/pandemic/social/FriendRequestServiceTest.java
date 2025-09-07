package es.us.dp1.l3_04_24_25.pandemic.social;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.*;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.repositories.user.UserRepository;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import es.us.dp1.l3_04_24_25.pandemic.model.social.FriendRequest;
import es.us.dp1.l3_04_24_25.pandemic.model.social.FriendRequestDTO;
import es.us.dp1.l3_04_24_25.pandemic.repositories.social.FriendRequestRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.social.FriendRequestService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import io.qameta.allure.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureTestDatabase
@Epic("Friends Management")
@Feature("Friend Request Service")
public class FriendRequestServiceTest {
    @Autowired
    private FriendRequestService friendRequestService;
    @Autowired
    private FriendRequestRepository friendRequestRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    AuthoritiesService authService;
    private User user1;
    private User user2;
    @Autowired
    private UserService userService;

    @BeforeEach
    @Step("Set up users and authorities")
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
    }

    @Test
    @Transactional
    @Story("H05, as a player I want to see my friends in the game")
    @Description("Should list player friends")
    void shouldListPlayerFriends() {
        user1.addFriend(user2);
        userRepository.save(user1);
        userRepository.save(user2);
        List<User> friends = user1.getFriends();
        assertEquals(1, friends.size());
        assertEquals(user2, friends.iterator().next());
    }

    @Test
    @Transactional
    @Story("H05, as a player I want to see my friends in the game")
    @Description("Should have bidirectional friendship")
    void shouldHaveBidirectionalFriendship() {
        user1.addFriend(user2);
        userRepository.save(user1);
        userRepository.save(user2);
        List<User> friends2 = user2.getFriends();
        assertEquals(1, friends2.size());
        assertEquals(user1, friends2.iterator().next());
    }

    @Test
    @Transactional
    @Story("H05, as a player I want to remove my friends")
    @Description("Should eliminate friendship")
    void shouldEliminateFriendship() {
        user1.addFriend(user2);
        userRepository.save(user1);
        userRepository.save(user2);
        userService.setCurrentUser(user1);
        userService.removeFriend(user1.getId(), user2.getId());
        List<User> friends = user1.getFriends();
        assertEquals(0, friends.size());
        List<User> friends2 = user2.getFriends();
        assertEquals(0, friends2.size());
    }

    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should send friend request successfully")
    void shouldSendFriendRequestSuccessfully() {
        FriendRequest request = friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        assertEquals(user1, request.getSender());
        assertEquals(user2, request.getReceiver());
    }

    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should not send friend request to self")
    void shouldNotSendFriendRequestToSelf() {
        UsersAreTheSameException exception = assertThrows(UsersAreTheSameException.class, () -> {
            friendRequestService.sendFriendRequest(user1.getId(), user1.getId());
        });
        assertEquals("The sender and receiver must be different users", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should not send friend request if receiver not found")
    void shouldNotSendFriendRequestIfReceiverNotFound() {
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            friendRequestService.sendFriendRequest(user1.getId(), 999);
        });
        assertEquals("The user with id 999 does not exist", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should not send friend request if sender not found")
    void shouldNotSendFriendRequestIfSenderNotFound() {
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            friendRequestService.sendFriendRequest(999, user2.getId());
        });
        assertEquals("The user with id 999 does not exist", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should not send friend request if already friends")
    void shouldNotSendFriendRequestIfAlreadyFriends() {
        user1.addFriend(user2);
        userRepository.save(user1);
        userRepository.save(user2);
        UsersAreAlreadyFriendsException exception = assertThrows(UsersAreAlreadyFriendsException.class, () -> {
            friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        });
        assertEquals("The sender and receiver are already friends", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should not send friend request if pending request exists")
    void shouldNotSendFriendRequestIfPendingRequestExists() {
        friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        UsersHaveAPendingRequestException exception = assertThrows(UsersHaveAPendingRequestException.class, () -> {
            friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        });
        assertEquals("The other user  has already a pending request from  you", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should not send friend request if pending request exists from receiver")
    void shouldNotSendFriendRequestIfPendingRequestExistsFromReceiver() {
        friendRequestService.sendFriendRequest(user2.getId(), user1.getId());
        UsersHaveAPendingRequestException exception = assertThrows(UsersHaveAPendingRequestException.class, () -> {
            friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        });
        assertEquals("You have a pending request from the other user ", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H06, as a player I want to send a friend request to another player so I can add them to my friends list")
    @Description("Should add friend request to sender and receiver lists")
    void shouldAddFriendRequestToSenderAndReceiverLists() {
        FriendRequest request = friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        assertTrue(user1.getSentFriendRequests().contains(request));
        assertTrue(user2.getReceivedFriendRequests().contains(request));
    }

    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should accept friend request successfully")
    void shouldAcceptFriendRequestSuccessfully() {
        userService.setCurrentUser(user1);
        FriendRequest request = friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        userService.setCurrentUser(user2);
        FriendRequest acceptedRequest = friendRequestService.acceptFriendRequest(request.getId(), RequestStatus.ACCEPTED);
        assertEquals(RequestStatus.ACCEPTED, acceptedRequest.getStatus());
        assertTrue(user1.getFriends().contains(user2));
    }

    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not accept friend request if already friends")
    void shouldNotAcceptFriendRequestIfAlreadyFriends() {
        user1.addFriend(user2);
        userRepository.save(user1);
        userRepository.save(user2);
        FriendRequest request = new FriendRequest();
        request.setSender(user1);
        request.setReceiver(user2);
        request.setStatus(RequestStatus.PENDING);
        friendRequestRepository.save(request);
        UsersAreAlreadyFriendsException exception = assertThrows(UsersAreAlreadyFriendsException.class, () -> {
            friendRequestService.acceptFriendRequest(request.getId(), RequestStatus.ACCEPTED);
        });
        assertEquals("The sender and receiver are already friends", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not accept friend request if users are the same")
    void shouldNotAcceptFriendRequestIfUsersAreTheSame() {
        FriendRequest request = new FriendRequest();
        request.setSender(user1);
        request.setReceiver(user1);
        request.setStatus(RequestStatus.PENDING);
        friendRequestRepository.save(request);
        UsersAreTheSameException exception = assertThrows(UsersAreTheSameException.class, () -> {
            friendRequestService.acceptFriendRequest(request.getId(), RequestStatus.ACCEPTED);
        });
        assertEquals("The sender and receiver must be different users", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not accept friend request if status is not accepted")
    void shouldNotAcceptFriendRequestIfStatusIsNotAccepted() {
        userService.setCurrentUser(user1);
        FriendRequest request = friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        userService.setCurrentUser(user2);
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            friendRequestService.acceptFriendRequest(request.getId(), RequestStatus.REJECTED);
        });
        assertEquals("The request status must be ACCEPTED", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should reject friend request successfully")
    void shouldRejectFriendRequestSuccessfully() {
        userService.setCurrentUser(user1);
        FriendRequest request = friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        userService.setCurrentUser(user2);
        FriendRequest rejectedRequest = friendRequestService.rejectFriendRequest(request.getId(), RequestStatus.REJECTED);
        assertEquals(RequestStatus.REJECTED, rejectedRequest.getStatus());
        assertFalse(user1.getFriends().contains(user2));
    }

    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not reject friend request if already friends")
    void shouldNotRejectFriendRequestIfAlreadyFriends() {
        user1.addFriend(user2);
        userRepository.save(user1);
        userRepository.save(user2);
        FriendRequest request = new FriendRequest();
        request.setSender(user1);
        request.setReceiver(user2);
        request.setStatus(RequestStatus.PENDING);
        friendRequestRepository.save(request);
        userService.setCurrentUser(user2);
        UsersAreAlreadyFriendsException exception = assertThrows(UsersAreAlreadyFriendsException.class, () -> {
            friendRequestService.rejectFriendRequest(request.getId(), RequestStatus.REJECTED);
        });
        assertEquals("The sender and receiver are already friends", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not reject friend request if status is not rejected")
    void shouldNotRejectFriendRequestIfStatusIsNotRejected() {
        userService.setCurrentUser(user1);
        FriendRequest request = friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        userService.setCurrentUser(user2);
        BadRequestException exception = assertThrows(BadRequestException.class, () -> {
            friendRequestService.rejectFriendRequest(request.getId(), RequestStatus.ACCEPTED);
        });
        assertEquals("The request status must be REJECTED", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not reject friend request if users are the same")
    void shouldNotRejectFriendRequestIfUsersAreTheSame() {
        FriendRequest request = new FriendRequest();
        request.setSender(user1);
        request.setReceiver(user1);
        request.setStatus(RequestStatus.PENDING);
        friendRequestRepository.save(request);
        userService.setCurrentUser(user1);
        UsersAreTheSameException exception = assertThrows(UsersAreTheSameException.class, () -> {
            friendRequestService.rejectFriendRequest(request.getId(), RequestStatus.REJECTED);
        });
        assertEquals("The sender and receiver must be different users", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should delete friend request successfully")
    void shouldDeleteFriendRequestSuccessfully() {
        FriendRequest request = friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        request.setStatus(RequestStatus.REJECTED);
        friendRequestRepository.save(request);
        friendRequestService.deleteFriendRequest(request.getId());
        assertFalse(friendRequestRepository.findById(request.getId()).isPresent());
    }

    @Test
    @Transactional
    @Story("H07, as a player I want to answer a pending friend request")
    @Description("Should not delete pending friend request")
    void shouldNotDeletePendingFriendRequest() {
        FriendRequest request = friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        RequestPendingException exception = assertThrows(RequestPendingException.class, () -> {
            friendRequestService.deleteFriendRequest(request.getId());
        });
        assertEquals("Cannot delete a friend request with status PENDING, please reject or accept it first", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H08, as a player I want to see my pending friend requests")
    @Description("Should get pending requests")
    void shouldGetPendingRequests() {
        FriendRequest request = friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        Set<FriendRequest> pendingRequests = friendRequestService.getPendingRequests(user2.getId());
        assertEquals(1, pendingRequests.size());
        assertTrue(pendingRequests.contains(request));
    }

    @Test
    @Transactional
    @Story("H08, as a player I want to see my pending friend requests")
    @Description("Should not get requests if user not found")
    void shouldNotGetRequestsIfUserNotFound() {
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            friendRequestService.getPendingRequests(999);
        });
        assertEquals("The user with id 999 does not exist", exception.getMessage());
    }

    @Test
    @Transactional
    @Story("H08, as a player I want to see my pending friend requests")
    @Description("Should get sent requests")
    void shouldGetSentRequests() {
        FriendRequest request = friendRequestService.sendFriendRequest(user1.getId(), user2.getId());
        Set<FriendRequestDTO> sentRequests = friendRequestService.getSentRequests(user1.getId());
        assertEquals(1, sentRequests.size());
    }

    @Test
    @Transactional
    @Story("H08, as a player I want to see my pending friend requests")
    @Description("Should not get sent requests if user not found")
    void shouldNotGetSentRequestsIfUserNotFound() {
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, () -> {
            friendRequestService.getSentRequests(999);
        });
        assertEquals("The user with id 999 does not exist", exception.getMessage());
    }

}
