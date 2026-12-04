package vn.edu.hcmuaf.fit.project.controller.admin.admin_user_controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/staff")
public class AdminStaffController extends HttpServlet {
    final UserDao dao = new UserDao();
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        //lấy danh sách admin và staff
        List<User> managementList = dao.getUserByRole("management");
        String keyword = request.getParameter("search");
        int total = managementList.size();//tổng số admin+staff;
        int adminCount = 0;
        int staffCount = 0;
        int lockedCount = 0;

        for(User user: managementList){
            if(user.getAccount_locked()==1){
                lockedCount++;
            }
            String role = (user.getRole()!=null )? user.getRole().toLowerCase(): "";
            if("admin".equals(role)){
                adminCount++;

            }else if("staff".equals(role)){
                staffCount++;
            }
        }
        List<User>list;
        if(keyword!=null && !keyword.trim().isEmpty()){
            list = dao.searchUsersByGroup(keyword, "management", null);

        }else{
            list = managementList;
        }

        //gửi dữ liệu lên JSP
        request.setAttribute("users", list);
        request.setAttribute("total", total);
        request.setAttribute("adminCount", adminCount);
        request.setAttribute("staffCount", staffCount);
        request.setAttribute("lockedCount", lockedCount);
        request.setAttribute("keyword", keyword);
        // đúng là Admin thì cho phép vào trang nhân viên
        request.getRequestDispatcher("/JSP/admin/user/admin-staff.jsp").forward(request, response);




    }
}
