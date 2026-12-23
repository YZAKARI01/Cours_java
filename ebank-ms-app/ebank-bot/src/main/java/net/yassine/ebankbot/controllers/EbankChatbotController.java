
package net.yassine.ebankbot.controllers;

import net.yassine.ebankbot.agents.EbankAIAgent;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EbankChatbotController {

    private final EbankAIAgent ebankAIAgent;

    public EbankChatbotController(EbankAIAgent ebankAIAgent) {
        this.ebankAIAgent = ebankAIAgent;
    }

    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8")
    public String chat(
            @RequestParam(name = "query", defaultValue = "Bonjour")
            String query,

            @RequestParam(name = "conversationId", defaultValue = "user1")
            String conversationId) {

        return ebankAIAgent.chat(new Prompt(query), conversationId);
    }
}
