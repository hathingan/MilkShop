package vn.edu.hcmuaf.fit.project.controller.auth1;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import java.io.IOException;
@WebServlet(name = "Logout", value = "/Logout")

public class LogoutController  extends HttpServlet{

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        processLogout(request, response);
        response.sendRedirect(request.getContextPath()+ "/login");


    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        processLogout(request, response);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().print("{\"success\": true, \"message\": \"Đăng xuất thành công!\"}");
    }

    private void processLogout( HttpServletRequest request, HttpServletResponse response){
        //lấy session hiện tại
        HttpSession session = request.getSession(false); // session không tồn tại thì không tạo mới luôn
        if(session != null){
            session.invalidate();//xóa taonf bộ dữ liệu trong session

        }

        Cookie [] cookies = request.getCookies();
        for(Cookie cookie : cookies){
            if("rememberEmail".equalsIgnoreCase(cookie.getName())){
                cookie.setValue("");
                cookie.setPath("/");
                cookie.setMaxAge(0);
                response.addCookie(cookie);//gửi cookie đã sửa về ngược lain trình duyệt
                break;
            }

        }
    }
}
