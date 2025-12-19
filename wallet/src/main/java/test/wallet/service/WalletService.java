package test.wallet.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import test.wallet.dto.TransactionRequest;
import test.wallet.dto.TransferRequest;
import test.wallet.entity.IdempotentRecord;
import test.wallet.entity.Wallet;
import test.wallet.enums.TransactionType;
import test.wallet.exception.DuplicateTransactionException;
import test.wallet.exception.InsufficientBalanceException;
import test.wallet.exception.WalletNotFoundException;
import test.wallet.repository.IdempotencyRepository;
import test.wallet.repository.WalletRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletRepository walletRepository;
    private final IdempotencyRepository idempotencyRepository;

    @Transactional
    public Wallet createWallet() {
        return walletRepository.save(new Wallet());
    }


    @Transactional
    public Wallet getWalletById(UUID id) {
        return walletRepository.findById(id)
                .orElseThrow(() -> new WalletNotFoundException(id));
    }



    @Transactional
    public void processTransaction(TransactionRequest request) {
        validateIdempotency(request.idempotencyKey());

        Wallet wallet = walletRepository.findByIdForUpdate(request.walletId())
                .orElseThrow(() -> new WalletNotFoundException(request.walletId()));

        if (request.type() == TransactionType.DEBIT) {
            if (wallet.getBalance() < request.amount()) {
                throw new InsufficientBalanceException("Insufficient funds for debit");
            }
            wallet.setBalance(wallet.getBalance() - request.amount());
        } else {
            wallet.setBalance(wallet.getBalance() + request.amount());
        }

        walletRepository.save(wallet);
        markIdempotent(request.idempotencyKey());
    }

    @Transactional
    public void transfer(TransferRequest request) {
        validateIdempotency(request.idempotencyKey());

        // Lock both wallets in a consistent order to avoid deadlocks
        List<UUID> ids = Stream.of(request.fromId(), request.toId()).sorted().toList();
        walletRepository.findByIdForUpdate(ids.get(0));
        walletRepository.findByIdForUpdate(ids.get(1));

        Wallet from = walletRepository.findById(request.fromId()).get();
        Wallet to = walletRepository.findById(request.toId()).get();

        if (from.getBalance() < request.amount()) {
            throw new InsufficientBalanceException("Sender has insufficient funds");
        }

        from.setBalance(from.getBalance() - request.amount());
        to.setBalance(to.getBalance() + request.amount());

        walletRepository.save(from);
        walletRepository.save(to);
        markIdempotent(request.idempotencyKey());
    }

    private void validateIdempotency(String key) {
        if (idempotencyRepository.existsByIdempotencyKey(key)) {
            throw new DuplicateTransactionException("Transaction with this key already processed");
        }
    }

    private void markIdempotent(String key) {
        IdempotentRecord record = new IdempotentRecord();
        record.setIdempotencyKey(key);
        idempotencyRepository.save(record);
    }
}