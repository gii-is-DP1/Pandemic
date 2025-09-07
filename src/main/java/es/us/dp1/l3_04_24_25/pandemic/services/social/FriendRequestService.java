package es.us.dp1.l3_04_24_25.pandemic.services.social;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.*;
import es.us.dp1.l3_04_24_25.pandemic.model.social.FriendRequest;
import es.us.dp1.l3_04_24_25.pandemic.model.social.FriendRequestDTO;
import es.us.dp1.l3_04_24_25.pandemic.repositories.social.FriendRequestRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;

@Service
public class FriendRequestService {
    private final FriendRequestRepository friendRequestRepository;
    private final UserService userService;

    @Autowired
    public FriendRequestService(FriendRequestRepository friendRequestRepository, UserService userService) {
        this.friendRequestRepository = friendRequestRepository;
        this.userService = userService;
    }
    @Transactional(readOnly = true)
    public Set<FriendRequest> getPendingRequests(Integer receiverId) {
        User receiver = userService.findById(receiverId).orElseThrow(()->new ResourceNotFoundException("The user with id "+receiverId+" does not exist"));
        return friendRequestRepository.findUserRequestsPending(receiver);
    }

    @Transactional(readOnly = true)
    public Set<FriendRequestDTO> getSentRequests(Integer senderId) {
        User sender = userService.findById(senderId).orElseThrow(() -> new ResourceNotFoundException("The user with id " + senderId + " does not exist"));
        return friendRequestRepository.findUserSentRequests(sender).stream().map(this::mapToDTO).collect(Collectors.toSet());
    }

    private FriendRequestDTO mapToDTO(FriendRequest request) {
        FriendRequestDTO dto = new FriendRequestDTO();
        dto.setId(request.getId());
        dto.setSenderUsername(request.getSender().getUsername());
        dto.setReceiverUsername(request.getReceiver().getUsername());
        dto.setStatus(request.getStatus().name());
        return dto;
    }
    @Transactional
    public FriendRequest sendFriendRequest(Integer senderId,Integer receiverId) {
        User sender = userService.findById(senderId).orElseThrow(()->new ResourceNotFoundException("The user with id "+senderId+" does not exist"));
        User receiver = userService.findById(receiverId).orElseThrow(()->new ResourceNotFoundException("The user with id "+receiverId+" does not exist"));
        if(sender.equals(receiver)){
            throw new UsersAreTheSameException("The sender and receiver must be different users");
        }
        else if(sender.getFriends().contains(receiver) || receiver.getFriends().contains(sender)){
            throw new UsersAreAlreadyFriendsException("The sender and receiver are already friends");
        }
        else if(friendRequestRepository.findPendingRequestBetweenUsers(sender,receiver).isPresent()){
            throw new UsersHaveAPendingRequestException("The other user  has already a pending request from  you");
        }
        else if(friendRequestRepository.findPendingRequestBetweenUsers(receiver,sender).isPresent()){
            throw new UsersHaveAPendingRequestException("You have a pending request from the other user ");
        }
        else {
            FriendRequest request = new FriendRequest();
            request.setSender(sender);
            request.setReceiver(receiver);
            request.setStatus(RequestStatus.PENDING);
            friendRequestRepository.save(request);
            sender.addSentFriendRequest(request);
            receiver.addReceivedFriendRequest(request);
            userService.saveUser(sender);
            userService.saveUser(receiver);
            return request;
        }
    }
    @Transactional
    public FriendRequest acceptFriendRequest(Integer requestId, RequestStatus status) {
        FriendRequest request = friendRequestRepository.findById(requestId).orElseThrow(() -> new ResourceNotFoundException("The friend request with id " + requestId + " does not exist"));
        User sender = request.getSender();
        User receiver = request.getReceiver();
        if(friendRequestRepository.findPendingRequestBetweenUsers(receiver,sender).isPresent() & sender!=receiver){
            throw new UsersHaveAPendingRequestException("The other user  has already a pending request from  you");
        }
        if (sender.equals(receiver)) {
            throw new UsersAreTheSameException("The sender and receiver must be different users");
        }
        if (sender.getFriends().contains(receiver) || receiver.getFriends().contains(sender)) {
            throw new UsersAreAlreadyFriendsException("The sender and receiver are already friends");
        }
        if(!receiver.equals(userService.findCurrentUser())){
            throw new AccessDeniedException("You can only accept friend requests sent to you");
        }
        else

        if (status.equals(RequestStatus.ACCEPTED)) {
            request.setStatus(status);
            sender.addFriend(receiver);
            userService.saveUser(sender);
            userService.saveUser(receiver);
            return friendRequestRepository.save(request);
        } else {
            throw new BadRequestException("The request status must be ACCEPTED");
        }
    }
    @Transactional
    public FriendRequest rejectFriendRequest(Integer requestId, RequestStatus status) {
        FriendRequest request = friendRequestRepository.findById(requestId).orElseThrow(() -> new ResourceNotFoundException("The friend request with id " + requestId + " does not exist"));
        User sender = request.getSender();
        User receiver = request.getReceiver();
        if(friendRequestRepository.findPendingRequestBetweenUsers(receiver,sender).isPresent() && sender!=receiver){
            throw new UsersHaveAPendingRequestException("The other user  has already a pending request from  you");
        }
        if(!receiver.equals(userService.findCurrentUser())){
            throw new AccessDeniedException("You can only reject friend requests sent to you");
        }
        if (sender.equals(receiver)) {
            throw new UsersAreTheSameException("The sender and receiver must be different users");
        }
        else if (!sender.getFriends().contains(receiver) && !receiver.getFriends().contains(sender)) {
            if (status.equals(RequestStatus.REJECTED)) {
                request.setStatus(status);
                friendRequestRepository.save(request);
                return request;
            } else {
                throw new BadRequestException("The request status must be REJECTED");
            }
        } else {
            throw new UsersAreAlreadyFriendsException("The sender and receiver are already friends");
        }
    }
    @Transactional
    public void deleteFriendRequest(Integer requestId) {
        FriendRequest request = friendRequestRepository.findById(requestId).orElseThrow(() -> new ResourceNotFoundException("The friend request with id " + requestId + " does not exist"));
        if (request.getStatus().equals(RequestStatus.PENDING)) {
            throw new RequestPendingException("Cannot delete a friend request with status PENDING, please reject or accept it first");
        }
        User sender = request.getSender();
        User receiver = request.getReceiver();
        sender.removeSentFriendRequest(request);
        receiver.removeReceivedFriendRequest(request);
        userService.saveUser(sender);
        userService.saveUser(receiver);
        friendRequestRepository.delete(request);
    }
}
