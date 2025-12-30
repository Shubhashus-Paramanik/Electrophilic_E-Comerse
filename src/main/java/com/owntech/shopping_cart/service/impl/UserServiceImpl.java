package com.owntech.shopping_cart.service.impl;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MultipartFile;

import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.repository.UserRepository;
import com.owntech.shopping_cart.storage.SupabaseStorageService;
import com.owntech.shopping_cart.util.AppConstant;


@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;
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
}

    @Override
    public UserDtls saveUser(UserDtls user) {
        user.setRole("ROLE_USER");
        user.setIsEnable(true);
        user.setAccountNonLocked(true);
        user.setFailedAttempt(0);
        String encodePassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodePassword);
       UserDtls userDtls= userRepository.save(user);
       return userDtls;
    }

    @Override
    public UserDtls getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public List<UserDtls> getUsers(String role) {
        return userRepository.findByRole(role);
    }

    @Override
    public Boolean updateAccountStatus(Long id, Boolean status) {
        Optional<UserDtls> finByUser= userRepository.findById(id);

        if(finByUser.isPresent()){
            UserDtls user= finByUser.get();
            user.setIsEnable(status);
            userRepository.save(user);
            return true;
    }
        return false;
}

    @Override
    public void increaseFailedAttempts(UserDtls user) {
        int newFailAttempts = user.getFailedAttempt() + 1;
        user.setFailedAttempt(newFailAttempts);
        userRepository.save(user);
    }

    @Override
    public void userAccountLock(UserDtls user) {
       user.setAccountNonLocked(false);
         user.setLockTime(new Date());
        userRepository.save(user);
    }

    @Override
    public boolean unlockWhenTimeExpired(UserDtls user) {
        Long lockTime = user.getLockTime().getTime();
        long UnLockTime= lockTime + AppConstant.unlock_duration_time;
        long currentTime= System.currentTimeMillis();
        if (UnLockTime < currentTime) {
            user.setAccountNonLocked(true);
            user.setLockTime(null);
            user.setFailedAttempt(0);
            userRepository.save(user);
            return true;
        }
        return false;
    }

    @Override
    public void resetAttempts(Long id) {
     
    }

    @Override
    public void updateUserResetToken(String resetToken, String email) {
     UserDtls findByEmail= userRepository.findByEmail(email);
     findByEmail.setResetToken(resetToken);
     userRepository.save(findByEmail);
    }

    @Override
    public UserDtls getByResetToken(String token) {
        return userRepository.findByResetToken(token);
    }
    @Override
    public UserDtls updateUser(UserDtls user) {
        return userRepository.save(user);
    }

    @Override
    public UserDtls updateUserProfile(UserDtls user, MultipartFile img) {
        // UserDtls userById=userRepository.findById(user.getId()).get();

        // if(!img.isEmpty()){
        //     userById.setProfileImage(img.getOriginalFilename());
        // }
        // if(!ObjectUtils.isEmpty(userById)){
        //     userById.setUserName(user.getUserName());
        //     userById.setMobileNo(user.getMobileNo());
        //     userById.setAddress(user.getAddress());
        //     userById.setCity(user.getCity());
        //     userById.setState(user.getState());
        //     userById.setPincode(user.getPincode());  
        //    userById= userRepository.save(userById);       

        // }
        // try{
        //     if (!img.isEmpty()) {
        //         File saveFile = new ClassPathResource("static/img").getFile();
        //         Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator
        //                 + img.getOriginalFilename());
        //         System.out.println(path);
        //         Files.copy(img.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
        //     }
        // }catch(Exception e){
        //     e.printStackTrace();
        // }
        UserDtls dbUser = userRepository.findById(user.getId()).orElseThrow();

    // Update normal user details
    dbUser.setUserName(user.getUserName());
    dbUser.setMobileNo(user.getMobileNo());
    dbUser.setAddress(user.getAddress());
    dbUser.setCity(user.getCity());
    dbUser.setState(user.getState());
    dbUser.setPincode(user.getPincode());

    // 🟢 Upload to Supabase inside service
    if (img != null && !img.isEmpty()) {
        try {
        //  delete the old profile image from the storage
            if (dbUser.getProfileImage() != null && img != null && !img.isEmpty()) {
          supabaseStorageService.deleteFile(dbUser.getProfileImage(), "profile-img");
             }
             
            String imageUrl = supabaseStorageService.uploadFile(img,profileBucket);
            dbUser.setProfileImage(imageUrl); // store final URL in DB
        } catch (Exception e) {
            throw new RuntimeException("Supabase upload failed: " + e.getMessage());
        }
    }

        return userRepository.save(dbUser);
    }

    @Override
    public UserDtls saveAdmin(UserDtls user) {
         user.setRole("ROLE_ADMIN");
        user.setIsEnable(true);
        user.setAccountNonLocked(true);
        user.setFailedAttempt(0);
        String encodePassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodePassword);
       UserDtls userDtls= userRepository.save(user);
       return userDtls;
    }
    
    
}
