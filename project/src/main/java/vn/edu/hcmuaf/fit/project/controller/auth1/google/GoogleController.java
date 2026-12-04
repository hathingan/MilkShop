package vn.edu.hcmuaf.fit.project.controller.auth1.google;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;



@WebServlet("/auth/google")
public class GoogleController extends HttpServlet { // lớp đièu hướng đăng nhập Google



    private static final String CLIENT_ID = "625950478641-4u2k6j9mvkjpdjcgbpslh07j469bmcpf.apps.googleusercontent.com";
    private static final String REDIRECT_URL = "http://localhost:8080/project/google-login";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String googleUrl = "https://accounts.google.com/o/oauth2/v2/auth"
                + "?client_id=" + URLEncoder.encode(CLIENT_ID, StandardCharsets.UTF_8)
                + "&redirect_uri=" +  URLEncoder.encode(REDIRECT_URL, StandardCharsets.UTF_8)
                + "&response_type=code"
                + "&scope=" + URLEncoder.encode("openid email profile", StandardCharsets.UTF_8)
                + "&access_type=offline"
                +  "&prompt=consent";

        response.sendRedirect(googleUrl);

    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

    }
}
