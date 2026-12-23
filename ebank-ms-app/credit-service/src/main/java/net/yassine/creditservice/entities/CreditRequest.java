package net.yassine.creditservice.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED) @AllArgsConstructor @Builder
public class CreditRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false, updatable = false)
    private String reference;
    @Column(updatable = false)
    private long customerId;
    @Column(updatable = false)
    private BigDecimal amount;
    @Column(updatable = false)
    private int durationMonths;
    @Enumerated(EnumType.STRING)
    @Column(updatable = false)
    private CreditChannel channel;
    @Column(updatable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    private CreditStatus status;
    private String decisionReason;
    private Instant decidedAt;

    // Empeche deux conseillers de decider la meme demande en meme temps
    @Version
    private Long version;

    /** Une demande ne peut etre traitee qu'une seule fois. */
    public void decide(CreditStatus decision, String reason) {
        if (status != CreditStatus.EN_ATTENTE) {
            throw new IllegalStateException("La demande " + reference + " est deja traitee (" + status + ")");
        }
        this.status = decision;
        this.decisionReason = reason;
        this.decidedAt = Instant.now();
    }
}
