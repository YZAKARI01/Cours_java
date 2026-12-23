package net.yassine.creditservice.services;

import feign.FeignException;
import net.yassine.creditservice.dto.CreditSubmission;
import net.yassine.creditservice.entities.CreditChannel;
import net.yassine.creditservice.entities.CreditRequest;
import net.yassine.creditservice.entities.CreditStatus;
import net.yassine.creditservice.feign.CustomerRestClient;
import net.yassine.creditservice.repository.CreditRequestRepository;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
public class CreditService {

    private static final int MAX_DURATION_MONTHS = 360;

    private final CreditRequestRepository repository;
    private final CustomerRestClient customerRestClient;

    public CreditService(CreditRequestRepository repository, CustomerRestClient customerRestClient) {
        this.repository = repository;
        this.customerRestClient = customerRestClient;
    }

    /** Meme validation pour les deux canaux (REST et MCP). */
    public CreditRequest submit(CreditSubmission submission, CreditChannel channel) {
        validate(submission);
        checkCustomerExists(submission.customerId());
        return repository.save(CreditRequest.builder()
                .reference("CR-" + Year.now() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .customerId(submission.customerId())
                .amount(submission.amount())
                .durationMonths(submission.durationMonths())
                .channel(channel)
                .createdAt(Instant.now())
                .status(CreditStatus.EN_ATTENTE)
                .build());
    }

    public List<CreditRequest> search(Long customerId, CreditStatus status) {
        return repository.search(customerId, status);
    }

    public CreditRequest findByReference(String reference) {
        return repository.findByReference(reference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
    }

    public CreditRequest decide(String reference, CreditStatus decision, String reason) {
        if (reason == null || reason.isBlank()) {
            throw badRequest("Le motif est obligatoire");
        }
        CreditRequest request = findByReference(reference);
        try {
            request.decide(decision, reason.trim());
            return repository.save(request);
        } catch (IllegalStateException | OptimisticLockingFailureException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cette demande est deja traitee");
        }
    }

    private void validate(CreditSubmission s) {
        if (s.customerId() == null) throw badRequest("Le client est obligatoire");
        if (s.amount() == null || s.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw badRequest("Le montant doit etre superieur a 0");
        }
        if (s.durationMonths() == null || s.durationMonths() < 1 || s.durationMonths() > MAX_DURATION_MONTHS) {
            throw badRequest("La duree doit etre comprise entre 1 et " + MAX_DURATION_MONTHS + " mois");
        }
    }

    // Pas de valeur de secours ici : sans verification du client, on n'enregistre rien
    private void checkCustomerExists(Long customerId) {
        try {
            customerRestClient.getCustomerById(customerId);
        } catch (FeignException.NotFound e) {
            throw badRequest("Client introuvable : " + customerId);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Service client indisponible, reessayez plus tard");
        }
    }

    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
