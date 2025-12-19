package test.wallet;


import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import test.wallet.dto.TransactionRequest;
import test.wallet.dto.TransferRequest;
import test.wallet.entity.Wallet;
import test.wallet.enums.TransactionType;
import test.wallet.exception.DuplicateTransactionException;
import test.wallet.repository.WalletRepository;
import test.wallet.service.WalletService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class WalletIntegrationTest {

    @Autowired
    private WalletService walletService;

    @Autowired
    private WalletRepository walletRepository;

    // -------------------- TEST 1 --------------------

    @Test
    @DisplayName("Should prevent double-spending when using the same idempotency key")
    void shouldPreventDoubleSpending() {

        // 1 Create wallet
        Wallet wallet = walletService.createWallet();

        // 2 Credit wallet with 100.00
        walletService.processTransaction(
                new TransactionRequest(
                        wallet.getId(),
                        100,
                        TransactionType.CREDIT,
                        "credit-001"
                )
        );

        // 3️ Debit 20.00
        TransactionRequest debit =
                new TransactionRequest(
                        wallet.getId(),
                        20,
                        TransactionType.DEBIT,
                        "debit-001"
                );

        walletService.processTransaction(debit);

        // 4️ Same idempotency key again → should fail
        assertThrows(DuplicateTransactionException.class, () ->
                walletService.processTransaction(debit)
        );

        // 5️ Balance should be 80.00
        Wallet updatedWallet =
                walletRepository.findById(wallet.getId()).orElseThrow();

        assertThat(updatedWallet.getBalance()).isEqualTo(80);
    }

    // -------------------- TEST 2 --------------------

    @Test
    @DisplayName("Should transfer money atomically between wallets")
    void shouldTransferMoneyAtomically() {

        Wallet sender = walletService.createWallet();
        Wallet receiver = walletService.createWallet();

        // Fund sender with 50.00
        walletService.processTransaction(
                new TransactionRequest(
                        sender.getId(),
                        50,
                        TransactionType.CREDIT,
                        "fund-sender-001"
                )
        );

        // Transfer 30.00
        walletService.transfer(
                new TransferRequest(
                        sender.getId(),
                        receiver.getId(),
                        30,
                        "transfer-001"
                )
        );

        assertThat(
                walletRepository.findById(sender.getId()).orElseThrow().getBalance()
        ).isEqualTo(20);

        assertThat(
                walletRepository.findById(receiver.getId()).orElseThrow().getBalance()
        ).isEqualTo(30);
    }
}
