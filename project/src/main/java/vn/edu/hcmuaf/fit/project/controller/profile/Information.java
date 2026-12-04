package vn.edu.hcmuaf.fit.project.controller.profile;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;

@WebServlet(name = "Infomation", value = "/ca-nhan/thong-tin-ca-nhan")
@MultipartConfig
public class Information extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/JSP/profile/information.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String gender = request.getParameter("gender");
        String phone = request.getParameter("phone");

        HttpSession session = request.getSession();
        User user = (User)session.getAttribute("auth");

        if(user == null){
            response.getWriter().print("{\"success\": false, \"message\": \"Chưa đăng nhập\"}");
            return;
        }

        if (fullName == null || fullName.trim().isEmpty()) {
            response.getWriter().print("{\"success\": false, \"message\": \"Tên không được rỗng\"}");
            return;
        }

        if(phone == null || phone.trim().isEmpty()){
            response.getWriter().print("{\"success\": false, \"message\": \"Số điện thoại không được rỗng\"}");
            return;
        }

        String phoneRegex = "^(03|05|07|08|09)\\d{8}$";

        if (!phone.trim().matches(phoneRegex)) {
            response.getWriter().print("{\"success\": false, \"message\": \"Số điện thoại không đúng định dạng Việt Nam (10 số)!\"}");
            return;
        }
        UserDao dao = new UserDao();
        boolean isUpdated = dao.updateProfile(user.getId(), fullName, email, gender, phone, null);
        if (isUpdated) {

        User userUpdate = dao.findById(user.getId());
        // update session
        session.setAttribute("auth", userUpdate);
        session.setAttribute("username", userUpdate.getFull_name());

        // trả json
        String json = "{"
                + "\"success\": true,"
                + "\"fullName\": \"" + userUpdate.getFull_name() + xuLyChuoiJson(userUpdate.getFull_name())+"\","
                + "\"email\": \"" + userUpdate.getEmail() + "\","
                +"\"phone\": \"" + xuLyChuoiJson(userUpdate.getPhone()) + "\","
                + "\"address\": \"" + xuLyChuoiJson(userUpdate.getAddress()) + "\""
                + "}";

        response.getWriter().print(json);
        } else {
            response.getWriter().print("{\"success\": false, \"message\": \"Có lỗi xảy ra, không thể lưu thông tin!\"}");
        }
        response.getWriter().flush();

    }

    private String xuLyChuoiJson(String text) {
        if (text == null) return "";
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}