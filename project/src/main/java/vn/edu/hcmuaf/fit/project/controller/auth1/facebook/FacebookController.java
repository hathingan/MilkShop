package vn.edu.hcmuaf.fit.project.controller.auth1.facebook;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/auth/facebook")
public class FacebookController extends HttpServlet {
    private static final String FACEBOOK_APP_ID = "918431777477315";
    private static final String REDIRECT_URI = "https://reediest-leslie-unrepugnantly.ngrok-free.dev/project/auth/facebook/callback";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {



        String facebookAuthUrl = "https://www.facebook.com/v19.0/dialog/oauth"
                + "?client_id=" + FACEBOOK_APP_ID
                + "&redirect_uri=" + URLEncoder.encode(REDIRECT_URI, StandardCharsets.UTF_8)
                + "&scope=email,public_profile";

        response.sendRedirect(facebookAuthUrl);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

    }
}
