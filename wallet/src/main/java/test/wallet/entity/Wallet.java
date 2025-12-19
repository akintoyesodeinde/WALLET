package test.wallet.entity;


import jakarta.persistence.*;

import java.util.UUID;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "wallets")
@Getter
@Setter
@NoArgsConstructor
public class Wallet {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private Integer balance = 0;
}
