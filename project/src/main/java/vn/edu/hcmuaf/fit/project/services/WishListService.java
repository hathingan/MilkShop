package vn.edu.hcmuaf.fit.project.services;

import vn.edu.hcmuaf.fit.project.dao.product.WishListDao;
import vn.edu.hcmuaf.fit.project.model.product.WishList;

import java.util.List;

public class WishListService {
    private WishListDao dao = new WishListDao();


   public List<WishList> getAll(int id) {
       return dao.getWishListById(id);
   }

   public boolean isInWishlist(int userId, int productId) {
       return dao.isProductInWishlist(userId, productId);
   }

   public boolean addToWishlist(int userId, int productId) {
       return dao.addToWishList(userId, productId);
   }

   public boolean removeFromWishlist(int userId, int productId) {
       return dao.removeFromWishList(userId, productId);
   }

   public int removeManyFromWishlist(int userId, List<Integer> productIds) {
       return dao.removeManyFromWishList(userId, productIds);
   }
}
