package net.yassine.creditservice.mcp;

import net.yassine.creditservice.dto.CreditSubmission;
import net.yassine.creditservice.entities.CreditChannel;
import net.yassine.creditservice.services.CreditService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Seul le depot est expose au chatbot : la decision reste reservee au conseiller. */
@Component
public class CreditMcpTools {

    private final CreditService creditService;

    public CreditMcpTools(CreditService creditService) {
        this.creditService = creditService;
    }

    @McpTool(description = """
            Submit a credit request and return its reference. Call it only after you have
            summarized the customer, amount and duration, and the user has explicitly confirmed.
            """)
    public String submitCreditRequest(
            @McpToolParam(description = "the customer id") Long customerId,
            @McpToolParam(description = "the requested amount") BigDecimal amount,
            @McpToolParam(description = "the duration in months") Integer durationMonths) {
        var request = creditService.submit(
                new CreditSubmission(customerId, amount, durationMonths), CreditChannel.CHATBOT);
        return "Demande enregistree. Reference : " + request.getReference() + ", statut : " + request.getStatus();
    }
}
