/*
 * Copyright 2002-2013 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package es.us.dp1.l3_04_24_25.pandemic.controllers.user;

import java.io.File;
import java.io.IOException;
import java.security.Principal;
import java.util.List;

import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.social.InvitationMessageDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.user.UserDTO;
import es.us.dp1.l3_04_24_25.pandemic.services.game.LobbyService;
import es.us.dp1.l3_04_24_25.pandemic.services.social.InvitationMessageService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.FileStorageService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.model.user.FriendDTO;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import es.us.dp1.l3_04_24_25.pandemic.util.RestPreconditions;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.stream.Collectors;
import es.us.dp1.l3_04_24_25.pandemic.auth.payload.response.MessageResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/users")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "User", description = "The User Management API")
public class UserRestController {

	private final UserService userService;
	private final AuthoritiesService authService;
    private final InvitationMessageService invitationMessageService;
    private final FileStorageService fileStorageService;
    private final LobbyService lobbyService;

    @Autowired
	public UserRestController(UserService userService, AuthoritiesService authService,
                              InvitationMessageService invitationMessageService, FileStorageService fileStorageService, LobbyService lobbyService) {
		this.userService = userService;
		this.authService = authService;
        this.invitationMessageService = invitationMessageService;
        this.fileStorageService = fileStorageService;
        this.lobbyService = lobbyService;
    }
    @Operation(summary = "Search users by name", description = "Search users by name")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Users found",content=@Content(schema =@Schema(implementation = FriendDTO.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
    @GetMapping("/search")
    public ResponseEntity<List<FriendDTO>> searchUsers(@Parameter(description = "Name of the users to fetch") @RequestParam String name, @Parameter(description = "Id of the user making the request")@RequestParam Integer userId) {
        List<User> users = userService.searchUsersByName(name, userId);
        List<FriendDTO> friendsList = users.stream()
            .map(user -> new FriendDTO(user.getId(), user.getUsername()))
            .collect(Collectors.toList());
        return new ResponseEntity<>(friendsList, HttpStatus.OK);
    }
    @Operation(summary = "Find all users", description = "Find all users")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Users found",content=@Content(schema =@Schema(implementation = UserDTO.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
	@GetMapping
	public ResponseEntity<Page<UserDTO>> findAll(@Parameter(description = "Auth of the user making the request")
                                                     @RequestParam(required = false) String auth,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "10") int size   ) {
		Page<UserDTO> res;
		if (auth != null) {
			res = userService.findAllByAuthority(auth, page, size);
		} else
			res = userService.findAll(page, size);
		return new ResponseEntity<>(res, HttpStatus.OK);
	}
    @Operation(summary = "Find all authorities", description = "Find all authorities")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Authorities found",content=@Content(schema =@Schema(implementation = Authorities.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
	@GetMapping("authorities")
	public ResponseEntity<List<Authorities>> findAllAuths() {
		List<Authorities> res = (List<Authorities>) authService.findAll();
		return new ResponseEntity<>(res, HttpStatus.OK);
	}
    @Operation(summary = "Find user by id", description = "Find user by id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User found",content=@Content(schema =@Schema(implementation = UserDTO.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
	@GetMapping(value = "/{id}")
	public ResponseEntity<UserDTO> findById(@Parameter(description = "Id of the user to retrieve") @PathVariable("id") Integer id) {
		return new ResponseEntity<>(userService.findUser(id), HttpStatus.OK);
	}
    @Operation(summary = "Find user by id", description = "Find user by id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User found",content=@Content(schema =@Schema(implementation = User.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
    @GetMapping(value = "/{id}/user")
    public ResponseEntity<User> findById2(@Parameter(description = "Id of the user to retrieve") @PathVariable("id") Integer id) {
        return new ResponseEntity<>(userService.findUserNotDTO(id), HttpStatus.OK);
    }
    @Operation(summary = "Create user", description = "Create user")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "User created",content=@Content(schema =@Schema(implementation = User.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Invalid information of the user to create",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ResponseEntity<User> create(@RequestBody @Valid User user) {
		User savedUser = userService.saveUser(user);
		return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
	}
    @Operation(summary = "Update user", description = "Update user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User updated",content=@Content(schema =@Schema(implementation = UserDTO.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Invalid information of the user to update",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "403", description = "You can just edit your profile or be an admin",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "404", description = "User not found",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
	@PutMapping(value = "/{userId}")
	@ResponseStatus(HttpStatus.OK)
	public ResponseEntity<UserDTO> update(@Parameter(description = "Id of the user to update") @PathVariable("userId") Integer id, @RequestBody @Valid User user, Principal principal) {
		RestPreconditions.checkNotNull(userService.findUser(id), "User", "ID", id);
		return new ResponseEntity<>(this.userService.updateUser(user, id, principal), HttpStatus.OK);
	}
    @Operation(summary = "Delete user", description = "Delete user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User deleted",content=@Content(schema =@Schema(implementation = MessageResponse.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "You can just delete your profile or be an admin",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "404", description = "User not found",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
	@DeleteMapping(value = "/{userId}")
	@ResponseStatus(HttpStatus.OK)
	public ResponseEntity<MessageResponse> delete(@Parameter(description = "Id of the user to delete") @PathVariable("userId") int id, Principal principal) {
		RestPreconditions.checkNotNull(userService.findUser(id), "User", "ID", id);
        lobbyService.handleUserLogout(id);
		userService.deleteUser(id, principal);
        return new ResponseEntity<>(new MessageResponse("User deleted!"), HttpStatus.OK);
    }
    @Operation(summary = "Get friends", description = "Get friends")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Friends found",content=@Content(schema =@Schema(implementation = FriendDTO.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
    @GetMapping(value = "/{userId}/friends")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<List<FriendDTO>> getFriends(@Parameter(description = "Id of the user to retrieve it friends") @PathVariable("userId") Integer id) {
        User user = userService.findUserNotDTO(id);
        List<FriendDTO> friendsList = user.getFriends().stream()
            .map(friend -> new FriendDTO(friend.getId(), friend.getUsername()))
            .collect(Collectors.toList());
        return new ResponseEntity<>(friendsList, HttpStatus.OK);
    }
    @Operation(summary = "Delete friend", description = "Delete friend")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Friend deleted",content=@Content(schema =@Schema(implementation = MessageResponse.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Users were not friends",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "403", description = "You can just delete your friends or be an admin",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "404", description = "User not found",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
    @DeleteMapping(value = "/{userId}/friends/{friendId}/remove")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<MessageResponse> removeFriend(@Parameter(description = "Id of the user making the request") @PathVariable("userId") Integer userId,  @Parameter(description = "Id of the friend to delete") @PathVariable("friendId") Integer friendId) {
        userService.removeFriend(userId, friendId);
        return new ResponseEntity<>(new MessageResponse("Friend removed!"), HttpStatus.OK);
    }
    @Operation(summary = "Get received invitations to game", description = "Get received invitations to game")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Invitations found",content=@Content(schema =@Schema(implementation = InvitationMessageDTO.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "You can just see your invitations",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "404", description = "User not found",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
    @GetMapping(value="/{userId}/invitations")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<List<InvitationMessageDTO>> getReceivedInvitations(@Parameter(description = "Id of the user to retrieve it received invitations") @PathVariable("userId") Integer userId) {
        User user = userService.findUserNotDTO(userId);
        List<InvitationMessageDTO> invitations = invitationMessageService.findInvitationMessagesByReceiverUsername(user.getUsername());
        return new ResponseEntity<>(invitations, HttpStatus.OK);
    }
    @Operation(summary = "Get achievements", description = "Get achievements")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Achievements found",content=@Content(schema =@Schema(implementation = String.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
    @GetMapping(value = "/{userId}/achievements")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<?> getUserAchievements(@Parameter(description = "Id of the user to get it achievements") @PathVariable("userId") Integer userId) {
        User user = userService.findUserNotDTO(userId);
        return ResponseEntity.ok(user.getAchievements());
    }
    @Operation(summary = "Send invitation", description = "Send invitation")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Invitation sent",content=@Content(schema =@Schema(implementation = MessageResponse.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Invalid information of the invitation to send or user is already in the lobby",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "403", description = "You can just send invitations from your account",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "404", description = "User not found",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
    @PostMapping(value="/invitations/new")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<MessageResponse> sendInvitation( @RequestBody @Valid InvitationMessageDTO invitation) {
        invitationMessageService.createNewInvitationMessage(invitation.getMessage(), invitation.getSenderUserName(), invitation.getReceiverUserName());
        return new ResponseEntity<>(new MessageResponse("Invitation sent!"), HttpStatus.CREATED);
    }
    @Operation(summary = "Remove invitation", description = "Remove invitation")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Invitation removed",content=@Content(schema =@Schema(implementation = MessageResponse.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "403", description = "You can just delete your invitations",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "404", description = "Invitation not found",content=@Content(schema =@Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
    @DeleteMapping(value="/invitations/{invitationId}/remove")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<MessageResponse> removeInvitation( @Parameter(description = "Id of the invitation to remove" ) @PathVariable("invitationId") Integer invitationId) {
        invitationMessageService.deleteInvitationMessage(invitationId);
        return new ResponseEntity<>(new MessageResponse("Invitation removed!"), HttpStatus.OK);
    }
    @Operation(summary = "Find top 10 winners", description = "Find top 10 winners")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Top 10 winners found",content=@Content(schema =@Schema(implementation = UserDTO.class),mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "Internal Server Error",content=@Content(schema =@Schema()))
    })
    @GetMapping(value="/top10")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<List<UserDTO>> findTopTenWinners() {
        return new ResponseEntity<>(userService.findTopTenWinners(), HttpStatus.OK);
    }
    @Operation(summary = "Update profile picture", description = "Update the profile picture of a user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profile picture updated", content = @Content(schema = @Schema(implementation = UserDTO.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found", content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(schema = @Schema()))
    })
    @PutMapping("/{userId}/profile-picture")
    public ResponseEntity<?> updateProfilePicture(@PathVariable Integer userId,
                                                  @RequestParam("file") MultipartFile file) {
        try {
            // Verificar y crear la carpeta si no existe
            File uploadDir = new File("uploads");
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            String filePath = fileStorageService.storeFile(file);
            User user = userService.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
            user.setProfilePictureUrl(filePath);
            userService.saveUser(user);
            return ResponseEntity.ok(userService.mapUserToUserDTO(user));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }
    @Operation(summary = "Set seen achievement", description = "Mark the achievement as seen for the user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Achievement marked as seen", content = @Content(schema = @Schema(implementation = MessageResponse.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found", content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal Server Error", content = @Content(schema = @Schema()))
    })
    @PutMapping("/{userId}/achievements/seen")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<MessageResponse> setSeenAchievement(@Parameter(description = "Id of the user to mark achievement as seen") @PathVariable("userId") Integer userId) {
        User user = userService.findUserNotDTO(userId);
        userService.setSeenAchievement(user);
        return new ResponseEntity<>(new MessageResponse("Achievement marked as seen!"), HttpStatus.OK);
    }

}
