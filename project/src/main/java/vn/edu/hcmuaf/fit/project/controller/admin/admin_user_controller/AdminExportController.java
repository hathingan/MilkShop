package vn.edu.hcmuaf.fit.project.controller.admin.admin_user_controller;


import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import vn.edu.hcmuaf.fit.project.dao.auth.UserDao;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/user/export")
public class AdminExportController extends HttpServlet {

    private UserDao dao = new UserDao();
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {

        String keyword = request.getParameter("search");
        String status = request.getParameter("status");
        String type = request.getParameter("type");

        if (type == null || type.trim().isEmpty()) {
            type = "customer";
        } else {
            type = type.trim().toLowerCase();
        }

        List<User> userList ;
        // không có lọc thì xuất toàn bộ
        if ((keyword == null || keyword.trim().isEmpty())
                && (status == null || status.trim().isEmpty())) {

            userList = dao.getUserByRole(type);
        }else{
            userList = dao.searchUsersByGroup(keyword,type, status);
        }

        //cấu hình tên file, tên sheet và tiêu đề cột linh hoạt theo từng trang
        String sheetName = "management".equals(type) ? "Nhan Vien" : "Khach Hang";
        String fileName = "management".equals(type) ? "danh_sach_nhan_vien.xlsx" : "danh_sach_khach_hang.xlsx";
        String dateHeader = "management".equals(type) ? "Ngày tham gia" : "Ngày đăng ký";
        String infoHeader = "management".equals(type) ? "Chức vụ" : "Địa chỉ";

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet(sheetName);
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setColor(IndexedColors.WHITE.getIndex());

        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.BLUE_GREY.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);

        Row headerRow = sheet.createRow(0);

        String[] headers = {"ID", "Họ tên", "Email", "Số điện thoại", infoHeader, dateHeader, "Trạng thái"};

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        int rowNum = 1;

        for (User user : userList) {

            Row row = sheet.createRow(rowNum++);

            row.createCell(0).setCellValue(user.getId());
            row.createCell(1).setCellValue(user.getFull_name());
            row.createCell(2).setCellValue(user.getEmail());
            row.createCell(3).setCellValue(
                    user.getPhone() == null ? "" : user.getPhone());

            if ("management".equals(type)) {
                row.createCell(4).setCellValue(user.getRole() == null ? "" : user.getRole().toUpperCase());
            } else {
                row.createCell(4).setCellValue(user.getAddress() == null ? "" : user.getAddress());
            }

            row.createCell(5).setCellValue(
                    String.valueOf(user.getCreated_at()));

            row.createCell(6).setCellValue(
                    user.getAccount_locked() == 1
                            ? "Bị khóa"
                            : "Hoạt động");
        }

        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        response.setContentType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

        response.setHeader(
                "Content-Disposition",
                "attachment; filename="+fileName);

        workbook.write(response.getOutputStream());
        workbook.close();




    }
}
