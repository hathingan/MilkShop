package vn.edu.hcmuaf.fit.project.filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Filter bảo vệ các trang yêu cầu đăng nhập (profile, đơn hàng, thanh toán).
 * Nếu chưa đăng nhập → redirect về /Login kèm param redirect để quay lại sau khi login.
 */
@WebFilter(urlPatterns = {"/ca-nhan/*", "/don-hang/*", "/thanh-toan"})
public class UserAuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("auth") : null;

        if (user == null) {
            // Lưu URL hiện tại để redirect lại sau khi login
            String target = request.getRequestURI();
            if (request.getQueryString() != null) {
                target += "?" + request.getQueryString();
            }
            String loginUrl = request.getContextPath() + "/login?redirect="
                    + URLEncoder.encode(target, StandardCharsets.UTF_8);
            response.sendRedirect(loginUrl);
            return;
        }

        // Đã đăng nhập → cho đi tiếp
        chain.doFilter(servletRequest, servletResponse);
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void destroy() {
    }
}
