package test.wallet;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import test.wallet.dto.TransactionRequest;
import test.wallet.dto.TransferRequest;
import test.wallet.service.WalletService;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final WalletService walletService;

    // 3. Credit or Debit a Wallet
    @PostMapping
    public ResponseEntity<Void> processTransaction(@RequestBody @Valid TransactionRequest request) {
        walletService.processTransaction(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    // 4. Transfer Between Two Wallets
    @Operation(summary = "Transfer money between wallets", description = "Debits sender and credits receiver atomically.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Transfer successful"),
            @ApiResponse(responseCode = "400", description = "Insufficient funds"),
            @ApiResponse(responseCode = "409", description = "Idempotency key already used"),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded")
    })
    @PostMapping("/transfer")
    public ResponseEntity<Void> transfer(@RequestBody @Valid TransferRequest request) {
        walletService.transfer(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }
}