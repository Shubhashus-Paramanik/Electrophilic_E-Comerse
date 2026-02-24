package com.owntech.shopping_cart.controller;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

import java.security.Principal;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.owntech.shopping_cart.model.Category;
import com.owntech.shopping_cart.model.Order;
import com.owntech.shopping_cart.model.Product;
import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.service.CartService;
import com.owntech.shopping_cart.service.CategoryService;
import com.owntech.shopping_cart.service.OrderService;
import com.owntech.shopping_cart.service.ProductService;
import com.owntech.shopping_cart.service.UserService;
import com.owntech.shopping_cart.storage.S3StorageService;
import com.owntech.shopping_cart.util.CommonUtil;
import com.owntech.shopping_cart.util.OrderStatus;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.PostMapping;





@Controller
@RequestMapping("/admin")
public class AdminController {

  @Autowired
  private ProductService productService;
@Autowired
private CategoryService categoryService;

  @Autowired
       private UserService userService;
  @Autowired
     private CartService cartService;
  @Autowired
     private OrderService orderService;
  @Autowired
     private CommonUtil commonUtil;
  @Autowired 
      private PasswordEncoder passwordEncoder;
    @Autowired 
            private S3StorageService s3StorageService;

        @Value("${AWS_S3_BUCKET_NAME}")
        private String awsS3BucketName;

        @Value("${AWS_REGION}")
        private String awsRegion;

        @Value("${FOLDER_PRODUCTS}")
        private String productFolder;

        @Value("${FOLDER_CATEGORY}")
        private String categoryFolder;

        @Value("${FOLDER_BANNER}")
        private String bannerFolder;

        @Value("${FOLDER_PROFILE}")
        private String profileFolder;

        @Value("${FOLDER_LOGIN}")
        private String loginFolder;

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

    String base = "https://" + awsS3BucketName + ".s3." + awsRegion + ".amazonaws.com/";
 

    model.addAttribute("defaultProductIMg",defaultProductIMg);
    model.addAttribute("defaultUserImg",defaultUserImg);
    model.addAttribute("LoginIcon",LoginIcon);
    model.addAttribute("BrandImg",BrandImg);
    model.addAttribute("BrandIcon",BrandIcon);
}
   

 @ModelAttribute
    public void getUserDetails(Principal p, Model m){
        if(p!=null){
            String email=p.getName();
            UserDtls user= userService.getUserByEmail(email);
            m.addAttribute("user", user);
            Integer countCart = cartService.getCountCart(user.getId());
           m.addAttribute("countCart", countCart);
        }
        List<Category> allActiveCategory= categoryService.getAllActiveCategory();
   m.addAttribute("categorys", allActiveCategory);
   

    }

    @GetMapping("/")
    public String index(){
        return "admin/index";
    }
      
      @GetMapping("/category")
    public String category(Model m,@RequestParam(name ="pageNo",defaultValue = "0") Integer pageNo,
                      @RequestParam(name="pageSize",defaultValue = "10")Integer pageSize){
      //m.addAttribute("categorys",categoryService.getAllCategories());
     Page<Category> page= categoryService.getAllCategoryPagination(pageNo, pageSize);
     List<Category> categorys =page.getContent();
        m.addAttribute("categorys", categorys);

        m.addAttribute("pageNo", page.getNumber());
        m.addAttribute("pageSize", pageSize);
        m.addAttribute("totalElements", page.getTotalElements());
        m.addAttribute("totalPages", page.getTotalPages());
        m.addAttribute("isFirst", page.isFirst());
        m.addAttribute("isLast", page.isLast()); 
        return "admin/category";
    }

    @GetMapping("/loadAddProduct")
    public String loadAddProduct(Model m){
      List<Category> categories=categoryService.getAllCategories();
      m.addAttribute("categories", categories);
        return "admin/add_product";
    }


    @PostMapping("/saveCategory")
public String saveCategory(@ModelAttribute Category category, 
                           @RequestParam("file") MultipartFile file,
                           HttpSession session) throws IOException {

    String imageName = file != null && !file.isEmpty() 
                        ? file.getOriginalFilename() 
                        : defaultProductIMg;
    
    category.setImageName(imageName);

    //✔ 1. Check category already exist
    Boolean existCategory = categoryService.existCategory(category.getName());
    if (existCategory) {
        session.setAttribute("errorMsg", "Category Name already exists");
        return "redirect:/admin/category";
    }

    //✔ 2. Save Category
    Category savedCategory = categoryService.saveCategory(category);

    if (ObjectUtils.isEmpty(savedCategory)) {
        session.setAttribute("errorMsg", "Not saved! Internal server error");
        return "redirect:/admin/category";
    }

    //✔ 3. Upload to S3 (only this part changed)
    if (!file.isEmpty()) {
        try {
            String uploadedUrl = s3StorageService.uploadFile(file, "category");
            savedCategory.setImageName(uploadedUrl); // store real URL
            categoryService.updateCategory(savedCategory);
        } catch (Exception e) {
            session.setAttribute("errorMsg", "Image upload failed: " + e.getMessage());
            return "redirect:/admin/category";
        }
    }

    //✔ 4. Success message
    session.setAttribute("succMsg", "Category Saved Successfully");
    return "redirect:/admin/category";
}



@GetMapping("/deleteCategory/{id}")
public String deleteCategory(@PathVariable Long id, HttpSession session) {

    Category cat = categoryService.getCategoryById(id);
    if (cat == null) {
        session.setAttribute("errorMsg", "Category not found");
        return "redirect:/admin/category";
    }

    try {
        // Delete from S3 only if not default image
        if (cat.getImageName() != null && !cat.getImageName().equals(defaultProductIMg)) {
            s3StorageService.deleteFile(cat.getImageName(), "category");
        }

        categoryService.deleteCategory(id);
        session.setAttribute("succMsg", "Category deleted successfully!");

    } catch (Exception e) {
        session.setAttribute("errorMsg", "Error deleting category: " + e.getMessage());
    }

    return "redirect:/admin/category";
}



@GetMapping("/loadEditCategory/{id}")
public String loadEditCategory(@PathVariable("id") Long id, Model model) {
    Category cat = categoryService.getCategoryById(id);
    model.addAttribute("category", cat);
    return "admin/edit_category";
}

@PostMapping("/updateCategory")
public String updateCategory(@ModelAttribute Category category,
                             @RequestParam("file") MultipartFile file,
                             HttpSession session) throws IOException {

    // 1️⃣ Get Existing Data
    Category oldCat = categoryService.getCategoryById(category.getId());
    if (oldCat == null) {
        session.setAttribute("errorMsg", "Category not found!");
        return "redirect:/admin/category";
    }

    try {
        // 2️⃣ Update Basic Fields
        oldCat.setName(category.getName());
        oldCat.setIsActive(category.getIsActive());

        // 3️⃣ If new image selected → upload to S3
        if (!file.isEmpty()) {

            // 🗑 Delete old image from bucket (if not default)
            if (oldCat.getImageName() != null && !oldCat.getImageName().equals(defaultProductIMg)) {
                    s3StorageService.deleteFile(oldCat.getImageName(), "category");
            }

            // 📤 Upload new file to S3
            String uploadedUrl = s3StorageService.uploadFile(file, "category");
            oldCat.setImageName(uploadedUrl); // save full URL
        }

        // 4️⃣ Save category update
        categoryService.updateCategory(oldCat);

        session.setAttribute("succMsg", "Category updated successfully!");

    } catch (Exception e) {
        session.setAttribute("errorMsg", "Update failed: " + e.getMessage());
    }

    return "redirect:/admin/loadEditCategory/" + category.getId();
}


    @PostMapping("/saveProduct")
    public String saveProduct(@ModelAttribute Product product, 
    @RequestParam("file") MultipartFile file,
    @RequestParam(value="file2", required=false) MultipartFile file2,
    @RequestParam(value="file3", required=false) MultipartFile file3,
    @RequestParam(value="file4", required=false) MultipartFile file4,
    HttpSession session) throws IOException{

     // Require at least one image (main image)
     if (file == null || file.isEmpty()) {
       session.setAttribute("errorMsg", "Please upload at least the main product image.");
       return "redirect:/admin/loadAddProduct";
     }

     // Validate all uploaded files
     String[] validTypes = {"image/jpeg", "image/png", "image/jpg"};
     long maxSize = 2 * 1024 * 1024; // 2MB
     
    

     MultipartFile[] files = {file, file2, file3, file4};
    for (int i = 0; i < files.length; i++) {
        if (files[i] != null && !files[i].isEmpty()) {
            boolean typeOk = Arrays.asList(validTypes).contains(files[i].getContentType());
            if (!typeOk) {
                session.setAttribute("errorMsg", "Invalid file type in image " + (i + 1) + ". Only JPEG/PNG allowed.");
                return "redirect:/admin/loadAddProduct";
            }
            if (files[i].getSize() > maxSize) {
                session.setAttribute("errorMsg", "File size exceeds 2MB for image " + (i + 1));
                return "redirect:/admin/loadAddProduct";
            }
        }
    }

    // 3️⃣ Upload to S3
    try {
        // Upload main
        String img1Url = s3StorageService.uploadFile(file, productFolder);
        product.setImageName(img1Url);

        // Upload optional images
        if (file2 != null && !file2.isEmpty())
            product.setImage2(s3StorageService.uploadFile(file2, productFolder));

        if (file3 != null && !file3.isEmpty())
            product.setImage3(s3StorageService.uploadFile(file3, productFolder));

        if (file4 != null && !file4.isEmpty())
            product.setImage4(s3StorageService.uploadFile(file4, productFolder));

    } catch (Exception e) {
        session.setAttribute("errorMsg", "Image upload failed: " + e.getMessage());
        return "redirect:/admin/loadAddProduct";
    }
     
     product.setDiscount(0.0);
     product.setDiscountPrice(product.getPrice());
     product.setDescription(product.getDescription());
     product.setSpecification(product.getSpecification());
     product.setWarranty(product.getWarranty());


   
   
      Product saved = productService.saveProduct(product);

    if (saved != null) {
        session.setAttribute("succMsg", "Product added successfully!");
    } else {
        session.setAttribute("errorMsg", "Something went wrong on server!");
    }

     return "redirect:/admin/loadAddProduct";
    }

    @GetMapping("/products")
    public String  loadViewProduct(Model m,
      // @RequestParam(defaultValue = "") String ch,
          @RequestParam(name ="pageNo",defaultValue = "0") Integer pageNo,
          @RequestParam(name="pageSize",defaultValue = "10")Integer pageSize){
       
                                    
    Page<Product> page= productService.getAllProductsPagination(pageNo, pageSize);
      m.addAttribute("products",page.getContent());

        m.addAttribute("pageNo", page.getNumber());
        m.addAttribute("pageSize", pageSize);
        m.addAttribute("totalElements", page.getTotalElements());
        m.addAttribute("totalPages", page.getTotalPages());
        m.addAttribute("isFirst", page.isFirst());
        m.addAttribute("isLast", page.isLast()); 

      return "admin/products";
    }
//find by product id,status,product title
    @GetMapping("/search-product")
public String searchProduct(@RequestParam String productId, Model m, HttpSession session,
          @RequestParam(name ="pageNo",defaultValue = "0") Integer pageNo,
          @RequestParam(name="pageSize",defaultValue = "10")Integer pageSize) {

            //Check input is not empty
    if (productId != null && productId.trim().length() > 0) {
      // Try finding by Product ID first
        try {
            Long prodId = Long.parseLong(productId.trim());
            Product product = productService.getProductById(prodId);

            // If product found, return immediately
            if (!ObjectUtils.isEmpty(product)) {
                m.addAttribute("products", List.of(product));
                m.addAttribute("pageNo", 0);
                m.addAttribute("pageSize", 1);
                m.addAttribute("totalElements", 1);
                m.addAttribute("totalPages", 1);
                m.addAttribute("isFirst", true);
                m.addAttribute("isLast", true);
                return "admin/products";
            }
            
//If input is not a number → NumberFormatException
        } catch (NumberFormatException e) {
            // Ignore, as input is not a valid Long
        }
        
//show search by title or category
        Page<Product> page = productService.searchProductPagination(pageNo, pageSize, productId.trim());
        if (page.hasContent()) {
            m.addAttribute("products", page.getContent());
            m.addAttribute("pageNo", page.getNumber());
            m.addAttribute("pageSize", pageSize);
            m.addAttribute("totalElements", page.getTotalElements());
            m.addAttribute("totalPages", page.getTotalPages());
            m.addAttribute("isFirst", page.isFirst());
            m.addAttribute("isLast", page.isLast());
            return "admin/products";
        }
        // If nothing found
        session.setAttribute("errorMsg", "No product found for: " + productId);
        m.addAttribute("products", null);
          m.addAttribute("pageNo", 0);
          m.addAttribute("pageSize", 0);
          m.addAttribute("totalElements", 0);
          m.addAttribute("totalPages", 0);
          m.addAttribute("isFirst", true);
          m.addAttribute("isLast", true);
          

        return "admin/products";
    }
    // Default: show all products
    Page<Product> page = productService.getAllProductsPagination(pageNo, pageSize);
    m.addAttribute("products", page.getContent());
    m.addAttribute("pageNo", page.getNumber());
    m.addAttribute("pageSize", pageSize);
    m.addAttribute("totalElements", page.getTotalElements());
    m.addAttribute("totalPages", page.getTotalPages());
    m.addAttribute("isFirst", page.isFirst());
    m.addAttribute("isLast", page.isLast());
    return "admin/products";
}
   

@GetMapping("/deleteProduct/{id}")
public String deleteProduct(@PathVariable Long id, HttpSession session) {

    // 📌 Fetch product before deletion (to get image URLs)
    Product product = productService.getProductById(id);

    if (product == null) {
        session.setAttribute("errorMsg", "Product not found!");
        return "redirect:/admin/products";
    }

    // 📌 Delete product from DB
    Boolean deleted = productService.deleteProduct(id);

    if (deleted) {
        try {
            // ---------------------------
            // ☁️ Delete Images from S3
            // ---------------------------
            // String bucket = "product-img";

            if (product.getImageName() != null && !product.getImageName().isEmpty())
                s3StorageService.deleteFile(product.getImageName(), productFolder);

            if (product.getImage2() != null && !product.getImage2().isEmpty())
                s3StorageService.deleteFile(product.getImage2(), productFolder);

            if (product.getImage3() != null && !product.getImage3().isEmpty())
                s3StorageService.deleteFile(product.getImage3(), productFolder);

            if (product.getImage4() != null && !product.getImage4().isEmpty())
                s3StorageService.deleteFile(product.getImage4(), productFolder);

            // ---------------------------
            session.setAttribute("succMsg", "Product deleted successfully!");
        } catch (Exception e) {
            session.setAttribute("errorMsg", "Deleted from DB but image deletion failed: " + e.getMessage());
        }
    } else {
        session.setAttribute("errorMsg", "Something went wrong! Product not deleted.");
    }

    return "redirect:/admin/products";
}

    @GetMapping("/editProduct/{id}")
    public String  editProduct(@PathVariable Long id, Model m){
      m.addAttribute("product",productService.getProductById(id));
      m.addAttribute("category",categoryService.getAllCategories());
      return "admin/edit_product";
    }


@PostMapping("/updateProduct")
public String updateProduct(@ModelAttribute Product product,
                            @RequestParam("file") MultipartFile file,
                            @RequestParam(value="file2", required=false) MultipartFile file2,
                            @RequestParam(value="file3", required=false) MultipartFile file3,
                            @RequestParam(value="file4", required=false) MultipartFile file4,
                            HttpSession session) throws IOException {

    Product oldProduct = productService.getProductById(product.getId());
    if (oldProduct == null) {
        session.setAttribute("errorMsg", "Product not found!");
        return "redirect:/admin/products";
    }

    // ✏️ Update fields
    Double discount = product.getPrice() * (product.getDiscount() / 100.0);
    oldProduct.setTitle(product.getTitle());
    oldProduct.setDescription(product.getDescription());
    oldProduct.setSpecification(product.getSpecification());
    oldProduct.setWarranty(product.getWarranty());
    oldProduct.setPrice(product.getPrice());
    oldProduct.setStock(product.getStock());
    oldProduct.setCategory(product.getCategory());
    oldProduct.setIsActive(product.getIsActive());
    oldProduct.setDiscount(product.getDiscount());
    oldProduct.setDiscountPrice(product.getPrice() - discount);

    // ❗ Discount validation
    if (product.getDiscount() < 0 || product.getDiscount() > 100) {
        session.setAttribute("errorMsg", "Invalid discount! Must be between 0% - 100%");
        return "redirect:/admin/editProduct/" + product.getId();
    }

    // ------------------------------
    // 📌 Image Validation
    // ------------------------------
    String[] validTypes = {"image/jpeg", "image/png", "image/jpg"};
    long maxSize = 2 * 1024 * 1024; // 2MB
    MultipartFile[] files = {file, file2, file3, file4};

    for (int i = 0; i < files.length; i++) {
        if (files[i] != null && !files[i].isEmpty()) {
            if (!Arrays.asList(validTypes).contains(files[i].getContentType())) {
                session.setAttribute("errorMsg", "Invalid type in image " + (i+1));
                return "redirect:/admin/editProduct/" + product.getId();
            }
            if (files[i].getSize() > maxSize) {
                session.setAttribute("errorMsg", "Image " + (i+1) + " exceeds 2MB size limit");
                return "redirect:/admin/editProduct/" + product.getId();
            }
        }
    }

    // ------------------------------
    // ☁️ Upload / Replace Images in S3
    // ------------------------------
    try {
        // MAIN IMAGE
        if (file != null && !file.isEmpty()) {
            if (oldProduct.getImageName() != null)
                s3StorageService.deleteFile(oldProduct.getImageName(), productFolder);

            String newUrl = s3StorageService.uploadFile(file, productFolder);
            oldProduct.setImageName(newUrl);
        }

        // SECONDARY IMAGES
        if (file2 != null && !file2.isEmpty()) {
            s3StorageService.deleteFile(oldProduct.getImage2(), productFolder);
            oldProduct.setImage2(s3StorageService.uploadFile(file2, productFolder));
        }

        if (file3 != null && !file3.isEmpty()) {
            s3StorageService.deleteFile(oldProduct.getImage3(), productFolder);
            oldProduct.setImage3(s3StorageService.uploadFile(file3, productFolder));
        }

        if (file4 != null && !file4.isEmpty()) {
            s3StorageService.deleteFile(oldProduct.getImage4(), productFolder);
            oldProduct.setImage4(s3StorageService.uploadFile(file4, productFolder));
        }

    } catch (Exception e) {
        session.setAttribute("errorMsg", "Image upload failed: " + e.getMessage());
        return "redirect:/admin/editProduct/" + product.getId();
    }

    // ------------------------------
    // 💾 Save Updated Product
    // ------------------------------
    productService.saveProduct(oldProduct);
    session.setAttribute("succMsg", "Product updated successfully!");

    return "redirect:/admin/editProduct/" + product.getId();
}



    @GetMapping("/users")
    public String getAllUsers(Model m,@RequestParam Integer type){
      List<UserDtls> users= null;
      if(type==1){
        users= userService.getUsers("ROLE_USER");
      }
      else{
       users= userService.getUsers("ROLE_ADMIN");

      }
m.addAttribute("userType",type);
m.addAttribute("users", users);
      return "admin/users";
    }

    @GetMapping("/updateUserAccountStatus")
    public String updateUserAccountStatus(@RequestParam Boolean status, @RequestParam Long id, @RequestParam Integer type, HttpSession session){
    Boolean f= userService.updateAccountStatus(id,status);
if(f){
  session.setAttribute("succMsg", "Account status updated");
}else{
  session.setAttribute("errorMsg", "Something went wrong");
}
        return "redirect:/admin/users?type="+type;
    }


    @GetMapping("/orders")
public String getAllOrders(
        Model m,
        @RequestParam(name = "status", required = false) String status,
        @RequestParam(name = "pageNo", defaultValue = "0") Integer pageNo,
        @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {

    Page<Order> page;

    if (status != null && !status.isBlank()) {
        // FILTER BY STATUS
        page = orderService.getOrdersByStatusPagination(status, pageNo, pageSize);
        m.addAttribute("currentStatus", status);
    } else {
        // ALL ORDERS
        page = orderService.getAllOrdersPaginationNew(pageNo, pageSize);
        // new add
        m.addAttribute("currentStatus", null);
    }

    m.addAttribute("orders", page.getContent());
    m.addAttribute("srch", false);

    m.addAttribute("pageNo", page.getNumber());
    m.addAttribute("pageSize", pageSize);
    m.addAttribute("totalElements", page.getTotalElements());
    m.addAttribute("totalPages", page.getTotalPages());
    m.addAttribute("isFirst", page.isFirst());
    m.addAttribute("isLast", page.isLast());

    return "admin/orders";
}


      @PostMapping("/update-order-status")
  public String updateOrderStatus(@RequestParam Long id, @RequestParam Integer st, HttpSession session) throws UnsupportedEncodingException, MessagingException {
    OrderStatus[] values = OrderStatus.values();
    String status = null;

    for (OrderStatus orderSt : values) {
      if (orderSt.getId().equals(st)) {
        status = orderSt.getName();

      }
    }
    Order updateOrder = orderService.updateOrderStatusByOrderId(orderService.getOrderById(id).getOrderId(), status);

    // TODO: Update email sending for new Order entity
    commonUtil.sendMailForProductOrder(updateOrder, status);

    if ( !ObjectUtils.isEmpty(updateOrder)) {
      session.setAttribute("succMsg", "Status update");
    } else {
      session.setAttribute("errorMsg", "Status not update");
    }

    return "redirect:/admin/orders";
  }
     @GetMapping("/search-order")
public String searchOrder(@RequestParam String orderId, Model m, HttpSession session,
          @RequestParam(name ="pageNo",defaultValue = "0") Integer pageNo,
          @RequestParam(name="pageSize",defaultValue = "10")Integer pageSize) {

    if (orderId != null && orderId.trim().length() > 0) {

        // 1️⃣ Try finding by Order ID string (UUID)
        Order order = orderService.getOrderByOrderId(orderId.trim());
        if (!ObjectUtils.isEmpty(order)) {
            m.addAttribute("orderDtls", order);
            m.addAttribute("srch", true);
            return "admin/orders";
        }

        // 2️⃣ Try finding by database ID (Long)
        try {
            order = orderService.getOrderById(Long.parseLong(orderId.trim()));

            if (!ObjectUtils.isEmpty(order)) {
                m.addAttribute("orderDtls", order);
                m.addAttribute("srch", true);
                return "admin/orders";
            }
        } catch (NumberFormatException e) {
            // Not a valid database ID number, continue to other searches
        }

    // 3️⃣ If not found by Order ID, try by Status (with abbreviations)
        String searchTerm = orderId.trim().toLowerCase();
        List<Order> ordersByStatus = orderService.getAllOrdersNew().stream()
            .filter(o -> {
                String status = o.getStatus().toLowerCase();
                // Check for exact match or abbreviations
                return status.contains(searchTerm) ||
                       (searchTerm.equals("cancel") && status.contains("cancelled")) ||
                       (searchTerm.equals("in") && status.contains("in progress")) ||
                       (searchTerm.equals("progress") && status.contains("in progress")) ||
                       (searchTerm.equals("order") && status.contains("order received")) ||
                       (searchTerm.equals("received") && status.contains("order received")) ||
                       (searchTerm.equals("packed") && status.contains("product packed")) ||
                       (searchTerm.equals("delivery") && status.contains("out for delivery")) ||
                       (searchTerm.equals("delivered") && status.contains("delivered")) ||
                       (searchTerm.equals("success") && status.contains("success"));
            })
            .toList();
        if (!ordersByStatus.isEmpty()) {
            m.addAttribute("orders", ordersByStatus);
            m.addAttribute("srch", false);
            m.addAttribute("pageNo", 0);
            m.addAttribute("pageSize", ordersByStatus.size());
            m.addAttribute("totalElements", ordersByStatus.size());
            m.addAttribute("totalPages", 1);
            m.addAttribute("isFirst", true);
            m.addAttribute("isLast", true);
            return "admin/orders";
        }

        // 4️⃣ If not found by status, try by Product Name
        List<Order> ordersByProductName = orderService.getAllOrdersNew().stream()
            .filter(o -> o.getOrderItems().stream()
                .anyMatch(oi -> oi.getProduct().getTitle().toLowerCase().contains(searchTerm)))
            .toList();
        if (!ordersByProductName.isEmpty()) {
            m.addAttribute("orders", ordersByProductName);
            m.addAttribute("srch", false);
            m.addAttribute("pageNo", 0);
            m.addAttribute("pageSize", ordersByProductName.size());
            m.addAttribute("totalElements", ordersByProductName.size());
            m.addAttribute("totalPages", 1);
            m.addAttribute("isFirst", true);
            m.addAttribute("isLast", true);
            return "admin/orders";
        }

        // 5️⃣ If not found by product name, try by Product ID
        try {
            Long productId = Long.parseLong(orderId.trim());
            List<Order> ordersByProductId = orderService.getAllOrdersNew().stream()
                .filter(o -> o.getOrderItems().stream().anyMatch(oi -> oi.getProduct().getId().equals(productId)))
                .toList();
            if (!ordersByProductId.isEmpty()) {
                m.addAttribute("orders", ordersByProductId);
                m.addAttribute("srch", false);
                m.addAttribute("pageNo", 0);
                m.addAttribute("pageSize", ordersByProductId.size());
                m.addAttribute("totalElements", ordersByProductId.size());
                m.addAttribute("totalPages", 1);
                m.addAttribute("isFirst", true);
                m.addAttribute("isLast", true);
                return "admin/orders";
            }
        } catch (NumberFormatException e) {
            // Ignore, as input is not a valid Long
        }
      

        // 6️⃣ If nothing found
        session.setAttribute("errorMsg", "No order found for: " + orderId);
        m.addAttribute("orderDtls", null);
        m.addAttribute("srch", true);
        return "admin/orders";
    }

    // Default: show all orders
    Page<Order> page = orderService.getAllOrdersPaginationNew(pageNo,pageSize);
    m.addAttribute("orders", page);
    m.addAttribute("srch", false);

    m.addAttribute("pageNo", page.getNumber());
    m.addAttribute("pageSize", pageSize);
    m.addAttribute("totalElements", page.getTotalElements());
    m.addAttribute("totalPages", page.getTotalPages());
    m.addAttribute("isFirst", page.isFirst());
    m.addAttribute("isLast", page.isLast()); 



    return "admin/orders";
}


@GetMapping("/add-admin")
public String loadAdminAdd(){

  return "admin/add_admin";
}

@PostMapping("/save-admin")
    public String saveAdmin(@ModelAttribute UserDtls user, @RequestParam("file") MultipartFile file, Model m,
            HttpSession session) throws Exception {

                 // 🔹 Check if user already exists by email

    if (userService.getUserByEmail(user.getEmail()) != null) {
        session.setAttribute("errorMsg", "Email already registered! Please login or use another email.");
        return "admin/add_admin";
    }

       // Set default image if no file selected
    String imageUrl = defaultUserImg;
      

        // Upload to S3 if file present
    if (!file.isEmpty()) {
        imageUrl = s3StorageService.uploadFile(file, profileFolder); // ✔ uploads to bucket
    }

    user.setProfileImage(imageUrl);

    UserDtls savedUser = userService.saveAdmin(user);

    if (savedUser != null) {
        session.setAttribute("succMsg", "Add admin Successful!!");
    } else {
        session.setAttribute("errorMsg", "Something went wrong!!");
    }
    
        return "redirect:/admin/add-admin";
    }

    @PostMapping("/update-profile")
  public String updateProfile(@ModelAttribute UserDtls user,@RequestParam MultipartFile img, HttpSession session){
UserDtls userDtls= userService.updateUserProfile(user, img);
if(ObjectUtils.isEmpty(userDtls)){
   session.setAttribute("errorMsg", "Profile not updated");

}else{
 session.setAttribute("succMsg","Profile updated");
}

    return "redirect:/admin/profile";
  }

@GetMapping("/profile")
  public String profile(){
    return "admin/profile";
  }

  @PostMapping("/change-password")
public String changePassword(@RequestParam String newPassword, @RequestParam String currentPassword,Principal p,HttpSession session){

  UserDtls loggedInUserDtls=commonUtil.getLoggedInUserDetails(p);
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

  return "redirect:/admin/profile";
}



}