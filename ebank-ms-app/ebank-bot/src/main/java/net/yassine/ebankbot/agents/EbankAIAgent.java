
package net.yassine.ebankbot.agents;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

@Service
public class EbankAIAgent {

    private final ChatClient chatClient;

    public EbankAIAgent(ChatClient.Builder chatClientBuilder,
                        ChatMemory chatmemory, ToolCallbackProvider tools) {

        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        Vous êtes un assistant qui se charge de répondre aux questions
                        de l'utilisateur à propos des clients, des comptes bancaires
                        et des demandes de crédit, en fonction du contexte fourni.
                        Pour une demande de crédit : demandez le montant et la durée en mois
                        (et l'identifiant du client s'il est inconnu), récapitulez la demande,
                        puis attendez une confirmation explicite avant de la transmettre.
                        Donnez ensuite la référence au client.
                        Si aucun contexte n'est fourni, répondez avec JE NE SAIS PAS.
                        """)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatmemory).build()
                )
                .defaultToolCallbacks(tools)
                .build();
    }

    public String chat(Prompt prompt, String conversationId) {

        return chatClient.prompt(prompt)
                .advisors(a -> a.param(
                        ChatMemory.CONVERSATION_ID,
                        conversationId
                ))
                .call()
                .content();
    }
}
