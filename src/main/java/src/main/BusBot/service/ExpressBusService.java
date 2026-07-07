package src.main.BusBot.service;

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

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class ExpressBusService {

    private static final String URL = "https://osipexpress.by/blocks/updatetimes.php";

    public String getSchedule(String date, String cityFromCode) {
        try {
            Document doc = Jsoup.connect(URL)
                    .data("sityId", cityFromCode)
                    .data("selDate", date)
                    .post();

            StringBuilder result = new StringBuilder();
            Elements options = doc.select("option");
            for (Element option : options) {
                String text = option.text();
                if (text.contains("ушёл")) {
                    continue;
                }
                String time = option.attr("value");
                boolean disabled = option.hasAttr("disabled");
                String seats = text.replace(time, "").trim();
                if (seats.startsWith("/")) {
                    seats = seats.substring(1).trim();
                }
                result.append(time).append(" - ").append(seats);
                result.append("\n");
            }
            return result.toString();
        } catch (IOException e) {
            return "Ошибка при получении расписания: " + e.getMessage();
        }
    }

    public SendMessage showExpressSchedule(long chatId) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText("Выберите маршрут");

        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        InlineKeyboardButton inlineKeyboardButton1 = new InlineKeyboardButton();
        InlineKeyboardButton inlineKeyboardButton2 = new InlineKeyboardButton();
        inlineKeyboardButton1.setText("Минск ➡\uFE0F Осиповичи");
        inlineKeyboardButton1.setCallbackData("route_express/Минск/Осиповичи");
        inlineKeyboardButton2.setText("Осиповичи ➡\uFE0F Минск");
        inlineKeyboardButton2.setCallbackData("route_express/Осиповичи/Минск");


        List<List<InlineKeyboardButton>> rowList = new ArrayList<>();

        List<InlineKeyboardButton> keyboardButtonsRow1 = new ArrayList<>();
        List<InlineKeyboardButton> keyboardButtonsRow2 = new ArrayList<>();

        keyboardButtonsRow1.add(inlineKeyboardButton1);
        keyboardButtonsRow2.add(inlineKeyboardButton2);


        rowList.add(keyboardButtonsRow1);
        rowList.add(keyboardButtonsRow2);
        inlineKeyboardMarkup.setKeyboard(rowList);

        message.setReplyMarkup(inlineKeyboardMarkup);
        return message;

    }

    public EditMessageText editRouteDateExpress(long chatId, long messageId, String cityFromCode, String fromCity, String toCity) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rowList = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        LocalDate today = LocalDate.now();

        List<InlineKeyboardButton> currentRow = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            InlineKeyboardButton btn = new InlineKeyboardButton();
            LocalDate date = today.plusDays(i);
            btn.setText(date.getDayOfWeek().getDisplayName(TextStyle.SHORT, new Locale("ru")) + " " + date.format(formatter));
            btn.setCallbackData("express-date/" + date.format(formatter) + "/" + cityFromCode + "/" + fromCity + "/" + toCity);
            currentRow.add(btn);
            if (currentRow.size() == 2) {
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

}
