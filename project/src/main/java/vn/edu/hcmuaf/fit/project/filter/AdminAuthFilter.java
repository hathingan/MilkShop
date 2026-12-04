package vn.edu.hcmuaf.fit.project.filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;

/**
 * Filter bảo vệ tất cả endpoint admin.
 * Chỉ cho phép user đã đăng nhập với role = "admin" truy cập.
 */
@WebFilter(urlPatterns = {"/admin/*", "/api/admin/*"})
public class AdminAuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("auth") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (session != null) ? (User) session.getAttribute("auth") : null;
        if (user == null) {
            response.sendRedirect(
                    request.getContextPath() + "/login");
            return;
        }

        String role = (user.getRole() != null) ? user.getRole().trim() : "";
        String path = request.getRequestURI()
                .substring(request.getContextPath().length());


        //admin
        if ("admin".equalsIgnoreCase(role)) {
            chain.doFilter(servletRequest, servletResponse);
            return;
        }
        //staff
        if ("staff".equalsIgnoreCase(role)) {
            //staff thì đi vào admin/user(quản lý danh sách khcahs hàng)
            if (path.startsWith("/admin/customer")) {
                chain.doFilter(servletRequest, servletResponse);
            } else {
                //nếu có tình vào các trang admin khác thì ep quay lại trang ql khách hàng
                response.sendRedirect(request.getContextPath() + "/admin/customer?role=customer&active=users-customers");
            }
            return;
        }
        response.sendRedirect(request.getContextPath()+"/trang-chu");


}

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Không cần khởi tạo gì
    }

    @Override
    public void destroy() {
        // Không cần dọn dẹp gì
    }
}