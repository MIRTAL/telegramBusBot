package src.main.BusBot.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.SneakyThrows;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.nodes.Node;
import org.jsoup.nodes.TextNode;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.MessageEntity;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import src.main.BusBot.Test.responseFromServer;
import src.main.BusBot.config.BotConfig;
import src.main.BusBot.entity.City;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static jakarta.xml.bind.DatatypeConverter.parseString;

@Component
public class TelegramBot extends TelegramLongPollingBot {

    final BotConfig config;

    private final CityModeService cityModeService = CityModeService.getInstance();

    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    LocalDateTime now = LocalDateTime.now();

    static final String HELP_TEXT = "Меня зовут BusBot. Я помогу тебе узнать количество свободных мест на нужный тебе маршрут.\n" +
            "Для этого нажми на /schedule";

    public TelegramBot(BotConfig config) {
        this.config = config;
        List listOfCommands = new ArrayList<>();
        listOfCommands.add(new BotCommand("/start", "Приветствие"));
        listOfCommands.add(new BotCommand("/schedule", "Узнать расписание"));
        listOfCommands.add(new BotCommand("/schedule_express", "Узнать расписание Express"));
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
        if (update.hasCallbackQuery()) {
            handleCallback(update.getCallbackQuery());
        } else if (update.hasMessage()) {
            handleMessage(update.getMessage());
        }

    }

    @SneakyThrows
    private void handleMessage(Message message) {
        // handle command
        if (message.hasText() && message.hasEntities()) {
            Optional<MessageEntity> commandEntity =
                    message.getEntities().stream().filter(e -> "bot_command".equals(e.getType())).findFirst();
            if (commandEntity.isPresent()) {
                String command =
                        message
                                .getText()
                                .substring(commandEntity.get().getOffset(), commandEntity.get().getLength());
                switch (command) {
                    case "/schedule":
                        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();
                        List<List<InlineKeyboardButton>> buttons2 = new ArrayList<>();
                        City cityFrom = cityModeService.getCityFrom(message.getChatId());
                        City cityTo = cityModeService.getCityTo(message.getChatId());
                        for (City city : City.values()) {
                            buttons.add(
                                    Arrays.asList(
                                            InlineKeyboardButton.builder()
                                                    .text(getCityButton(cityFrom, city))
                                                    .callbackData("FROM:" + city)
                                                    .build(),
                                            InlineKeyboardButton.builder()
                                                    .text(getCityButton(cityTo, city))
                                                    .callbackData("TO:" + city)
                                                    .build()));
                        }
                        execute(
                                SendMessage.builder()
                                        .text("Выберите город отправления и город прибытия")
                                        .chatId(message.getChatId().toString())
                                        .replyMarkup(InlineKeyboardMarkup.builder().keyboard(buttons).build())
                                        .build());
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
                        execute(
                                SendMessage.builder()
                                        .text("Укажите дату ")
                                        .chatId(message.getChatId().toString())
                                        .replyMarkup(InlineKeyboardMarkup.builder().keyboard(buttons2).build())
                                        .build());
                        return;
                    case "/start":
                        execute(
                                SendMessage.builder()
                                        .chatId(message.getChatId().toString())
                                        .text(welcome(message.getChatId(), message.getChat().getFirstName()))
                                        .build());
                        break;

//                    case "/schedule_express":
//                        execute(
//                                SendMessage.builder()
//                                        .chatId(message.getChatId().toString())
//                                        .text(getScheduleExpress())
//                                        .build());
//                        break;
                    case "/help":
                        execute(
                                SendMessage.builder()
                                        .chatId(message.getChatId().toString())
                                        .text(HELP_TEXT)
                                        .build());
                        break;
                }

            }
        }
//        if (message.hasText()) {
//            String messageText = message.getText();
//         //   String value = parseString(messageText);
//            City cityFrom = cityModeService.getCityFrom(message.getChatId());
//            City cityTo = cityModeService.getCityTo(message.getChatId());
//
//            if (!messageText.isEmpty()) {
//                if(cityFrom == cityTo || (cityFrom.getId() + cityTo.getId() == 5)){
//                    execute(
//                            SendMessage.builder()
//                                    .chatId(message.getChatId().toString())
//                                    .text("Направления "+ cityFrom +" ➡️ " + cityTo + " не существует, попробуйте еще раз /set_route")
//                                    .build());
//                }else {
//                    execute(
//                            SendMessage.builder()
//                                    .chatId(message.getChatId().toString())
//                                    .text(getInfo(cityFrom, cityTo, "24.03.2023"))
//                                    .build());
//                }
//                }
//        }
    }

    @SneakyThrows
    private String getScheduleExpress() {
        String POST_URL = "http://osipexpress.by/blocks/updatetimes.php";
        URL obj = new URL(POST_URL);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        con.setRequestMethod("POST");


// For POST only - START
        con.setDoOutput(true);
        String requestBody = "sityId=" + URLEncoder.encode("2", "UTF-8")
                + "&selDate=" + URLEncoder.encode("28.03.2023", "UTF-8");
        OutputStreamWriter writer = new OutputStreamWriter(con.getOutputStream());
        writer.write(requestBody);
        writer.flush();
        writer.close();
// For POST only - END

        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        String inputLine;
        StringBuffer response = new StringBuffer();

        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();
        Document doc = Jsoup.parse(String.valueOf(response));

        Elements div = doc.select("option");

        String answer = "";

        for (Element element : div) {
            for (Node child : element.childNodes()) {
                if (child instanceof TextNode textNode) {
                    answer += textNode.getWholeText() + "\n";
                    //    System.out.println(textNode.getWholeText() );
                }
            }
        }
        return answer;
    }

    @SneakyThrows
    private void handleCallback(CallbackQuery callbackQuery) {
        Message message = callbackQuery.getMessage();
        String time = callbackQuery.getMessage().getText();
        if (time.equals("Укажите дату")) {
            City cityFrom = cityModeService.getCityFrom(message.getChatId());
            City cityTo = cityModeService.getCityTo(message.getChatId());
            if (cityFrom == cityTo || (cityFrom.getId() + cityTo.getId() == 5)) {
                execute(
                        SendMessage.builder()
                                .chatId(message.getChatId().toString())
                                .text("Направления " + cityFrom + " ➡️ " + cityTo + " не существует, попробуйте еще раз /schedule")
                                .build());
            } else {
                String[] date = callbackQuery.getData().split(":");
                for (int i = 0; i <= 8; i++) {

                    if (date[0].equals("date" + i)) {
                        execute(
                                EditMessageText.builder()
                                        .chatId(message.getChatId().toString())
                                        .messageId(message.getMessageId())
                                        .text(date[1])
                                        .build());
                        execute(
                                SendMessage.builder()
                                        .chatId(message.getChatId().toString())
                                        .text(getInfo(cityFrom, cityTo, date[1]))
                                        .build());
                        break;
                    }
                }

            }
        }
        String[] param = callbackQuery.getData().split(":");
        String action = param[0];
        City newCity = City.valueOf(param[1]);
        switch (action) {
            case "FROM":
                cityModeService.setCityFrom(message.getChatId(), newCity);
                break;
            case "TO":
                cityModeService.setCityTo(message.getChatId(), newCity);
                break;
        }
        List<List<InlineKeyboardButton>> buttons = new ArrayList<>();
        City cityFrom = cityModeService.getCityFrom(message.getChatId());
        City cityTo = cityModeService.getCityTo(message.getChatId());
        for (City city : City.values()) {
            buttons.add(
                    Arrays.asList(
                            InlineKeyboardButton.builder()
                                    .text(getCityButton(cityFrom, city))
                                    .callbackData("FROM:" + city)
                                    .build(),
                            InlineKeyboardButton.builder()
                                    .text(getCityButton(cityTo, city))
                                    .callbackData("TO:" + city)
                                    .build()));
        }
        execute(
                EditMessageReplyMarkup.builder()
                        .chatId(message.getChatId().toString())
                        .messageId(message.getMessageId())
                        .replyMarkup(InlineKeyboardMarkup.builder().keyboard(buttons).build())
                        .build());

    }


    private String getCityButton(City saved, City current) {
        return saved == current ? current + " ✅" : current.name();
    }

    private String welcome(long chatId, String name) {

        String answer = "Привет, " + name + "!!\n" +
                "Меня зовут BusBot. Я помогу тебе узнать количество свободных мест на нужный тебе маршрут.\n" +
                "Для этого нажми на /schedule";

        // log.info ("Replied to user " + name);
        return answer;
    }

    private String getInfo(City from, City to, String date) {
        String uri = "https://bilet.osipovichi-minsk.by/schedules";
        // The parameters to include in the request
        String param1 = "station_from_id=0";
        String param2 = "station_to_id=0";
        String param3 = String.valueOf(from.getId());
        //  System.out.println(param3);
        String param4 = String.valueOf(to.getId());
        //  System.out.println(param4);
        String param5 = date;
        String param6 = "time=00:00";
        String param7 = "places=1";

        String race = "Расписание на " + param5 + "\nНаправление: " + from + " ➡️ " + to + "\n";

        String queryString = param1 + "&" + param2 + "&city_from_id=" + param3 + "&city_to_id=" + param4 + "&date=" + param5 + "&" + param6 + "&" + param7;

        // Append the query string to the URL
        uri += "?" + queryString;

        URL url = null;
        try {
            url = new URL(uri);
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
        HttpURLConnection con = null;
        try {
            con = (HttpURLConnection) url.openConnection();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try {
            con.setRequestMethod("GET");
        } catch (ProtocolException e) {
            throw new RuntimeException(e);
        }

        try {
            int status = con.getResponseCode(); // совершаем запрос
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        BufferedReader in = null; // читаем ответ
        try {
            in = new BufferedReader(new InputStreamReader(con.getInputStream()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        String inputLine;
        StringBuffer content = new StringBuffer();
        while (true) {
            try {
                if (!((inputLine = in.readLine()) != null)) break;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            content.append(inputLine);
        }
        try {
            in.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


race = parse(content, race);
        con.disconnect();
        return race;
    }

    public String parse(StringBuffer content, String race) {
        GsonBuilder builder = new GsonBuilder();
        Gson gson = builder.create();
        responseFromServer response = gson.fromJson(String.valueOf(content), responseFromServer.class);


        Document doc = Jsoup.parse(response.html);
        Elements allRouts = doc.getElementsByClass("nf-routes");


        int i = 0;
        for (Element allRout : allRouts) {
            for (Node route : allRout.childNodes()) {

                String routAttr = String.valueOf(route.attributes());
                if (routAttr.equals(" class=\"nf-route js_route  \"")) {
                    for (Node routeContainer : route.childNodes()) {
                        if (String.valueOf(routeContainer.attributes()).equals(" class=\"nf-route__container\"")) {
                            for (Node routeInfo : routeContainer.childNodes()) {
                                if (String.valueOf(routeInfo.attributes()).equals(" class=\"nf-route__info\"")) {
                                    for (Node routePath : routeInfo.childNodes()) {
                                        if (String.valueOf(routePath.attributes()).equals(" class=\"nf-route__path\"")) {
                                            for (Node routePoint : routePath.childNodes()) {
                                                if (String.valueOf(routePoint.attributes()).equals(" class=\"nf-route-point\"")) {
                                                    for (Node routeTime : routePoint.childNodes()) {
                                                        if (String.valueOf(routeTime.attributes()).equals(" class=\"nf-route-point__time\"")) {
                                                            for (Node time : routeTime.childNodes()) {
                                                                if (time instanceof TextNode textNode) {
                                                                    if (i == 0) {
                                                                        race += textNode.getWholeText() + " - ";
                                                                    }
                                                                    if (i == 1) {
                                                                        race += textNode.getWholeText()+ " /order ";
                                                                    }
                                                                    if (i == 2) {
                                                                        i = 0;
                                                                        race += "\n" + textNode.getWholeText() + " - ";

                                                                    }
                                                                    i++;
                                                                }
                                                            }

                                                        }


                                                    }

                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                } else if (routAttr.equals(" class=\"nf-route js_route  is-disabled  \"")) {
                    for (Node routeContainer : route.childNodes()) {
                        if (String.valueOf(routeContainer.attributes()).equals(" class=\"nf-route__container\"")) {
                            for (Node routeInfo : routeContainer.childNodes()) {
                                if (String.valueOf(routeInfo.attributes()).equals(" class=\"nf-route__info\"")) {
                                    for (Node routePath : routeInfo.childNodes()) {
                                        if (String.valueOf(routePath.attributes()).equals(" class=\"nf-route__path\"")) {
                                            for (Node routePoint : routePath.childNodes()) {
                                                if (String.valueOf(routePoint.attributes()).equals(" class=\"nf-route-point\"")) {
                                                    for (Node routeTime : routePoint.childNodes()) {
                                                        if (String.valueOf(routeTime.attributes()).equals(" class=\"nf-route-point__time\"")) {
                                                            for (Node time : routeTime.childNodes()) {
                                                                if (time instanceof TextNode textNode) {
                                                                    if (i == 0) {
                                                                        race += textNode.getWholeText() + " - ";
                                                                    }
                                                                    if (i == 1) {
                                                                        race += textNode.getWholeText() + " Мест нет";
                                                                    }
                                                                    if (i == 2) {
                                                                        i = 0;
                                                                        race += "\n" + textNode.getWholeText() + " - ";

                                                                    }
                                                                    i++;
                                                                }
                                                            }

                                                        }


                                                    }

                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }


            }


        }

return race;
    }


    }


