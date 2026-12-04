package vn.edu.hcmuaf.fit.project.controller.cart;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import vn.edu.hcmuaf.fit.project.model.cart.CartItem;
import vn.edu.hcmuaf.fit.project.model.product.Product;
import vn.edu.hcmuaf.fit.project.services.ProductService;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet(name = "CartController", value = "/gio-hang")
public class CartController extends HttpServlet {

    private final ProductService productService = new ProductService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        Map<Integer, CartItem> cart = getCart(session);

        List<CartItem> items = new ArrayList<>();
        int totalQuantity = 0;
        double totalAmount = 0.0;

        if (cart != null && !cart.isEmpty()) {
            for (Map.Entry<Integer, CartItem> entry : cart.entrySet()) {
                CartItem item = entry.getValue();
                if (item == null || item.getProduct() == null) continue;

                // D3: Cập nhật giá mới nhất từ DB (phòng trường hợp flash sale hết hạn)
                Product freshProduct = productService.getProductById(entry.getKey());
                if (freshProduct != null) {
                    item.setProduct(freshProduct);
                    item.setPrice(freshProduct.getPrice());
                }

                items.add(item);
                totalQuantity += Math.max(item.getQuantity(), 0);
                totalAmount += item.getTotalPrice();
            }
            // Cập nhật lại cart trong session sau khi refresh giá
            if (session != null) session.setAttribute("cart", cart);
        }

        // Gợi ý sản phẩm: lấy từ category của sản phẩm đầu tiên trong giỏ,
        // nếu giỏ trống thì lấy sản phẩm mới nhất
        List<Product> suggested;
        if (!items.isEmpty() && items.get(0).getProduct().getCategory() != null) {
            String category = items.get(0).getProduct().getCategory();
            suggested = productService.getRelatedProducts(category);
            // Loại bỏ sản phẩm đã có trong giỏ
            final Map<Integer, CartItem> cartMap = cart;
            suggested.removeIf(p -> cartMap.containsKey(p.getId()));
            // Nếu không đủ 5, bổ sung từ sản phẩm mới
            if (suggested.size() < 5) {
                List<Product> newProducts = productService.getNewProduct();
                for (Product p : newProducts) {
                    if (suggested.size() >= 5) break;
                    boolean alreadyIn = suggested.stream().anyMatch(s -> s.getId() == p.getId());
                    if (!alreadyIn && !cartMap.containsKey(p.getId())) {
                        suggested.add(p);
                    }
                }
            }
            if (suggested.size() > 5) suggested = suggested.subList(0, 5);
        } else {
            suggested = productService.getNewProduct();
            if (suggested.size() > 5) suggested = suggested.subList(0, 5);
        }

        request.setAttribute("cartItems", items);
        request.setAttribute("cartTotalQuantity", totalQuantity);
        request.setAttribute("cartTotalAmount", totalAmount);
        request.setAttribute("suggestedProducts", suggested);

        request.getRequestDispatcher("/JSP/cart/cart.jsp").forward(request, response);
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, CartItem> getCart(HttpSession session) {
        if (session == null) return null;
        Object o = session.getAttribute("cart");
        if (o instanceof Map) {
            return (Map<Integer, CartItem>) o;
        }
        return null;
    }
}

