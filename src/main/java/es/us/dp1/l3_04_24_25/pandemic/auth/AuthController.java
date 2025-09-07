package es.us.dp1.l3_04_24_25.pandemic.auth;

import java.util.List;
import java.util.stream.Collectors;
import es.us.dp1.l3_04_24_25.pandemic.auth.payload.request.LoginRequest;
import es.us.dp1.l3_04_24_25.pandemic.auth.payload.request.SignupRequest;
import es.us.dp1.l3_04_24_25.pandemic.configuration.jwt.JwtUtils;
import es.us.dp1.l3_04_24_25.pandemic.configuration.services.UserDetailsImpl;
import es.us.dp1.l3_04_24_25.pandemic.exceptions.ResourceNotFoundException;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Achievement;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.services.game.LobbyService;
import es.us.dp1.l3_04_24_25.pandemic.services.statistic.AchievementService;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import es.us.dp1.l3_04_24_25.pandemic.auth.payload.response.JwtResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import es.us.dp1.l3_04_24_25.pandemic.auth.payload.response.MessageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.messaging.simp.SimpMessagingTemplate;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "The Authentication API based on JWT")
public class AuthController {

    private final Logger logger = LoggerFactory.getLogger(AuthController.class);
	private final AuthenticationManager authenticationManager;
	private final UserService userService;
	private final JwtUtils jwtUtils;
	private final AuthService authService;
    private final SimpMessagingTemplate messagingTemplate;
    private final LobbyService lobbyService;

    private final AchievementService achievementService;

	@Autowired
	public AuthController(AuthenticationManager authenticationManager, UserService userService, JwtUtils jwtUtils,
                          AuthService authService, SimpMessagingTemplate messagingTemplate, LobbyService lobbyService, AchievementService achievementService) {
		this.userService = userService;
		this.jwtUtils = jwtUtils;
		this.authenticationManager = authenticationManager;
		this.authService = authService;this.messagingTemplate = messagingTemplate;
        this.lobbyService = lobbyService;
        this.achievementService = achievementService;
	}
    @Operation(summary = "Authenticate a user", description = "Authenticate a user with a username and password")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User authenticated successfully", content=@Content(schema = @Schema(implementation = JwtResponse.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Bad credentials", content=@Content(schema = @Schema())),
        @ApiResponse(responseCode = "404", description = "User not found", content=@Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error", content=@Content(schema = @Schema()))

    })
	@PostMapping("/signin")
	public ResponseEntity authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
		try{
			Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

			SecurityContextHolder.getContext().setAuthentication(authentication);
			String jwt = jwtUtils.generateJwtToken(authentication);

			UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
			List<String> roles = userDetails.getAuthorities().stream().map(item -> item.getAuthority())
				.collect(Collectors.toList());

            User user = userService.findUser(userDetails.getUsername());
            user.setLoginCount(user.getLoginCount()+1);
            Achievement loginAchievement = achievementService.getAchievementByName("Bienvenido")
                .orElseThrow(() -> new ResourceNotFoundException("Achievement", "name", "Bienvenido"));

            if (user.getLoginCount() == loginAchievement.getThreshold() && !user.getAchievements().contains(loginAchievement)) {
                user.getAchievements().add(loginAchievement);
                logger.info("User " + user.getUsername() + " has unlocked the achievement " + loginAchievement.getName());
            }

            // Guardar cambios en el usuario
            userService.saveUser(user);
            return ResponseEntity.ok().body(new JwtResponse(jwt, userDetails.getId(), userDetails.getUsername(), roles));
		}catch(BadCredentialsException exception){
			return ResponseEntity.badRequest().body("Bad Credentials!");
		}
	}
    @Operation(summary = "Validate a token", description = "Validate a JWT token")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Token is valid", content=@Content(schema = @Schema(implementation = Boolean.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Token is invalid", content=@Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error", content=@Content(schema = @Schema()))

    })
	@GetMapping("/validate")
	public ResponseEntity<Boolean> validateToken(@RequestParam String token) {
		Boolean isValid = jwtUtils.validateJwtToken(token);
		return ResponseEntity.ok(isValid);
	}

    @Operation(summary = "Register a user", description = "Register a user with a username, email and password")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "User registered successfully", content=@Content(schema = @Schema(implementation = MessageResponse.class), mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "Username is already taken", content=@Content(schema = @Schema())),
        @ApiResponse(responseCode = "500", description = "Internal server error", content=@Content(schema = @Schema()))

    })
	@PostMapping("/signup")
	public ResponseEntity<MessageResponse> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
		if (userService.existsUser(signUpRequest.getUsername()).equals(true)) {
			return ResponseEntity.badRequest().body(new MessageResponse("Error: Username is already taken!"));
		}
		authService.createUser(signUpRequest);
		return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
	}
    @PostMapping("logout/{userId}")
    public ResponseEntity<MessageResponse> logoutUser(@PathVariable Integer userId) {
        lobbyService.handleUserLogout(userId);

        return ResponseEntity.ok(new MessageResponse("User logged out successfully!"));
    }


}
