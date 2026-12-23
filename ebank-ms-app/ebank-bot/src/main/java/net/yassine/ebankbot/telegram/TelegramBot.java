package net.yassine.ebankbot.telegram;

import jakarta.annotation.PostConstruct;
import net.yassine.ebankbot.agents.EbankAIAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Component
@Profile("telegram")
public class TelegramBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(TelegramBot.class);

    private final EbankAIAgent aiAgent;
    private final String username;

    public TelegramBot(EbankAIAgent aiAgent,
                       @Value("${telegram.api.key}") String token,
                       @Value("${telegram.bot.username}") String username) {
        super(token);
        this.aiAgent = aiAgent;
        this.username = username;
    }

    @PostConstruct
    public void registerTelegramBot() {
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(this);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage()) return;
        Message message = update.getMessage();
        if (!message.hasText() && !message.hasPhoto()) return;
        long chatId = message.getChatId();
        try {
            String text = message.getText();
            List<Media> mediaList = new ArrayList<>();
            if (message.hasPhoto()) {
                text = message.getCaption() != null ? message.getCaption() : "Que vois-tu dans cette image ?";
                mediaList.add(downloadPhoto(message.getPhoto()));
            }
            UserMessage userMessage = UserMessage.builder().text(text).media(mediaList).build();
            sendTyping(chatId);
            String answer = aiAgent.chat(new Prompt(userMessage), "telegram-" + chatId);
            sendTextMessage(chatId, answer);
        } catch (TelegramApiException | IOException e) {
            log.error("Erreur lors du traitement d'un message Telegram", e);
        }
    }

    // La dernière taille de la liste est la plus grande
    private Media downloadPhoto(List<PhotoSize> photos) throws TelegramApiException, IOException {
        String fileId = photos.get(photos.size() - 1).getFileId();
        var file = execute(new GetFile(fileId));
        try (InputStream in = downloadFileAsStream(file)) {
            return new Media(MimeTypeUtils.IMAGE_JPEG, new ByteArrayResource(in.readAllBytes()));
        }
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    private void sendTextMessage(long chatId, String text) throws TelegramApiException {
        // Telegram limite un message à 4096 caractères
        for (int i = 0; i < text.length(); i += 4096) {
            String part = text.substring(i, Math.min(text.length(), i + 4096));
            execute(new SendMessage(String.valueOf(chatId), part));
        }
    }

    private void sendTyping(long chatId) throws TelegramApiException {
        SendChatAction action = new SendChatAction();
        action.setChatId(String.valueOf(chatId));
        action.setAction(ActionType.TYPING);
        execute(action);
    }
}
