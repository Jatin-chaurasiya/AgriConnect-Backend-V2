package Agri.AgriConnect.Exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class CropPlannerException extends RuntimeException {

    private final HttpStatus status;

    public CropPlannerException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public CropPlannerException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
