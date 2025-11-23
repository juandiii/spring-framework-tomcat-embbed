package xyz.juandiii.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import xyz.juandiii.exceptions.http.BadRequestException;
import xyz.juandiii.exceptions.http.NotFoundException;
import xyz.juandiii.utils.http.Controller;
import xyz.juandiii.utils.rest.RestResponse;

@RestControllerAdvice
public class GlobalExceptionHandler extends Controller {

    private static final String MESSAGE_INTERNAL_ERROR = "Something went wrong";

    public static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

//    @ExceptionHandler(CustomAuthenticationException.class)
//    public ResponseEntity<RestResponse<Object>> handleResourceUnauthorized(CustomAuthenticationException ex) {
//        LOGGER.error("Error in handleResourceUnauthorized", ex);
//        return failureResponse(null, HttpStatus.valueOf(ex.getCode()), "Not Authenticated");
//    }

//    @ExceptionHandler(UnauthorizedException.class)
//    public ResponseEntity<RestResponse<Object>> handleUnauthorized(UnauthorizedException ex) {
//        return failureResponse(null, HttpStatus.UNAUTHORIZED, ex.getMessage(), Collections.emptyList());
//    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<RestResponse<Object>> handleResourceNotFound(NoResourceFoundException ex) {
        LOGGER.error("Error in handleResourceNotFound", ex);
        return failureResponse(null, HttpStatus.valueOf(ex.getStatusCode().value()), "Not Found");
    }

    @ExceptionHandler({NoHandlerFoundException.class})
    public ResponseEntity<RestResponse<Object>> handleNotHandlerException(NoHandlerFoundException ex, HttpServletRequest request) {
        LOGGER.error("Error in handleNotHandlerException", ex);
        return failureResponse(null, HttpStatus.NOT_FOUND, "Not found");
    }

//    @ExceptionHandler(AccessDeniedException.class)
//    public ResponseEntity<RestResponse<Object>> handleAccessException(AccessDeniedException ex) {
//        LOGGER.error("Error in AccessDeniedException", ex);
//        return failureResponse(null, HttpStatus.FORBIDDEN, "Forbidden");
//    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<RestResponse<Object>> handlerNotFound(NotFoundException ex) {
        LOGGER.error("Error in NotFoundException", ex);
        return failureResponse(null, HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(TransactionSystemException.class)
    public ResponseEntity<RestResponse<Object>> handleConstraintViolationException(TransactionSystemException exception) {
        if (exception.getRootCause() instanceof ConstraintViolationException) {
            return failureResponse(null, HttpStatus.BAD_REQUEST, "Bad request");

        }
        return failureResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, MESSAGE_INTERNAL_ERROR);
    }

//    @SuppressWarnings("rawtypes")
//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    public ResponseEntity<RestResponse<Object>> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
//        LOGGER.error("Error in handleMethodArgumentNotValidException", exception);
//        List<Map<String, String>> errors = new ArrayList<>();
//
//        BindingResult bindingResult = exception.getBindingResult();
//
//        String clazz = exception.getParameter()
//                .getParameter()
//                .getName();
//
//        Set<ConstraintViolation> constraintViolations = bindingResult
//                .getAllErrors()
//                .stream()
//                .map(err -> err.unwrap(ConstraintViolation.class))
//                .collect(Collectors.toSet());
//
//        for (ConstraintViolation<?> cv : constraintViolations) {
//            String field = cv.getPropertyPath().toString();
//            String constranint = cv.getConstraintDescriptor()
//                    .getAnnotation()
//                    .annotationType()
//                    .descriptorString()
//                    .split("Ljakarta/validation/constraints/|Lorg/hibernate/validator/constraints/")[1];
//
//            constranint = constranint.substring(0, constranint.length() - 1);
//            String message = cv.getMessage();
//
//            errors.add(Map.of(
//                    "constraint", constranint,
//                    "field", field,
//                    "type", "%s.%s.%s".formatted(clazz, field, constranint.toLowerCase()),
//                    "message", message
//            ));
//        }
//
//        return failureResponse(null, HttpStatus.BAD_REQUEST, "Bad request", errors);
//    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<RestResponse<Object>> handleBadRequestHandler(BadRequestException ex) {
        return failureResponse(null, HttpStatus.valueOf(ex.getCode()), ex.getMessage(), ex.getErrors());
    }

    //    @ExceptionHandler({SaleNotAvailableException.class})
//    public ResponseEntity<RestResponse<Object>> handleSaleException(SaleNotAvailableException ex) {
//        LOGGER.errorf("Sale isn't available: {}", ex.getSaleId());
//
//        Map<String, String> maps = Map.of("message", ex.getMessage(),
//                "saleId", ex.getSaleId()
//        );
//        List<Map<String, String>> errors = List.of(maps);
//        return failureResponse(null, HttpStatus.CONFLICT, "This item is not available", errors);
//    }
//
    @ExceptionHandler({Exception.class})
    public ResponseEntity<RestResponse<Object>> handlerException(Exception exception) {
        LOGGER.error("Error in Exception", exception);
        return failureResponse(null, HttpStatus.INTERNAL_SERVER_ERROR, MESSAGE_INTERNAL_ERROR);
    }

}
