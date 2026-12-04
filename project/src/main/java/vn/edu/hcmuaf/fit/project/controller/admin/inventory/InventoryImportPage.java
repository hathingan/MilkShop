package vn.edu.hcmuaf.fit.project.controller.admin.inventory;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import vn.edu.hcmuaf.fit.project.dao.admin.inventory.ImportDAO;
import vn.edu.hcmuaf.fit.project.dao.admin.inventory.InventoryDAO;
import vn.edu.hcmuaf.fit.project.model.admin.inventory.Import;
import vn.edu.hcmuaf.fit.project.model.admin.inventory.ImportItem;
import vn.edu.hcmuaf.fit.project.model.auth.User;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet(name = "InventoryImportPage", value = "/admin/inventory-import")
public class InventoryImportPage extends HttpServlet {
    private final transient InventoryDAO inventoryDAO = new InventoryDAO();
    private final transient ImportDAO importDAO = new ImportDAO();
    private final transient Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!isAdmin(request, response)) return;
        request.setCharacterEncoding("UTF-8");

        String action = trim(request.getParameter("action"));
        if ("search-variants".equals(action)) {
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/json; charset=UTF-8");
            String q = trim(request.getParameter("q"));
            int limit = parsePositiveInt(request.getParameter("limit"), 12);
            writeJson(response, Map.of(
                    "success", true,
                    "data", importDAO.searchVariants(q, limit)
            ));
            return;
        }

        User admin = getAdmin(request);
        List<Map<String, Object>> items = inventoryDAO.getInventoryList(null, null, null, "low", 3, 0);
        if (items == null || items.isEmpty()) {
            items = inventoryDAO.getInventoryList(null, null, null, null, 3, 0);
        }

        String importCode = importDAO.generateNextImportCode();
        request.setAttribute("importCode", importCode);
        request.setAttribute("importDate", LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        request.setAttribute("adminName", admin != null && admin.getFull_name() != null
                ? admin.getFull_name()
                : "Admin");
        request.setAttribute("items", items);

        request.getRequestDispatcher("/JSP/admin/admin-inventory-import.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!isAdmin(request, response)) return;
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");

        try {
            ImportRequest payload = gson.fromJson(request.getReader(), ImportRequest.class);
            if (payload == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                writeJson(response, Map.of("success", false, "message", "Du lieu trong"));
                return;
            }

            boolean confirm = "confirm".equalsIgnoreCase(payload.action);
            Import imp = buildImport(request, payload);
            List<ImportItem> items = buildItems(payload.items);
            if (items.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                writeJson(response, Map.of("success", false, "message", "Phieu nhap can it nhat 1 mat hang"));
                return;
            }

            int importId = importDAO.saveImport(imp, items, confirm);
            writeJson(response, Map.of(
                    "success", importId > 0,
                    "importId", importId,
                    "importCode", imp.getImportCode(),
                    "status", confirm ? "confirmed" : "draft",
                    "message", confirm ? "Da xac nhan nhap kho" : "Da luu ban nhap"
            ));
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJson(response, Map.of("success", false, "message", e.getMessage()));
        } catch (JsonSyntaxException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            writeJson(response, Map.of("success", false, "message", "JSON khong hop le"));
        } catch (SQLException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            writeJson(response, Map.of("success", false, "message", "Khong luu duoc phieu nhap"));
        }
    }

    private boolean isAdmin(HttpServletRequest request, HttpServletResponse response) throws IOException {
        var session = request.getSession(false);
        if (session == null || !(session.getAttribute("auth") instanceof User)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        User user = (User) session.getAttribute("auth");
        if (user.getRole() == null || !user.getRole().equalsIgnoreCase("admin")) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Forbidden");
            return false;
        }
        return true;
    }

    private User getAdmin(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session == null) return null;
        Object authObj = session.getAttribute("auth");
        return authObj instanceof User ? (User) authObj : null;
    }

    private Import buildImport(HttpServletRequest request, ImportRequest payload) {
        Import imp = new Import();
        imp.setImportCode(trim(payload.importCode));
        imp.setSupplier(trim(payload.supplier));
        imp.setImportDate(parseSqlDate(payload.importDate, true));
        imp.setNote(trim(payload.note));
        imp.setTotalCost(calculateTotal(payload.items));

        User admin = getAdmin(request);
        if (admin != null && admin.getId() > 0) {
            imp.setCreatedBy(admin.getId());
        }
        return imp;
    }

    private List<ImportItem> buildItems(List<ImportItemRequest> rows) {
        List<ImportItem> result = new ArrayList<>();
        if (rows == null) return result;
        for (ImportItemRequest row : rows) {
            if (row == null) continue;
            if (row.variantId <= 0) throw new IllegalArgumentException("Mat hang khong hop le");
            if (row.quantity <= 0) throw new IllegalArgumentException("So luong phai lon hon 0");
            if (row.unitCost < 0) throw new IllegalArgumentException("Gia nhap khong hop le");

            ImportItem item = new ImportItem();
            item.setVariantId(row.variantId);
            item.setQuantity(row.quantity);
            item.setUnitCost(row.unitCost);
            item.setExpiryDate(parseSqlDate(row.expiryDate, false));
            result.add(item);
        }
        return result;
    }

    private double calculateTotal(List<ImportItemRequest> rows) {
        if (rows == null) return 0;
        double total = 0;
        for (ImportItemRequest row : rows) {
            if (row != null && row.quantity > 0 && row.unitCost >= 0) {
                total += row.quantity * row.unitCost;
            }
        }
        return total;
    }

    private Date parseSqlDate(String value, boolean required) {
        String trimmed = trim(value);
        if (trimmed == null) {
            if (required) return Date.valueOf(LocalDate.now());
            return null;
        }
        try {
            return Date.valueOf(LocalDate.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Ngay khong hop le");
        }
    }

    private void writeJson(HttpServletResponse response, Object payload) throws IOException {
        response.getWriter().write(gson.toJson(payload));
    }

    private String trim(String s) {
        return s == null ? null : s.trim().isEmpty() ? null : s.trim();
    }

    private Integer parseIntNullable(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return null; }
    }

    private int parsePositiveInt(String s, int def) {
        Integer v = parseIntNullable(s);
        return (v == null || v <= 0) ? def : v;
    }

    private static class ImportRequest {
        private String action;
        private String importCode;
        private String supplier;
        private String importDate;
        private String note;
        private List<ImportItemRequest> items;
    }

    private static class ImportItemRequest {
        private int variantId;
        private int quantity;
        private double unitCost;
        private String expiryDate;
    }
}
