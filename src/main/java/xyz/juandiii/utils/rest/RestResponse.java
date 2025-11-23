package xyz.juandiii.utils.rest;

public class RestResponse<T> {

    private String message;
    private Boolean hasErrors;
    private Integer code;
    private T data;
    private Object errors;

    public RestResponse() {
    }

    public RestResponse(String message, Boolean hasErrors, Integer code, T data, Object errors) {
        this.message = message;
        this.hasErrors = hasErrors;
        this.code = code;
        this.data = data;
        this.errors = errors;
    }

    // Getters
    public String getMessage() {
        return message;
    }

    public Boolean getHasErrors() {
        return hasErrors;
    }

    public Integer getCode() {
        return code;
    }

    public T getData() {
        return data;
    }

    public Object getErrors() {
        return errors;
    }

    // Setters
    public void setMessage(String message) {
        this.message = message;
    }

    public void setHasErrors(Boolean hasErrors) {
        this.hasErrors = hasErrors;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public void setData(T data) {
        this.data = data;
    }

    public void setErrors(Object errors) {
        this.errors = errors;
    }

    // -------- Builder --------
    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    public static final class Builder<T> {
        private String message;
        private Boolean hasErrors;
        private Integer code;
        private T data;
        private Object errors;

        private Builder() {
        }

        public Builder<T> message(String message) {
            this.message = message;
            return this;
        }

        public Builder<T> hasErrors(Boolean hasErrors) {
            this.hasErrors = hasErrors;
            return this;
        }

        public Builder<T> code(Integer code) {
            this.code = code;
            return this;
        }

        public Builder<T> data(T data) {
            this.data = data;
            return this;
        }

        public Builder<T> errors(Object errors) {
            this.errors = errors;
            return this;
        }

        public RestResponse<T> build() {
            return new RestResponse<>(message, hasErrors, code, data, errors);
        }
    }
}
