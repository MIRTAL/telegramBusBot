package src.main.BusBot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import src.main.BusBot.Test.HttpRequest;
import src.main.BusBot.config.BotConfig;

import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    final BotConfig config;

    static final String HELP_TEXT = "Вы нажали на помощь, но ее нет.\n\n" +
            "Надеюсь она когда-нибудь добавится.";

    public TelegramBot(BotConfig config) {
        this.config = config;
        List listOfCommands = new ArrayList<>();
        listOfCommands.add(new BotCommand("/start", "get a welcome message"));
        listOfCommands.add(new BotCommand("/mydata", "get your data store"));
        listOfCommands.add(new BotCommand("/schedule", "show рассписание"));
        listOfCommands.add(new BotCommand("/help", "помощь"));
        try {
            this.execute(new SetMyCommands(listOfCommands, new BotCommandScopeDefault(), null));
        } catch (TelegramApiException e) {
            //   log.error("Error setting bot's command list:" + e.getMessage() );
        }
    }

    @Override
    public String getBotToken() {
        return config.getToken();
    }

    @Override
    public String getBotUsername() {
        return config.getBotName();
    }

    @Override
    public void onUpdateReceived(Update update) {

        if (update.hasMessage() && update.getMessage().hasText()) {
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();

            switch (messageText) {
                case "/start":
                    startCommandReceived(chatId, update.getMessage().getChat().getFirstName());
                    break;
                case "/schedule":
                    showSchedule(chatId, update.getMessage().getChat().getUserName());
                    break;
                case "/mydata":
                    sendInlineKeyBoardMessage(chatId);
                    break;
                case "/help":
                    sendMessage(chatId, HELP_TEXT);
                    break;
                default:
                    sendMessage(chatId, "Sorry, command don't work");
            }
        } else if (update.hasCallbackQuery()) {
            String callbackData = update.getCallbackQuery().getData();
            String[] callbackDataParts = callbackData.split("/");
            long messageId = update.getCallbackQuery().getMessage().getMessageId();
            long chatId = update.getCallbackQuery().getMessage().getChatId();

            if (callbackDataParts[0].equals("маршрут")) {
                //  String text = update.getMessage().getChat().getUserName() +", вот рассписание маршруток столичный экспресс " + callbackDataParts[1] + " ➡\uFE0F " + callbackDataParts[2] + "на ";
                String text = callbackDataParts[1] + " ➡\uFE0F " + callbackDataParts[2];
                EditMessageText message = new EditMessageText();
                message.setChatId(String.valueOf(chatId));
                message.setText(text);
                message.setMessageId((int) (messageId));
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    System.out.println("ERROR " + e.getMessage());
                    //     log.error("Error occurred: " + e.getMessage());
                }
                // String text2 = update.getMessage().getChat().getUserName() + ", вот рассписание маршруток столичный экспресс " +
                //         callbackDataParts[1] + " ➡\uFE0F " + callbackDataParts[2] + "на ";
                chooseRouteDate(chatId);
                System.out.println('1');
//    showSchedule(chatId, update.getMessage().getChat().getUserName());
            } else if (callbackDataParts[0].equals("дата")) {
                String text = "дата";

                EditMessageText message = new EditMessageText();
                message.setChatId(String.valueOf(chatId));
                message.setText(text);
                message.setMessageId((int) (messageId));
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    System.out.println("ERROR " + e.getMessage());
                    //      log.error("Error occurred: " + e.getMessage());
                }

            }

        }
    }

    private void startCommandReceived(long chatId, String name) {

        String answer = "Hi, " + name + ", nice to meet you!";

        // log.info ("Replied to user " + name);
        sendMessage(chatId, answer);
        System.out.println("LOX");
    }

    private void sendMessage(long chatId, String TextToSend) {

        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(TextToSend);
        message.setParseMode(ParseMode.HTML);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            System.out.println("ERROR " + e.getMessage());
            //    log.error("Error occurred: " + e.getMessage());
        }
    }

    private void showSchedule(long chatId, String TextToSend) {

        HttpRequest httpRequest = new HttpRequest();
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(TextToSend + ", рассписание маршруток Минск --> Осиповичи на " + httpRequest.getDate());
        try {
            execute(message);
        } catch (TelegramApiException e) {
            System.out.println("ERROR " + e.getMessage());
            //     log.error("Error occurred: " + e.getMessage());
        }


        sendMessage(chatId, httpRequest.HttpRequest());
    }

    private void chooseRouteDate(long chatId) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText("Выберите дату");

        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        InlineKeyboardButton inlineKeyboardButton1 = new InlineKeyboardButton();
        InlineKeyboardButton inlineKeyboardButton2 = new InlineKeyboardButton();
        InlineKeyboardButton inlineKeyboardButton3 = new InlineKeyboardButton();
        InlineKeyboardButton inlineKeyboardButton4 = new InlineKeyboardButton();
        inlineKeyboardButton1.setText("data1");
        inlineKeyboardButton1.setCallbackData("дата");
        inlineKeyboardButton2.setText("data2");
        inlineKeyboardButton2.setCallbackData("дата");
        inlineKeyboardButton3.setText("data3");
        inlineKeyboardButton3.setCallbackData("дата");
        inlineKeyboardButton4.setText("data4");
        inlineKeyboardButton4.setCallbackData("дата");

        List<List<InlineKeyboardButton>> rowList = new ArrayList<>();

        List<InlineKeyboardButton> keyboardButtonsRow1 = new ArrayList<>();
        List<InlineKeyboardButton> keyboardButtonsRow2 = new ArrayList<>();
        List<InlineKeyboardButton> keyboardButtonsRow3 = new ArrayList<>();
        List<InlineKeyboardButton> keyboardButtonsRow4 = new ArrayList<>();

        keyboardButtonsRow1.add(inlineKeyboardButton1);
        keyboardButtonsRow2.add(inlineKeyboardButton2);
        keyboardButtonsRow3.add(inlineKeyboardButton3);
        keyboardButtonsRow4.add(inlineKeyboardButton4);


        rowList.add(keyboardButtonsRow1);
        rowList.add(keyboardButtonsRow2);
        rowList.add(keyboardButtonsRow3);
        rowList.add(keyboardButtonsRow4);
        inlineKeyboardMarkup.setKeyboard(rowList);

        message.setReplyMarkup(inlineKeyboardMarkup);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            System.out.println("ERROR " + e.getMessage());
            //        log.error("Error occurred: " + e.getMessage());
        }
    }

    private void ChooseTimeMenu(Message message) {
        List<List<InlineKeyboardButton>> buttons2 = new ArrayList<>();
        for (int i = 0; i <= 2; i++) {

            int two = i + 3;
            int three = i + 6;
            buttons2.add(
                    Arrays.asList(
                            InlineKeyboardButton.builder()
                                    .text(dtf.format(now.plusDays(i)))
                                    .callbackData("date" + (i) + ":" + dtf.format(now.plusDays(i)))
                                    .build(),
                            InlineKeyboardButton.builder()
                                    .text(dtf.format(now.plusDays(i + 3)))
                                    .callbackData("date" + (two) + ":" + dtf.format(now.plusDays(i + 3)))
                                    .build(),
                            InlineKeyboardButton.builder()
                                    .text(dtf.format(now.plusDays(i + 6)))
                                    .callbackData("date" + (three) + ":" + dtf.format(now.plusDays(i + 6)))
                                    .build()));
        }
        try {
            execute(
                    SendMessage.builder()
                            .text("Укажите дату ")
                            .chatId(message.getChatId().toString())
                            .replyMarkup(InlineKeyboardMarkup.builder().keyboard(buttons2).build())
                            .build());
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    private void sendInlineKeyBoardMessage(long chatId) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText("Выберите маршрут");

        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        InlineKeyboardButton inlineKeyboardButton1 = new InlineKeyboardButton();
        InlineKeyboardButton inlineKeyboardButton2 = new InlineKeyboardButton();
        InlineKeyboardButton inlineKeyboardButton3 = new InlineKeyboardButton();
        InlineKeyboardButton inlineKeyboardButton4 = new InlineKeyboardButton();
        inlineKeyboardButton1.setText("Минск ➡\uFE0F Осиповичи");
        inlineKeyboardButton1.setCallbackData("маршрут/Минск/Осиповичи");
        inlineKeyboardButton2.setText("Осиповичи ➡\uFE0F Минск");
        inlineKeyboardButton2.setCallbackData("маршрут/Осиповичи/Минск");
        inlineKeyboardButton3.setText("Осиповичи ➡\uFE0F Бобруйск");
        inlineKeyboardButton3.setCallbackData("маршрут/Осиповичи/Бобруйск");
        inlineKeyboardButton4.setText("Бобруйск ➡\uFE0F Осиповичи");
        inlineKeyboardButton4.setCallbackData("маршрут/Бобруйск/Осиповичи");

        List<List<InlineKeyboardButton>> rowList = new ArrayList<>();

        List<InlineKeyboardButton> keyboardButtonsRow1 = new ArrayList<>();
        List<InlineKeyboardButton> keyboardButtonsRow2 = new ArrayList<>();
        List<InlineKeyboardButton> keyboardButtonsRow3 = new ArrayList<>();
        List<InlineKeyboardButton> keyboardButtonsRow4 = new ArrayList<>();

        keyboardButtonsRow1.add(inlineKeyboardButton1);
        keyboardButtonsRow2.add(inlineKeyboardButton2);
        keyboardButtonsRow3.add(inlineKeyboardButton3);
        keyboardButtonsRow4.add(inlineKeyboardButton4);


        rowList.add(keyboardButtonsRow1);
        rowList.add(keyboardButtonsRow2);
        rowList.add(keyboardButtonsRow3);
        rowList.add(keyboardButtonsRow4);
        inlineKeyboardMarkup.setKeyboard(rowList);

        message.setReplyMarkup(inlineKeyboardMarkup);
        try {
            execute(message);
        } catch (TelegramApiException e) {
            System.out.println("ERROR " + e.getMessage());
            //        log.error("Error occurred: " + e.getMessage());
        }


        //return new SendMessage().setChatId(String.valueOf(chatId)).setText("Пример").setReplyMarkup(inlineKeyboardMarkup);
    }
}
