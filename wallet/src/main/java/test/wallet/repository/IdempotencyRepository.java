package test.wallet.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import test.wallet.entity.IdempotentRecord;


@Repository
public interface IdempotencyRepository extends JpaRepository<IdempotentRecord, Long> {
    boolean existsByIdempotencyKey(String key);
}