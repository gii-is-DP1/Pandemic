package es.us.dp1.l3_04_24_25.pandemic.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class UsersHaveAPendingRequestException extends RuntimeException {
    public UsersHaveAPendingRequestException(String message) {
        super(message);
    }
}
