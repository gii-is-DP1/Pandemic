package es.us.dp1.l3_04_24_25.pandemic.controllers.user;

import es.us.dp1.l3_04_24_25.pandemic.services.user.UserService;
import es.us.dp1.l3_04_24_25.pandemic.model.user.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/currentUser")
public class CurrentUserRestController {
    private final UserService userService;
    @Autowired
    public CurrentUserRestController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/role")
    public ResponseEntity<Map<String, String>> getCurrentUser(Principal principal) {
        Map<String, String> response = new HashMap<>();
        if (principal != null) {
            User currentUser = userService.findUser(principal.getName());
            response.put("role", currentUser.getAuthority().getAuthority());
            response.put("username", currentUser.getUsername());
        }
        return new ResponseEntity<>(response, org.springframework.http.HttpStatus.OK);
    }
}
