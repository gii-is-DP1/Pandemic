package es.us.dp1.l3_04_24_25.pandemic.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class UsersAreTheSameException extends RuntimeException {
    public UsersAreTheSameException(String message) {
        super(message);
    }
}
