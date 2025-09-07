package es.us.dp1.l3_04_24_25.pandemic.util;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@EqualsAndHashCode
public class ActionResponse {

    private boolean success;
    private String status;
    private String message;

    public ActionResponse(boolean success, String status, String message) {
        this.success = success;
        this.status = status;
        this.message = message;
    }

    @Override
    public String toString() {
        return "ActionResponse{" +
            "success=" + success +
            ", status='" + status + '\'' +
            ", message='" + message + '\'' +
            '}';
    }


}
