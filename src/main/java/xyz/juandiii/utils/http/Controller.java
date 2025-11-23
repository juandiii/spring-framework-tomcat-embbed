package xyz.juandiii.utils.http;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import xyz.juandiii.utils.rest.RestResponse;

import java.util.List;
import java.util.Map;

public abstract class Controller {

    protected Controller() {}

    protected <T> ResponseEntity<RestResponse<T>> buildResponse(T data, HttpStatus httpStatus, boolean hasErrors, String message,
                                                                List<Map<String, String>> errors) {

        RestResponse<T> response = RestResponse.<T>builder()
                .code(httpStatus.value())
                .errors(errors)
                .hasErrors(hasErrors)
                .message(message)
                .data(data)
                .build();

        return ResponseEntity.status(httpStatus)
                .body(response);
    }

    protected <T> ResponseEntity<RestResponse<T>> successResponse(T object, HttpStatus code) {
        return buildResponse(object, code, false, null, null);
    }

    protected <T> ResponseEntity<RestResponse<T>> successResponse(T object, HttpStatus code, String message) {
        return buildResponse(object, code, false, message, null);
    }

    protected <T> ResponseEntity<RestResponse<T>> failureResponse(T object, HttpStatus code, String message) {
        return buildResponse(object, code, true, message, null);
    }

    protected <T> ResponseEntity<RestResponse<T>> failureResponse(T object, HttpStatus code, String message,
            List<Map<String, String>> errors) {
        return buildResponse(object, code, true, message, errors);
    }
}
