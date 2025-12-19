package test.wallet.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import test.wallet.dto.TransactionRequest;
import test.wallet.dto.TransferRequest;
import test.wallet.entity.Wallet;
import test.wallet.enums.TransactionType;
import test.wallet.exception.InsufficientBalanceException;
import test.wallet.repository.IdempotencyRepository;
import test.wallet.repository.WalletRepository;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private IdempotencyRepository idempotencyRepository;

    @InjectMocks
    private WalletService walletService;

    @Test
    @DisplayName("Should throw InsufficientBalanceException when debiting more than balance")
    void debit_InsufficientFunds_ThrowsException() {
        // -------- Arrange --------
        UUID walletId = UUID.randomUUID();

        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(10); // ₦10.00

        when(idempotencyRepository.existsByIdempotencyKey(anyString()))
                .thenReturn(false);

        when(walletRepository.findByIdForUpdate(walletId))
                .thenReturn(Optional.of(wallet));

        TransactionRequest request = new TransactionRequest(
                walletId,
                20, // ₦20.00 → more than balance
                TransactionType.DEBIT,
                "idem-key-1"
        );

        // -------- Act & Assert --------
        assertThrows(InsufficientBalanceException.class, () ->
                walletService.processTransaction(request)
        );

        // -------- Verify --------
        verify(walletRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should successfully transfer between wallets")
    void transfer_ValidRequest_UpdatesBothBalances() {
        UUID senderId = UUID.randomUUID();
        UUID receiverId = UUID.randomUUID();

        Wallet sender = new Wallet();
        sender.setId(senderId);
        sender.setBalance(50);

        Wallet receiver = new Wallet();
        receiver.setId(receiverId);
        receiver.setBalance(10);

        when(idempotencyRepository.existsByIdempotencyKey(anyString()))
                .thenReturn(false);

        when(walletRepository.findByIdForUpdate(any())).thenReturn(Optional.of(sender)); // for lock simulation

        // Stub both IDs
        when(walletRepository.findById(senderId)).thenReturn(Optional.of(sender));
        when(walletRepository.findById(receiverId)).thenReturn(Optional.of(receiver));

        TransferRequest request = new TransferRequest(
                senderId,
                receiverId,
                20,
                "transfer-key-1"
        );

        walletService.transfer(request);

        assertEquals(30, sender.getBalance());
        assertEquals(30, receiver.getBalance());

        verify(walletRepository, times(2)).save(any(Wallet.class));
    }

}

