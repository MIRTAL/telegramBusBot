package src.main.BusBot.service;

import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.ParseMode;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import src.main.BusBot.config.BotConfig;

import java.util.ArrayList;
import java.util.List;


@Service
public class TelegramBot extends TelegramLongPollingBot {

    final BotConfig config;
    final ExpressBusService expressBusService;
    final CapitalBusService capitalBusService;

    static final String HELP_TEXT = "Помощь по командам:\n\n" +
            "/start - Главное меню\n" +
            "/express - Расписание на маршрутку Осиповичский экспресс\n" +
            "/capital - Расписание на маршрутку Столичный маршрут\n" +
            "/help - Эта справка";

    public TelegramBot(BotConfig config, ExpressBusService expressBusService, CapitalBusService capitalBusService) {
        this.config = config;
        this.expressBusService = expressBusService;
        this.capitalBusService = capitalBusService;
        List listOfCommands = new ArrayList<>();
        listOfCommands.add(new BotCommand("/start", "Главная страница"));
        listOfCommands.add(new BotCommand("/express", "Расписание на маршрутку Осиповичский экспресс"));
        listOfCommands.add(new BotCommand("/capital", "Расписание на маршрутку Столичный маршрут"));
        listOfCommands.add(new BotCommand("/help", "Помощь"));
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
                case "/capital":
                    SendMessage message = capitalBusService.showCapitalSchedule(chatId);
                    try {
                        execute(message);
                    } catch (TelegramApiException e) {
                        System.out.println("ERROR " + e.getMessage());
                        //        log.error("Error occurred: " + e.getMessage());
                    }
                    break;
                case "/express":
                    SendMessage message2 = expressBusService.showExpressSchedule(chatId);
                    try {
                        execute(message2);
                    } catch (TelegramApiException e) {
                        System.out.println("ERROR " + e.getMessage());
                        //        log.error("Error occurred: " + e.getMessage());
                    }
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

            if (callbackDataParts[0].equals("route_express")) {
                String fromCity = callbackDataParts[1];
                String toCity = callbackDataParts[2];
                String cityFromCode = fromCity.equals("Минск") ? "1" : "2";
                EditMessageText message = expressBusService.editRouteDateExpress(chatId, messageId, cityFromCode, fromCity, toCity);
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    System.out.println("ERROR " + e.getMessage());
                }
            } else if (callbackDataParts[0].equals("route_capital")) {
                String fromCity = callbackDataParts[1];
                String toCity = callbackDataParts[2];
                EditMessageText message = capitalBusService.editRouteDateCapital(chatId, messageId, getCityId(fromCity), getCityId(toCity), fromCity, toCity);
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    System.out.println("ERROR " + e.getMessage());
                }
            } else if (callbackDataParts[0].equals("express-date")) {
                String selectedDate = callbackDataParts[1];
                String cityFromCode = callbackDataParts[2];
                String fromCity = callbackDataParts[3];
                String toCity = callbackDataParts[4];
                String schedule = expressBusService.getSchedule(selectedDate, cityFromCode);
                String text = "Расписание на осиповичский экспресс\n" + fromCity + " ➡\uFE0F " + toCity + "\n" + selectedDate + "\n--------------------------------------\n" + schedule;

                EditMessageText message = new EditMessageText();
                message.setChatId(String.valueOf(chatId));
                message.setText(text);
                message.setMessageId((int) (messageId));
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    System.out.println("ERROR " + e.getMessage());
                }

            } else if (callbackDataParts[0].equals("capital-date")) {
                String selectedDate = callbackDataParts[1];
                String cityFromId = callbackDataParts[2];
                String cityToId = callbackDataParts[3];
                String fromCity = callbackDataParts[4];
                String toCity = callbackDataParts[5];
                String schedule = capitalBusService.getSchedule(selectedDate, cityFromId, cityToId);
                String text = "Расписание на столичный маршрут\n" + fromCity + " ➡\uFE0F " + toCity + "\n" + selectedDate + "\n--------------------------------------\n" + schedule;

                EditMessageText message = new EditMessageText();
                message.setChatId(String.valueOf(chatId));
                message.setText(text);
                message.setMessageId((int) (messageId));
                try {
                    execute(message);
                } catch (TelegramApiException e) {
                    System.out.println("ERROR " + e.getMessage());
                }

            }

        }
    }

    private String getCityId(String city) {
        switch (city) {
            case "Минск":
                return "2";
            case "Осиповичи":
                return "1";
            case "Бобруйск":
                return "3";
            default:
                return "2";
        }
    }

    private void startCommandReceived(long chatId, String name) {
        String answer = "👋 Привет, " + name + "!\n\n" +
                "Я бот для просмотра расписания маршруток.\n\n" +
                "Доступные команды:\n" +
                "/express - Расписание на маршрутку Осиповичский экспресс\n" +
                "/schedule - Расписание на маршрутку Столичный маршрут\n" +
                "/help - Помощь";

        sendMessage(chatId, answer);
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

}
