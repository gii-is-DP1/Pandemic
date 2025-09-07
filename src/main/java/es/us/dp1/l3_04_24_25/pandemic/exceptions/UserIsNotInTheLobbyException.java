package es.us.dp1.l3_04_24_25.pandemic.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class UserIsNotInTheLobbyException extends RuntimeException {
    public UserIsNotInTheLobbyException(String message) {
        super(message);
    }
}
