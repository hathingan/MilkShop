package vn.edu.hcmuaf.fit.project.controller.auth1;

import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;

@WebServlet(name = "SignUp", value = "/SignUp")
public class SignUp extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        request.getRequestDispatcher("/JSP/auth/sign_up.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        // lấy dữ liệu từ form trươc
        String userName = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");


        UserDao dao = new UserDao();

        //kiểm tra dữ liệu rỗng
        if(userName == null || userName.trim().isEmpty()||
                email == null || email.trim().isEmpty() ||
                password == null || password.trim().isEmpty()){
            request.setAttribute("error", "Vui lòng nhập đầy đủ thông tin ");
            request.getRequestDispatcher("/JSP/auth/sign_up.jsp").forward(request, response);
            return;

        }

        //kiểm tra định dạng tên
        String usernameRegex = "^[a-zA-Z_]+$";
        if(!userName.matches(usernameRegex)){
            request.setAttribute("username", userName);
            request.setAttribute("email", email);
            request.getRequestDispatcher("/JSP/auth/sign_up.jsp").forward(request, response);
            return;
        }

        // kiểm tra định dangj password
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9]).{8,}$";
        if (!password.matches(passwordRegex)) {
            request.setAttribute("username", userName);
            request.setAttribute("email", email);
            request.getRequestDispatcher("/JSP/auth/sign_up.jsp").forward(request, response);
            return;
        }

        // kiểm tra định dạng email
        if(!dao.isValidEmail(email)){
            request.setAttribute("username", userName);
            request.setAttribute("email", email);
            request.getRequestDispatcher("/JSP/auth/sign_up.jsp").forward(request, response);
            return;
        }


        // Giữ lại dữ liệu khi lỗi
        request.setAttribute("username", userName);
        request.setAttribute("email", email);

        // kiểm tra tài khoản tồn tại hay chưa
        if(dao.isExist(email)){
            request.setAttribute("error", "Email đã tồn tại. Vui lòng nhập email khác");
            request.getRequestDispatcher("/JSP/auth/sign_up.jsp").forward(request, response);
            return;
        }

        // lưu user
        boolean isSuccess = dao.register(userName, email, password, null, null, null);

        if(isSuccess){
            request.setAttribute("success", "Đăng kí thành công. Vui lòng chuyển sang trang đăng nhập");
            request.getRequestDispatcher("/JSP/auth/sign_up.jsp").forward(request, response);

        }else{
            request.setAttribute("error", "Đăng kí không thành công");
            request.getRequestDispatcher("/JSP/auth/sign_up.jsp").forward(request, response);
        }


    }
}
