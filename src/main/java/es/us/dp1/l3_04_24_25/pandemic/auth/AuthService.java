package es.us.dp1.l3_04_24_25.pandemic.auth;

import es.us.dp1.l3_04_24_25.pandemic.auth.payload.request.SignupRequest;
import es.us.dp1.l3_04_24_25.pandemic.model.statistic.Statistics;
import es.us.dp1.l3_04_24_25.pandemic.model.user.Authorities;
import es.us.dp1.l3_04_24_25.pandemic.services.user.AuthoritiesService;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class AuthService {

	private final PasswordEncoder encoder;
	private final AuthoritiesService authoritiesService;
	private final UserService userService;
	//private final PlayerService playerService;


	@Autowired
	public AuthService(PasswordEncoder encoder, AuthoritiesService authoritiesService, UserService userService
			// PlayerService playerService
			) {
		this.encoder = encoder;
		this.authoritiesService = authoritiesService;
		this.userService = userService;
		//this.playerService = ownerService;
	}

	@Transactional
	public void createUser(@Valid SignupRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(encoder.encode(request.getPassword()));
        user.setAuthority(authoritiesService.findByAuthority(request.getAuthority()));
        user.setAchievements(new ArrayList<>());
        userService.saveUser(user);
	}

}
