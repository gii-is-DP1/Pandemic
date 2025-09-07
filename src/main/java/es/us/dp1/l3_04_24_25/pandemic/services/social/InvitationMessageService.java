package es.us.dp1.l3_04_24_25.pandemic.services.social;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.AccessDeniedException;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.BadRequestException;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.social.InvitationMessage;
import es.us.dp1.l3_04_24_25.pandemic.model.social.InvitationMessageDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.game.Game;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.repositories.social.InvitationMessageRepository;
import es.us.dp1.l3_04_24_25.pandemic.services.game.LobbyService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InvitationMessageService {
    private final InvitationMessageRepository invitationMessageRepository;
    private final UserService userService;
    private final LobbyService lobbyService;
    @Autowired
    public InvitationMessageService(InvitationMessageRepository invitationMessageRepository,
                                    UserService userService, LobbyService lobbyService) {
        this.invitationMessageRepository = invitationMessageRepository;
        this.userService = userService;
        this.lobbyService = lobbyService;
    }
    @Transactional
    public void createNewInvitationMessage(String message, String senderUsername, String receiverUsername) {
        User sender = userService.findUser(senderUsername);
        User receiver = userService.findUser(receiverUsername);
        List<Game> lobby = lobbyService.findLobbiesByUser(sender);
        if(lobby.size() > 1) {
            throw new BadRequestException("The user with username "+senderUsername+" is already in a lobby");
        }
        if(lobby.get(0).getMatch().contains(receiver)) {
            throw new BadRequestException("The user with username "+receiverUsername+" is already in the lobby");
        }
        if(!sender.equals(userService.findCurrentUser())) {
            throw new AccessDeniedException("You can only send messages from your own account");
        }
        if(!sender.getFriends().contains(receiver)) {
            throw new BadRequestException("The user with username "+receiverUsername+" is not friend of the user with username "+senderUsername);
        }
        InvitationMessage invitationMessage = new InvitationMessage();
        invitationMessage.setMessage(message);
        invitationMessage.setSender(sender);
        invitationMessage.setReceiver(receiver);
        invitationMessageRepository.save(invitationMessage);

    }
    @Transactional(readOnly = true)
    public List<InvitationMessageDTO> findInvitationMessagesByReceiverUsername(String receiverUsername) {
        User receiver = userService.findUser(receiverUsername);
        if(!receiver.equals(userService.findCurrentUser())) {
            throw new AccessDeniedException("You can only see messages from your own account");
        }
        List<InvitationMessage> invitationMessages = invitationMessageRepository.findInvitationsByReceiverId(receiver.getId());
        return invitationMessages.stream().map(this::mapInvitationMessageToDTO).toList();
    }
    @Transactional
    public void deleteInvitationMessage(Integer id) {
        InvitationMessage invitationMessage = invitationMessageRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("InvitationMessage", "id", id));
        if(!invitationMessage.getReceiver().equals(userService.findCurrentUser())) {
            throw new AccessDeniedException("You can only delete messages from your own account");
        }
        invitationMessageRepository.delete(invitationMessage);
    }
    private InvitationMessageDTO mapInvitationMessageToDTO(InvitationMessage invitationMessage) {
        InvitationMessageDTO invitationMessageDTO = new InvitationMessageDTO();
        invitationMessageDTO.setId(invitationMessage.getId());
        invitationMessageDTO.setMessage(invitationMessage.getMessage());
        invitationMessageDTO.setSenderUserName(invitationMessage.getSender().getUsername());
        invitationMessageDTO.setReceiverUserName(invitationMessage.getReceiver().getUsername());
        return invitationMessageDTO;
    }
}
