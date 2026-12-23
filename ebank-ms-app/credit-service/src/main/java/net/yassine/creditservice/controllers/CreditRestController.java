package net.yassine.creditservice.controllers;

import net.yassine.creditservice.dto.CreditDecision;
import net.yassine.creditservice.dto.CreditSubmission;
import net.yassine.creditservice.entities.CreditChannel;
import net.yassine.creditservice.entities.CreditRequest;
import net.yassine.creditservice.entities.CreditStatus;
import net.yassine.creditservice.services.CreditService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/credits")
public class CreditRestController {

    private final CreditService creditService;

    public CreditRestController(CreditService creditService) {
        this.creditService = creditService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreditRequest submit(@RequestBody CreditSubmission submission) {
        return creditService.submit(submission, CreditChannel.ANGULAR);
    }

    @GetMapping
    public List<CreditRequest> search(@RequestParam(required = false) Long customerId,
                                      @RequestParam(required = false) CreditStatus status) {
        return creditService.search(customerId, status);
    }

    @GetMapping("/{reference}")
    public CreditRequest findByReference(@PathVariable String reference) {
        return creditService.findByReference(reference);
    }

    @PutMapping("/{reference}/accept")
    public CreditRequest accept(@PathVariable String reference, @RequestBody CreditDecision decision) {
        return creditService.decide(reference, CreditStatus.ACCEPTEE, decision.reason());
    }

    @PutMapping("/{reference}/reject")
    public CreditRequest reject(@PathVariable String reference, @RequestBody CreditDecision decision) {
        return creditService.decide(reference, CreditStatus.REFUSEE, decision.reason());
    }
}
