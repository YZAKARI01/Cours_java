package net.yassine.creditservice.dto;

import java.math.BigDecimal;

/** Ce que le client a le droit d'envoyer : ni reference, ni statut, ni decision. */
public record CreditSubmission(Long customerId, BigDecimal amount, Integer durationMonths) {
}
