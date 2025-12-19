package test.wallet;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import test.wallet.entity.Wallet;
import test.wallet.service.WalletService;

import java.util.UUID;

@RestController
@RequestMapping("/wallets")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    // 1. Create Wallet
    @PostMapping
    public ResponseEntity<Wallet> createWallet() {
        return ResponseEntity.status(HttpStatus.CREATED).body(walletService.createWallet());
    }

    // 2. Get Wallet Details
    @GetMapping("/{id}")
    public ResponseEntity<Wallet> getWallet(@PathVariable UUID id) {
        return ResponseEntity.ok(walletService.getWalletById(id));
    }

}
