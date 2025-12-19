package test.wallet.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import test.wallet.dto.ApiErrorResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(WalletNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(WalletNotFoundException ex) {
        return ResponseEntity
                .status(404)
                .body(new ApiErrorResponse("WALLET_NOT_FOUND", ex.getMessage()));
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<ApiErrorResponse> handleBalance(InsufficientBalanceException ex) {
        return ResponseEntity
                .status(400)
                .body(new ApiErrorResponse("INSUFFICIENT_FUNDS", ex.getMessage()));
    }

    @ExceptionHandler(DuplicateTransactionException.class)
    public ResponseEntity<ApiErrorResponse> handleDuplicate(DuplicateTransactionException ex) {
        return ResponseEntity
                .status(409)
                .body(new ApiErrorResponse("DUPLICATE_TRANSACTION", ex.getMessage()));
    }
}
