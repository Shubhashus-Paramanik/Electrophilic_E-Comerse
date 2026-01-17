package com.owntech.shopping_cart.controller;

import java.io.UnsupportedEncodingException;
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.owntech.shopping_cart.model.Cart;
import com.owntech.shopping_cart.model.Category;
import com.owntech.shopping_cart.model.Order;
import com.owntech.shopping_cart.model.OrderRequest;
import com.owntech.shopping_cart.model.Product;
import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.service.CartService;
import com.owntech.shopping_cart.service.CategoryService;
import com.owntech.shopping_cart.service.OrderService;
import com.owntech.shopping_cart.service.ProductService;
import com.owntech.shopping_cart.service.UserService;
import com.owntech.shopping_cart.storage.SupabaseStorageService;
import com.owntech.shopping_cart.util.CommonUtil;
import com.owntech.shopping_cart.util.OrderStatus;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {

  @Autowired
  private UserService userService;
  @Autowired
  private CategoryService categoryService;
  @Autowired
  private CartService cartService;
  @Autowired 
  private ProductService productService;

  @Autowired
  private OrderService orderService;
   @Autowired
    private CommonUtil commonUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired 
      private SupabaseStorageService supabaseStorageService;
  @Value("${SUPABASE_URL}")
     private String SUPABASE_URL;

    @Value("${SUPABASE_BUCKET_BANNER}")
     private String bannerBucket;
    @Value("${SUPABASE_BUCKET_CATEGORY}")
     private String categoryBucket;
     
     @Value("${SUPABASE_BUCKET_PRODUCTS}")
     private String productBucket;

      @Value("${SUPABASE_BUCKET_PROFILE}")
     private String profileBucket;

    @Value("${DEFAULT_PRODUCT_IMAGE}")
     private String defaultProductIMg;
     @Value("${DEFAULT_USER_IMAGE}")
     private String defaultUserImg;
     @Value("${LOGIN_ICON}")
     private String LoginIcon;
     @Value("${BRAND_IMAGE}")
     private String BrandImg;
     @Value("${BRAND_ICON}")
     private String BrandIcon;


    // send base url to view
    @ModelAttribute
public void addCommonUrls(Model model) {

    model.addAttribute("bannerUrl", SUPABASE_URL + "/storage/v1/object/public/" + bannerBucket + "/");
    model.addAttribute("categoryUrl", SUPABASE_URL + "/storage/v1/object/public/" + categoryBucket + "/");
    model.addAttribute("productUrl", SUPABASE_URL + "/storage/v1/object/public/" + productBucket + "/");
    model.addAttribute("profileUrl", SUPABASE_URL + "/storage/v1/object/public/" + profileBucket + "/");
    
       model.addAttribute("defaultProductIMg",defaultProductIMg);
    model.addAttribute("defaultUserImg",defaultUserImg);
    model.addAttribute("LoginIcon",LoginIcon);
    model.addAttribute("BrandImg",BrandImg);
    model.addAttribute("BrandIcon",BrandIcon);

  }

  @GetMapping("/")
  public String home() {
    return "user/home";
  }

  @ModelAttribute
  public void getUserDetails(Principal p, Model m) {
    if (p != null) {
      String email = p.getName();
      UserDtls user = userService.getUserByEmail(email);
      m.addAttribute("user", user);
      Integer countCart = cartService.getCountCart(user.getId());
      m.addAttribute("countCart", countCart);
    }
    List<Category> allActiveCategory = categoryService.getAllActiveCategory();
    m.addAttribute("categorys", allActiveCategory);

  }

  @GetMapping("/addCart")
  public String addToCart(@RequestParam("pid") Long productId, @RequestParam("uid") Long userId, HttpSession session) {
    Cart savedCart = cartService.saveCart(productId, userId);

    if (ObjectUtils.isEmpty(savedCart)) {
      session.setAttribute("errorMsg", "Product add to cart Failed !!");
    } else {
      session.setAttribute("succMsg", "Product added to cart successfully");

    }

    return "redirect:/product/" + productId;
  }

  @GetMapping("/cart")
  public String loadCartPage(Principal p, Model m) {

    UserDtls user = getLoggedInUserDetails(p);
    List<Cart> carts = cartService.getCartByUser(user.getId());
    m.addAttribute("carts", carts);
    if (carts.size() > 0) {
      Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
      m.addAttribute("totalOrderPrice", totalOrderPrice);
    }
    return "user/cart";
  }

  @GetMapping("/cartQuantityUpdate")
  public String updateCartQuantity(@RequestParam("sy") String str, @RequestParam("cid") Long cartId) {

    cartService.updateQuantity(str, cartId);
    return "redirect:/user/cart";
  }
  //i wan to implement this-> <td><a th:href="@{'/user/delete-cart-item?cid='+${cart.pid}}" class="text-danger"><i class="fa-solid fa-xmark"></i></a></td>
  @GetMapping("/delete-cart-item")
  public String deleteCartItem(@RequestParam("cid") Long cartId){
    cartService.deleteCartItem(cartId);
    return "redirect:/user/cart";
  }



  //logged in user dtls
  private UserDtls getLoggedInUserDetails(Principal p) {

    String email = p.getName();
    UserDtls userDtls = userService.getUserByEmail(email);
    return userDtls;
  }

  @GetMapping("/orders")
  public String orderPage(Principal p, Model m) {
    UserDtls user = getLoggedInUserDetails(p);
    List<Cart> carts = cartService.getCartByUser(user.getId());
    
    //  BLOCK if cart is empty
    if (carts == null || carts.isEmpty()) {
        return "redirect:/user/cart";
    }

    m.addAttribute("carts", carts);
    if (carts.size() > 0) {
      Double orderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
      //This line retrieves the grand total price of all items in the user's shopping cart by getting the last cart item's totalOrderPrice attribute.
      Double totalOrderPrice = orderPrice;
      
      if(totalOrderPrice<499){
      totalOrderPrice +=49;//shipping 
       }
      m.addAttribute("orderPrice", orderPrice);
      m.addAttribute("totalOrderPrice", totalOrderPrice);
      m.addAttribute("cartOrders","oder_cart");
    }

    return "user/order";
  }
  @GetMapping("/orders-now")
  public String orderNow(@RequestParam("pid") Long productId, Principal p, Model m) {
  
    UserDtls user = getLoggedInUserDetails(p);
    Product product= productService.getProductById(productId);
    Double orderPrice = product.getDiscountPrice();
    Double totalOrderPrice;
    if(orderPrice < 499){
     totalOrderPrice = orderPrice + 49;//shipping
   }
    else{
       totalOrderPrice=orderPrice;
    }
    Long product_stock=product.getStock();
    m.addAttribute("orderPrice", orderPrice);
    m.addAttribute("totalOrderPrice", totalOrderPrice);
    m.addAttribute("orderNow","orderNow");
    m.addAttribute("productId", productId);
    m.addAttribute("productStock",product_stock);
    return "user/order_now";
  }

   @PostMapping("/save-orderNow")
  public String saveOrderNow(@ModelAttribute OrderRequest request, Principal p, HttpSession session) throws Exception {    

    UserDtls user = getLoggedInUserDetails(p);
    try{
  orderService.saveOrderNow(user.getId(), request);
    return "redirect:/user/success";
    }
    catch(RuntimeException e){
      session.setAttribute("errorMsg",e.getMessage());
      return "redirect:/user/order_now";

    }

  }

  

  @PostMapping("/save-order")
  public String saveOrder(@ModelAttribute OrderRequest request, Principal p, HttpSession session) throws Exception {    

    UserDtls user = getLoggedInUserDetails(p);

    try{
  orderService.saveOrder(user.getId(), request);
    return "redirect:/user/success";
    }catch (RuntimeException e) {
      // ✅ Show YOUR custom message
        session.setAttribute("errorMsg", e.getMessage());

        // 🔁 Go back to cart
        return "redirect:/user/cart";
    }

  
  

  }
  
 
  @GetMapping("/success")
  public String loadSuccess() {
    return "user/success";
  }

  @GetMapping("/user-orders")
  public String myOrder(Model m, Principal p) {
    UserDtls loginUser = getLoggedInUserDetails(p);
    List<Order> orders = orderService.getOrdersByUser(loginUser.getId());

    m.addAttribute("orders", orders);
    return "user/my_orders";
  }

  @GetMapping("/update-status")
  public String updateOrderStatus(@RequestParam Long id, @RequestParam Integer st, HttpSession session) throws MessagingException {
    OrderStatus[] values = OrderStatus.values();
    String status = null;

    for (OrderStatus orderSt : values) {
      if (orderSt.getId().equals(st)) {
        status = orderSt.getName();

      }
    }
    Order updateOrder = orderService.updateOrderStatusByOrderId(orderService.getOrderById(id).getOrderId(), status);
    // TODO: Update email sending for new Order entity
    try {
      commonUtil.sendMailForProductOrder(updateOrder, status);
    } catch (UnsupportedEncodingException e) {
    
    }

    if (!ObjectUtils.isEmpty(updateOrder)) {
      session.setAttribute("succMsg", "Status update");
    } else {
      session.setAttribute("errorMsg", "Status not update");
    }

    return "redirect:/user/user-orders";
  }

@GetMapping("/profile")
  public String profile(){
    return "user/profile";
    

  }

  @PostMapping("/update-profile")
  public String updateProfile(@ModelAttribute UserDtls user,@RequestParam MultipartFile img, HttpSession session){
UserDtls userDtls= userService.updateUserProfile(user, img);
if(ObjectUtils.isEmpty(userDtls)){
   session.setAttribute("errorMsg", "Profile not updated");

}else{
 session.setAttribute("succMsg","Profile updated");
}

    return "redirect:/user/profile";
  }

  @PostMapping("/change-password")
public String changePassword(@RequestParam String newPassword, @RequestParam String currentPassword,Principal p,HttpSession session){

  UserDtls loggedInUserDtls=getLoggedInUserDetails(p);
   boolean matches= passwordEncoder.matches(currentPassword, loggedInUserDtls.getPassword());

   if (matches) {

     String encodePassword = passwordEncoder.encode(newPassword);
     loggedInUserDtls.setPassword(encodePassword);
     UserDtls updateUser= userService.updateUser(loggedInUserDtls);
     if(ObjectUtils.isEmpty(updateUser)){
       session.setAttribute("errorMsg", "Password not updated !! Error in server");
     }
     else{
      session.setAttribute("succMsg","Password updated successfully");

     }

   } else {
     session.setAttribute("errorMsg", "Current Password incorrect");
   }

  return "redirect:/user/profile";
}













}
