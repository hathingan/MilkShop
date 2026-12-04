package vn.edu.hcmuaf.fit.project.controller.auth1.utils;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import vn.edu.hcmuaf.fit.project.model.auth.FacebookUser;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class FacebookUtils {

    private static final String  FACEBOOK_APP_ID = "918431777477315";
    private static final String  FACEBOOK_APP_SECRET = "5ce9c33edc0be2678501fac6d89e13eb";
    private static final String REDIRECT_URI = "https://reediest-leslie-unrepugnantly.ngrok-free.dev/project/auth/facebook/callback";

    public static String getToken(String code) throws Exception {
        String url = "https://graph.facebook.com/v19.0/oauth/access_token"
                + "?client_id=" + FACEBOOK_APP_ID
                + "&redirect_uri=" + URLEncoder.encode(REDIRECT_URI, StandardCharsets.UTF_8)
                + "&client_secret=" + FACEBOOK_APP_SECRET
                + "&code=" + code;

        // tạo kết nối đến url để gửi request
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("GET");

        // đọc response từ facebook trả về
        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();

        JsonObject jsonObject = new Gson().fromJson(response.toString(), JsonObject.class);
        return jsonObject.get("access_token").getAsString();
    }

    public static FacebookUser getUserInfo(String accessToken) throws Exception {
        String url = "https://graph.facebook.com/me?fields=id,name,email&access_token="
                + URLEncoder.encode(accessToken, StandardCharsets.UTF_8); // tạo url này để gọi API

        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("GET");

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();

        JsonObject jsonObject = new Gson().fromJson(response.toString(), JsonObject.class);

        FacebookUser user = new FacebookUser();
        user.setId(jsonObject.get("id").getAsString());
        user.setName(jsonObject.get("name").getAsString());

        // kiểm tra email vì không phải lúc nào facebook cũng trả email
        if (jsonObject.has("email") && !jsonObject.get("email").isJsonNull()) {
            user.setEmail(jsonObject.get("email").getAsString());
        } else {
            user.setEmail(user.getId() + "@facebook.local");
        }

        return user;
    }
}
