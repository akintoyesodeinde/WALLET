package test.wallet.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class WalletNotFoundException extends RuntimeException{
    public WalletNotFoundException(UUID id) {
        super("Wallet not found with ID: " + id);
    }
}
