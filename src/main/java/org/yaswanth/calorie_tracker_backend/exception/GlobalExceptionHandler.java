package org.yaswanth.calorie_tracker_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.yaswanth.calorie_tracker_backend.dtos.ErrorResponseDto;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleUserNotFound(
            UserNotFoundException ex
    ) {
        ErrorResponseDto error = buildError(ex.getMessage(), HttpStatus.NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(InvalidUserException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidUser(
            InvalidUserException ex
    ) {
        ErrorResponseDto error = buildError(ex.getMessage(), HttpStatus.NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(UserAlreadyExists.class)
    public ResponseEntity<ErrorResponseDto> handleUserAlreadyExists(
            UserAlreadyExists ex
    ) {
        ErrorResponseDto error = buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(InvalidCredentials.class)
    public ResponseEntity<ErrorResponseDto> handleUserCredentials(
            InvalidCredentials ex
    ) {
        ErrorResponseDto error = buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(EmailNotVerified.class)
    public ResponseEntity<ErrorResponseDto> handleUserEmailNotVerified(
            EmailNotVerified ex
    ) {
        ErrorResponseDto error = buildError(ex.getMessage(), HttpStatus.UNAUTHORIZED);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(InvalidOtp.class)
    public ResponseEntity<ErrorResponseDto> handleOtpVerification(
            InvalidOtp ex
    ) {
        ErrorResponseDto error = buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(
            InvalidVerificationToken.class
    )
    public ResponseEntity<ErrorResponseDto> handleInvalidToken(
            InvalidVerificationToken ex
    ) {
        ErrorResponseDto error = buildError(ex.getMessage(), HttpStatus.UNAUTHORIZED);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(
            InvalidTokenException.class
    )
    public ResponseEntity<ErrorResponseDto> handleInvalidTokens(
            InvalidTokenException ex
    ) {
        ErrorResponseDto error = buildError(ex.getMessage(), HttpStatus.UNAUTHORIZED);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(
            InvalidFoodItem.class
    )
    public ResponseEntity<ErrorResponseDto> handleInvalidFoodItem(
            InvalidFoodItem ex
    ) {
        ErrorResponseDto error = buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(
            MealResultNotFound.class
    )
    public ResponseEntity<ErrorResponseDto> handleInvalidMealResult(
            MealResultNotFound ex
    ) {
        ErrorResponseDto error = buildError(ex.getMessage(), HttpStatus.NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGenericException(
            Exception ex
    ) {
        ErrorResponseDto error = buildError("Something went wrong", HttpStatus.INTERNAL_SERVER_ERROR);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler(
            DietPlanNotFoundException.class
    )
    public ResponseEntity<ErrorResponseDto> handleDietPlanNotFound(
            DietPlanNotFoundException ex
    ) {
        ErrorResponseDto error = buildError(ex.getMessage(), HttpStatus.NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(
            InvalidInput.class
    )
    public ResponseEntity<ErrorResponseDto> handleInvalidInput(
            InvalidInput ex
    ) {
        ErrorResponseDto error = buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    private ErrorResponseDto buildError(
            String message,
            HttpStatus status
    ) {
        ErrorResponseDto error = new ErrorResponseDto();
        error.setMessage(message);
        error.setStatus_code(status.value());
        return error;
    }

}
