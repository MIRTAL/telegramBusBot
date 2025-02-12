package src.main.BusBot.Test;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.lang.reflect.Array;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.*;
import org.jsoup.select.Elements;

class Main {
    public static void main(String[] args) throws Exception {
        String uri = "https://bilet.osipovichi-minsk.by/schedules";

        // The parameters to include in the request
        String param1 = "0"; // station_from_id
        String param2 = "0"; // station_to_id=
        String param3 = "2"; // city_from_id= 1- OSP 2- Minsk 3 - BOBR 4 - M5
        String param4 = "1"; // city_to_id=
        String param5 = "20.04.2024"; // date=
        String param6 = "00:00"; // time=
        String param7 = "1"; // places=

        // Build the query string
        String queryString = "station_from_id=" + param1 + "&station_to_id=" + param2 + "&city_from_id=" + param3 + "&city_to_id=" + param4 + "&date=" + param5 + "&time=" + param6 + "&places=" + param7;

        // Append the query string to the URL
        uri += "?" + queryString;
        String redUri = "https://bilet.osipovichi-minsk.by/schedules?station_from_id=0&station_to_id=0&frame_id=&city_from_id=1&places=1&city_to_id=2&date=2024-04-21&time=09:00";
        URL url = new URL(redUri);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");

        int status = con.getResponseCode(); // совершаем запрос
        BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream())); // читаем ответ
        String inputLine;
        StringBuffer content = new StringBuffer();
        while ((inputLine = in.readLine()) != null) {
            content.append(inputLine);
        }
        in.close();
        //   System.out.println(content);

        GsonBuilder builder = new GsonBuilder();
        Gson gson = builder.create();
        responseFromServer response = gson.fromJson(String.valueOf(content), responseFromServer.class);
        //        System.out.println(response.html);

        Document doc = Jsoup.parse(response.html);
        Elements allRouts = doc.getElementsByClass("nf-routes");


        int i = 0;
        String race = "";
        for (Element allRout : allRouts) {
            for (Node route: allRout.childNodes()) {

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
                                                                        race += textNode.getWholeText();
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
        System.out.println(race);
        con.disconnect();
    }
}

//rout.childNode(1).childNode(1).childNode(3).childNode(1).childNode(1)

