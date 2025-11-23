package xyz.juandiii.exceptions.http;

import java.util.List;
import java.util.Map;

public class BadRequestException extends RequestException {

    public BadRequestException(String message) {
        super(message, 400);
    }

    public BadRequestException() {
        this("Bad Request");
    }

    public BadRequestException(List<Map<String, String>> errors) {
        this("Bad Request", errors);
    }

    public BadRequestException(String message, List<Map<String, String>> errors) {
        super(message, 400, errors);
    }

}
