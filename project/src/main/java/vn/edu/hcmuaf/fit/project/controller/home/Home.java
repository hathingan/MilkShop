package vn.edu.hcmuaf.fit.project.controller.home;
import javax.servlet.*; 
import javax.servlet.http.*;
import javax.servlet.annotation.*;
import vn.edu.hcmuaf.fit.project.model.product.Brand;
import vn.edu.hcmuaf.fit.project.model.product.Categories;
import vn.edu.hcmuaf.fit.project.services.ProductService;
import vn.edu.hcmuaf.fit.project.model.product.Product;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "Home", value = "/trang-chu")
public class Home extends HttpServlet { 

    @Override 
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        ProductService pService = new ProductService();
        //san pham moi
        List<Product> productsNew = pService.getNewProduct();
        //flashsell
        List<Product> productBestSeller = pService.getFlashSaleProduct();
        //sua bot cho nguoi lon
        List<Product> productAdult = pService.getAdultMilkProduct();
        //danh muc loai sua
        List<Categories> categories = pService.getCategories();
        //thuong hieu
        List<Brand> brands = pService.getBrands();

        request.setAttribute("productsNew", productsNew);
        request.setAttribute("product_best_seller", productBestSeller);
        request.setAttribute("product_adult", productAdult);
        request.setAttribute("categories", categories);
        request.setAttribute("brands", brands);
        
        request.getRequestDispatcher("/JSP/homepage/home-page.jsp").forward(request, response);
    }

    @Override 
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException { 
    } 
}