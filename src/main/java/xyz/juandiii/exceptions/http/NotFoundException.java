package xyz.juandiii.exceptions.http;

import java.util.List;
import java.util.Map;

public class NotFoundException extends RequestException {

    public NotFoundException(String message) {
        super(message, 404);
    }

    public NotFoundException(String message, List<Map<String, String>> errors) {
        super(message, 404, errors);
    }

    public NotFoundException() {
        this("Not found");
    }

}
