package net.yassine.ebankbot.discord;

import com.zgamelogic.discord.annotations.DiscordController;
import com.zgamelogic.discord.annotations.DiscordMapping;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.utils.SplitUtil;
import net.yassine.ebankbot.agents.EbankAIAgent;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.context.annotation.Profile;

@DiscordController
@Profile("discord")
public class DiscordBot {

    private final EbankAIAgent ebankAIAgent;

    public DiscordBot(EbankAIAgent ebankAIAgent) {
        this.ebankAIAgent = ebankAIAgent;
    }

    @DiscordMapping
    private void perform(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;
        String query = event.getMessage().getContentRaw();
        if (query.isBlank()) return;
        event.getChannel().sendTyping().queue();
        String response = ebankAIAgent.chat(new Prompt(query), "discord-" + event.getChannel().getId());
        // Discord limite un message à 2000 caractères
        SplitUtil.split(response, 2000, SplitUtil.Strategy.NEWLINE, SplitUtil.Strategy.ANYWHERE)
                .forEach(part -> event.getChannel().sendMessage(part).queue());
    }
}
