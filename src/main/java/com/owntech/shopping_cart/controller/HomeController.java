package com.owntech.shopping_cart.controller;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import com.owntech.shopping_cart.model.Banner;
import com.owntech.shopping_cart.model.Category;
import com.owntech.shopping_cart.model.Product;
import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.service.BannerService;
import com.owntech.shopping_cart.service.CartService;
import com.owntech.shopping_cart.service.CategoryService;
import com.owntech.shopping_cart.service.ProductService;
import com.owntech.shopping_cart.service.UserService;
import com.owntech.shopping_cart.storage.SupabaseStorageService;
import com.owntech.shopping_cart.util.CommonUtil;

import io.micrometer.common.util.StringUtils;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    @Autowired
    private CategoryService categoryService;
    @Autowired
    private ProductService productService;
    @Autowired
    private UserService userService;
    @Autowired
    private BannerService bannerService;

    @Autowired
    private CommonUtil commonUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private CartService cartService;
    @Autowired 
    private SupabaseStorageService supabaseStorageService;
    @Autowired
    private com.owntech.shopping_cart.repository.UserRepository userRepository;
      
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

     @Value("${EICON}")
     private String EICON;

     @Value("${base-url}")
private String appBaseUrl;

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
    model.addAttribute("EICON",EICON);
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

    @GetMapping("/")
    public String home(Model m) {
      List<Banner> activeBanners = bannerService.getAllActiveBanners();
      
      List<Category> allActiveCategory = categoryService.getAllActiveCategory().stream()
      .toList();
     List<Product> allActiveProducts= productService.getAllActiveProducts("").stream()
     .sorted((p1,p2)->p2.getId().compareTo(p1.getId()))
     .limit(12).toList();
// here we write for latest product shows  
     
     // Get trending products (most ordered)
     List<Product> trendingProducts = productService.getTrendingProducts();

      m.addAttribute("banners", activeBanners);
      m.addAttribute("category",allActiveCategory);
      m.addAttribute("products", allActiveProducts);
      m.addAttribute("trendingProducts", trendingProducts);


        return "index2";
    }

    // AJAX endpoint to fetch trending products with offset (for Load More)
    @GetMapping("/api/trending-products")
    @ResponseBody
    public ResponseEntity<List<Product>> getTrendingProductsLoadMore(
            @RequestParam(name = "limit", defaultValue = "10") Integer limit,
            @RequestParam(name = "offset", defaultValue = "0") Integer offset) {
        List<Product> trendingProducts = productService.getTrendingProductsWithOffset(limit, offset);
        return ResponseEntity.ok(trendingProducts);
    }

    @GetMapping("/signin")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/products")
    public String products(Model m, @RequestParam(value = "category", defaultValue = "") String category, 
    @RequestParam(name = "pageNo", defaultValue = "0") Integer pageNo,
    @RequestParam(name = "pageSize",defaultValue = "15") Integer pageSize,
    @RequestParam(defaultValue = "") String ch,
    @RequestParam(name = "minPrice", required = false) Double minPrice,
    @RequestParam(name = "maxPrice", required = false) Double maxPrice) {

        List<Category> categories = categoryService.getAllActiveCategory();
        m.addAttribute("categories", categories);
        m.addAttribute("paramValue", category);

        // Page container
        Page<Product> page = null;

        // If price range provided, use price-range pagination
        if (minPrice != null && maxPrice != null) {
            page = productService.getProductsByPriceRangePagination(pageNo, pageSize, category, minPrice, maxPrice);
        } else if (StringUtils.isEmpty(ch)){
            page = productService.getAllActiveProductPagination(pageNo, pageSize, category);
        } else {
            page = productService.searchActiveProductPagination(pageNo, pageSize, category, ch);
        }

        List<Product> products = page.getContent();
        m.addAttribute("products", products);
        m.addAttribute("productsSize", products.size());

        // expose pagination and filter values back to view
        m.addAttribute("pageNo", page.getNumber());
        m.addAttribute("pageSize", pageSize);
        m.addAttribute("totalElements", page.getTotalElements());
        m.addAttribute("totalPages", page.getTotalPages());
        m.addAttribute("isFirst", page.isFirst());
        m.addAttribute("isLast", page.isLast());
        m.addAttribute("minPrice", minPrice);
        m.addAttribute("maxPrice", maxPrice);
        m.addAttribute("chParam", ch);

        return "product";
    }

    @GetMapping("/product/{id}")
    public String product(@PathVariable Long id, Model m) {
        Product productByid = productService.getProductById(id);
        m.addAttribute("product", productByid);
        
        // Fetch related products from the same category
        if (productByid != null) {
            List<Product> relatedProducts = productService.getAllActiveProducts(productByid.getCategory())
                .stream()
                .filter(p -> !p.getId().equals(id)) // Exclude current product
                .limit(6)
                .toList();
            m.addAttribute("relatedProducts", relatedProducts);
        }
        
        return "view_product";
    }

//     @PostMapping("/saveUser")
//     public String saveUser(@ModelAttribute UserDtls user, @RequestParam("file") MultipartFile file, Model m,
//             HttpSession session) throws IOException {
//                  // 🔹 Check if user already exists by email
//   UserDtls existingUser = userService.getUserByEmail(user.getEmail());
//     if (existingUser != null) {
//         session.setAttribute("errorMsg", "Email already registered! Please login or use another email.");
//         return "redirect:/register";
//     }
//         String imageName = file.isEmpty() ? "default.jpg" : file.getOriginalFilename();
//         user.setProfileImage(imageName);
//         UserDtls savedUser = userService.saveUser(user);
//         if (!ObjectUtils.isEmpty(savedUser)) {
//             if (!file.isEmpty()) {
//                 File saveFile = new ClassPathResource("static/img").getFile();
//                 Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator
//                         + file.getOriginalFilename());
//                 System.out.println(path);
//                 Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
//             }
//             session.setAttribute("succMsg", "Registration Successful!!");
//         } else {
//             session.setAttribute("errorMsg", "Something went wrong!!");
//         }
//         return "redirect:/register";
//     }

@PostMapping("/saveUser")
public String saveUser(@ModelAttribute UserDtls user,
                       @RequestParam("file") MultipartFile file, HttpServletRequest request,
                       HttpSession session) throws Exception {

    // check if email exists
    if (userService.getUserByEmail(user.getEmail()) != null) {
        session.setAttribute("errorMsg", "Email already registered! Please login.");
        return "redirect:/register";
    }

    // Set default image if no file selected
    String imageUrl =defaultUserImg;

    // Upload to supabase if file present
    if (!file.isEmpty()) {
        imageUrl = supabaseStorageService.uploadFile(file, "profile-img"); // ✔ uploads to bucket
    }

    user.setProfileImage(imageUrl);

    // 🔐 Generate email token
    String verifyToken = UUID.randomUUID().toString();
    user.setEmailVerifyToken(verifyToken);

    // 🎁 Generate coupon
    String coupon = "WELCOME" + (1000 + new Random().nextInt(9000));
    user.setWelcomeCoupon(coupon);

    UserDtls savedUser = userService.saveUser(user);


    // if (savedUser != null) {
    //     // 📧 Send welcome email
    //     try {
    //         commonUtil.sendWelcomeMail(savedUser);
    //          session.setAttribute("succMsg", "Registration Successful!");
    //     } catch (Exception e) {
    //         // e.printStackTrace(); // mail failure should NOT stop registration
    //         session.setAttribute("errorMsg", "Registration failed!");
    //         return "redirect:/register";
    //     }
    // }
    // else{
    //     session.setAttribute("errorMsg", "Registration failed!");
    //     return "redirect:/register";
    // }
    
    if (savedUser != null) {

        String verifyUrl =
                CommonUtil.generateUrl(request)
                + "/verify-email?token=" + verifyToken;

        commonUtil.sendVerificationMail(savedUser, verifyUrl);

        session.setAttribute("succMsg",
                "Registration successful! Please verify your email.");
    }

    return "login";
}


@GetMapping("/verify-email")
public String verifyEmail(@RequestParam String token, Model model) {

    UserDtls user = userRepository.findByEmailVerifyToken(token);

    if (user == null) {
        model.addAttribute("msg", "Invalid or expired verification link.");
        return "message";
    }

    user.setEmailVerified(true);
    user.setIsEnable(true);
    user.setEmailVerifyToken(null);

    userRepository.save(user);

    model.addAttribute("msg", "Email verified successfully! You can login now.");
    return "message";
}


    @GetMapping("/forgot-password")
    public String showForgotPassword() {

        return "forgot_password";

    }

    // @PostMapping("/forgot-password")
    // public String processForgotPassword(@RequestParam String email, HttpSession session, Model m, HttpServletRequest request) throws UnsupportedEncodingException, MessagingException {
    //     UserDtls userEmail = userService.getUserByEmail(email);

    //     if (ObjectUtils.isEmpty(userEmail)) {
    //         session.setAttribute("errorMsg", "invalid email");
    //     } else {

    //        String resetToken= UUID.randomUUID().toString();
    //         userService.updateUserResetToken(resetToken,email);

            
    //         String url = appBaseUrl + "/reset-password?token="+resetToken;

    //         Boolean sendMail = commonUtil.sendMail(url,email);

    //         if (sendMail) {
    //             session.setAttribute("succMsg", "check your email...password Reset link sent");
    //         }
    //         else{
    //             session.setAttribute("errorMsg", "Something went wrong on serverv ! Email not send");
    //         }
    //     }

    //     return "redirect:/forgot-password";

    // }
    @PostMapping("/forgot-password")
public String processForgotPassword(
        @RequestParam String email,
        HttpSession session,
        HttpServletRequest request) {

    UserDtls userEmail = userService.getUserByEmail(email);

    if (userEmail == null) {
        session.setAttribute("errorMsg", "Invalid email");
        return "redirect:/forgot-password";
    }

    try {
        String resetToken = UUID.randomUUID().toString();
        userService.updateUserResetToken(resetToken, email);

        String url = appBaseUrl + "/reset-password?token=" + resetToken;

        commonUtil.sendMail(url, email);

        session.setAttribute("succMsg",
                "Check your email. Password reset link sent.");
    } catch (Exception e) {
        e.printStackTrace(); // VERY IMPORTANT for Render logs
        session.setAttribute("errorMsg",
                "Unable to send email. Please try again later.");
    }

    return "redirect:/forgot-password";
}


//     @PostMapping("/forgot-password")
// public String processForgotPassword(
//         @RequestParam String email,
//         HttpSession session,
//         HttpServletRequest request) {
//     try {
//         UserDtls userEmail = userService.getUserByEmail(email);
//         if (ObjectUtils.isEmpty(userEmail)) {
//             session.setAttribute("errorMsg", "Invalid email address");
//             return "redirect:/forgot-password";
//         }
//         String resetToken = UUID.randomUUID().toString();
//         userService.updateUserResetToken(resetToken, email);
//         String url = appBaseUrl + "/reset-password?token=" + resetToken;
//         boolean sendMail = commonUtil.sendMail(url, email);
//         if (sendMail) {
//             session.setAttribute("succMsg",
//                     "Password reset link sent to your email.");
//         } else {
//             session.setAttribute("errorMsg",
//                     "Mail service failed. Try again later.");
//         }
//     } catch (Exception e) {
//         // 🔥 THIS IS WHY YOU NEVER SAW THE ERROR
//         e.printStackTrace();
//         session.setAttribute("errorMsg",
//                 "Something went wrong while sending email.");
//     }
//     return "redirect:/forgot-password";
// }


    @GetMapping("/reset-password")
    public String showResetPassword(@RequestParam String token, HttpSession session, Model m) {
        UserDtls userByResetToken = userService.getByResetToken(token);
        if (userByResetToken==null) {
            m.addAttribute("msg", "Your link is invalid or expired !!");
            return "message";
        }
        m.addAttribute("token", token);
        return "reset_password";
    }

        @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String token,@RequestParam String password ,@RequestParam String cpassword,HttpSession session, Model m) {

        UserDtls userByResetToken = userService.getByResetToken(token);
       
        if (userByResetToken==null) {
            m.addAttribute("errorMsg", "Your link is invalid or expired !!");
            return "message";
        }
        if (!password.equals(cpassword)) {
        m.addAttribute("errorMsg", "Passwords do not match");
         m.addAttribute("token", token); // ⭐ KEEP TOKEN
        return "reset_password";
    }

        else{
            userByResetToken.setPassword(passwordEncoder.encode(password));
            userByResetToken.setResetToken(null);
            userService.updateUser(userByResetToken);
            //session.setAttribute("succMsg", "Password change successfully");
            m.addAttribute("msg", "Password change successfully");
            return "message";
        }
    }

    @GetMapping("/search")
    public String searchProduct(@RequestParam String ch,Model m){
        List<Product> searchProduct=productService.searchProduct(ch);
        m.addAttribute("products", searchProduct);
        List<Category> categories = categoryService.getAllActiveCategory();
        m.addAttribute("categories", categories);
        m.addAttribute("paramValue", ""); // optional, helps with highlighting
        
        return "product";
    }


@GetMapping("/privacy-policy") public String privacy(){ return "privacy-policy"; }
@GetMapping("/terms-conditions") public String terms(){ return "terms-and-conditions"; }
@GetMapping("/refund-policy") public String refund(){ return "refund-policy"; }
@GetMapping("/shipping-policy") public String shipping(){ return "shipping-policy"; }
@GetMapping("/cancellation-policy") public String cancel(){ return "cancellation-policy"; }
@GetMapping("/contact") public String contact(){ return "contact"; }

}