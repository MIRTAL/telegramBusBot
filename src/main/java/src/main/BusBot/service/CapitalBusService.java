package src.main.BusBot.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class CapitalBusService {

    private static final String API_URL = "https://bilet.osipovichi-minsk.by/schedules";

    public String getSchedule(String date, String cityFromId, String cityToId) {
        try {
            String query = "date=" + URLEncoder.encode(date, StandardCharsets.UTF_8)
                    + "&frame_id=&city_from_id=" + cityFromId
                    + "&places=1&city_to_id=" + cityToId + "&time=";

            URL url = new URL(API_URL + "?" + query);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            in.close();

            GsonBuilder builder = new GsonBuilder();
            Gson gson = builder.create();
            ResponseData response = gson.fromJson(content.toString(), ResponseData.class);

            Document doc = Jsoup.parse(response.html);
            Elements routes = doc.getElementsByClass("nf-route__path");

            StringBuilder result = new StringBuilder();
            for (Element route : routes) {
                String departure = route.getElementsByClass("nf-route-point__time").get(0).text();
                String arrival = route.getElementsByClass("nf-route-point__time").get(1).text();
                String seats = route.getElementsByClass("nf-route-transport-seats").text();
                result.append(departure).append(" - ").append(arrival).append(" - ").append(seats).append("\n");
            }

            con.disconnect();
            return result.toString();

        } catch (IOException e) {
            return "Ошибка при получении расписания: " + e.getMessage();
        }
    }


    public EditMessageText editRouteDateCapital(long chatId, long messageId, String cityFromId, String cityToId, String fromCity, String toCity) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rowList = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        LocalDate today = LocalDate.now();

        List<InlineKeyboardButton> currentRow = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            InlineKeyboardButton btn = new InlineKeyboardButton();
            LocalDate date = today.plusDays(i);
            btn.setText(date.getDayOfWeek().getDisplayName(TextStyle.SHORT, new Locale("ru")) + " " + date.format(formatter));
            btn.setCallbackData("capital-date/" + date.format(formatter) + "/" + cityFromId + "/" + cityToId + "/" + fromCity + "/" + toCity);
            currentRow.add(btn);
            if (currentRow.size() == 3) {
                rowList.add(currentRow);
                currentRow = new ArrayList<>();
            }
        }

        inlineKeyboardMarkup.setKeyboard(rowList);
        EditMessageText message = new EditMessageText();
        message.setChatId(String.valueOf(chatId));
        message.setText(fromCity + " ➡\uFE0F " + toCity + "\nВыберите дату");
        message.setMessageId((int) messageId);
        message.setReplyMarkup(inlineKeyboardMarkup);
        return message;

    }

    public SendMessage showCapitalSchedule(long chatId) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText("Выберите маршрут");

        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        InlineKeyboardButton inlineKeyboardButton1 = new InlineKeyboardButton();
        InlineKeyboardButton inlineKeyboardButton2 = new InlineKeyboardButton();
        InlineKeyboardButton inlineKeyboardButton3 = new InlineKeyboardButton();
        InlineKeyboardButton inlineKeyboardButton4 = new InlineKeyboardButton();
        inlineKeyboardButton1.setText("Минск ➡\uFE0F Осиповичи");
        inlineKeyboardButton1.setCallbackData("route_capital/Минск/Осиповичи");
        inlineKeyboardButton2.setText("Осиповичи ➡\uFE0F Минск");
        inlineKeyboardButton2.setCallbackData("route_capital/Осиповичи/Минск");
        inlineKeyboardButton3.setText("Осиповичи ➡\uFE0F Бобруйск");
        inlineKeyboardButton3.setCallbackData("route_capital/Осиповичи/Бобруйск");
        inlineKeyboardButton4.setText("Бобруйск ➡\uFE0F Осиповичи");
        inlineKeyboardButton4.setCallbackData("route_capital/Бобруйск/Осиповичи");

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
        return message;



        //return new SendMessage().setChatId(String.valueOf(chatId)).setText("Пример").setReplyMarkup(inlineKeyboardMarkup);
    }

    private static class ResponseData {
        String result;
        String html;
        String return_html;
    }
}
