package es.us.dp1.l3_04_24_25.pandemic.controllers.social;

import es.us.dp1.l3_04_24_25.pandemic.model.social.FriendRequest;
import es.us.dp1.l3_04_24_25.pandemic.model.social.FriendRequestDTO;
import es.us.dp1.l3_04_24_25.pandemic.util.enums.RequestStatus;
import es.us.dp1.l3_04_24_25.pandemic.services.social.FriendRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/friend-requests")
@Tag(name = "Friend Requests", description = "The friend request management API")
public class FriendRequestController {
    private final FriendRequestService friendRequestService;
    @Autowired
    public FriendRequestController(FriendRequestService friendRequestService) {
        this.friendRequestService = friendRequestService;
    }
    @Operation(summary = "Get sent friend requests", description = "Get all the friend requests sent by a user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Friend requests retrieved successfully",content = @Content(schema = @Schema(implementation = FriendRequestDTO.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error",content = @Content(schema = @Schema()))
    })
    @GetMapping("/sent/{senderId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Set<FriendRequestDTO>> getSentRequests(@Parameter(description = "Id of the user to get the sent requests of") @PathVariable Integer senderId) {
        return ResponseEntity.ok(friendRequestService.getSentRequests(senderId));
    }
    @Operation(summary = "Get received friend requests", description = "Get all the friend requests received by a user")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Friend requests retrieved successfully",content = @Content(schema = @Schema(implementation = FriendRequest.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "404", description = "User not found",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error",content = @Content(schema = @Schema()))
    })
    @GetMapping("/received/{receiverId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Set<FriendRequest>> getReceivedRequests(@Parameter(description = "Id of the user to get the pending requests of")@PathVariable Integer receiverId) {
        return ResponseEntity.ok(friendRequestService.getPendingRequests(receiverId));
    }
    @Operation(summary = "Send friend request", description = "Send a friend request to another user")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Friend request sent successfully",content = @Content(schema = @Schema(implementation = FriendRequest.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Users are the same",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "404", description = "Sender or receiver not found",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "409",description = "There is a pending request between users or they are already friends",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error",content = @Content(schema = @Schema()))
    })
    @PostMapping("/send/{senderId}/{receiverId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<FriendRequest> sendFriendRequest(@Parameter(description = "Id of the sender")@PathVariable Integer senderId, @Parameter(description = "Id of the receiver") @PathVariable Integer receiverId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(friendRequestService.sendFriendRequest(senderId, receiverId));
    }
    @Operation(summary = "Accept friend request", description = "Accept a friend request")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Friend request accepted successfully",content = @Content(schema = @Schema(implementation = FriendRequest.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Users are the same",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "403",description = "User can only accept requests sent to him",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "404", description = "Friend request not found",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "409",description = "User has a pending request with the receiver or they are already friends",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error",content = @Content(schema = @Schema()))
    })
    @PutMapping("/accept/{requestId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<FriendRequest> acceptFriendRequest( @Parameter(description = "Id of the pending request")@PathVariable Integer requestId, @RequestBody RequestStatus status) {
        return ResponseEntity.ok(friendRequestService.acceptFriendRequest(requestId, status));
    }
    @Operation(summary = "Reject friend request", description = "Reject a friend request")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Friend request rejected successfully",content = @Content(schema = @Schema(implementation = FriendRequest.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Users are the same",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "403",description = "User can only reject requests sent to him",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "404", description = "Friend request not found",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "409",description = "User has a pending request with the receiver or they are already friends",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error",content = @Content(schema = @Schema()))
    })
    @PutMapping("/reject/{requestId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<FriendRequest> rejectFriendRequest( @Parameter(description = "Id of the pending request") @PathVariable Integer requestId, @RequestBody RequestStatus status) {
        return ResponseEntity.ok(friendRequestService.rejectFriendRequest(requestId, status));
    }
    @Operation(summary = "Delete friend request", description = "Delete a friend request")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Friend request deleted successfully",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "400", description = "Request must be rejected or accepted",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "404", description = "Friend request not found",content = @Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error",content = @Content(schema = @Schema()))
    })
    @DeleteMapping("/delete/{requestId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<String> deleteFriendRequest(@Parameter(description = "Id of the request to delete")@PathVariable Integer requestId) {
        friendRequestService.deleteFriendRequest(requestId);
        return ResponseEntity.ok("Friend request deleted successfully");
    }
}
