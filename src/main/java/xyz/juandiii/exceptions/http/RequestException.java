package xyz.juandiii.exceptions.http;

import org.springframework.core.NestedRuntimeException;

import java.util.List;
import java.util.Map;

public class RequestException extends NestedRuntimeException {

    private final int code;
    private final List<Map<String, String>> errors;

    public RequestException(String message, int code, List<Map<String, String>> errors) {
        super(message);
        this.code = code;
        this.errors = errors;
    }

    public RequestException(String message, int code) {
        this(message, code,  null);
    }

    public RequestException(String message) {
        this(message, 999,  null);
    }

    public int getCode() {
        return code;
    }

    public List<Map<String, String>> getErrors() {
        return errors;
    }
}
