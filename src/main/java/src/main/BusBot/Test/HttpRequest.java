package src.main.BusBot.Test;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.ProtocolException;
import java.net.URL;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

public class HttpRequest {

    private String uri = "https://bilet.osipovichi-minsk.by/schedules";

        // The parameters to include in the request

    public String getDate() {
        return date;
    }

    private String date = "date=2026-07-10";
    private final String frameId = "frame_id=";
    private String cityFromId = "city_from_id=2";
    private final String places = "places=1";
    private String cityToId = "city_to_id=1";
    private final String time = "time=";

    String race = "" ;

    public String HttpRequest(){
        String queryString = date + "&" +frameId + "&" +cityFromId + "&" +places + "&" +cityToId + "&" +time;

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


        GsonBuilder builder = new GsonBuilder();
        Gson gson = builder.create();
        responseFromServer response = gson.fromJson(String.valueOf(content), responseFromServer.class);


        Document doc = Jsoup.parse(response.html);
        Elements div = doc.getElementsByClass("nf-route__path");
        String divText = div.text();
    //    System.out.println(div.get(1).text());

        int i=0;

        for (Element element : div) {
            race += (element.getElementsByClass("nf-route-point__time").get(0).text() + " - " +
                    element.getElementsByClass("nf-route-point__time").get(1).text() + " <b>" +
                    element.getElementsByClass("nf-route-transport-seats").text() + "</b> \n");

        }
        con.disconnect();
        return race;
    }

}