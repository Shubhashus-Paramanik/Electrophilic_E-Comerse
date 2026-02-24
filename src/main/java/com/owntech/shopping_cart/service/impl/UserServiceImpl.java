package com.owntech.shopping_cart.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MultipartFile;

import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.repository.UserRepository;
import com.owntech.shopping_cart.service.UserService;
import com.owntech.shopping_cart.storage.S3StorageService;
import com.owntech.shopping_cart.util.AppConstant;


@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired 
     private S3StorageService s3StorageService;

    @Value("${AWS_S3_BUCKET_NAME}")
    private String awsS3BucketName;

    @Value("${AWS_REGION}")
    private String awsRegion;

    @Value("${FOLDER_BANNER:banner}")
     private String bannerBucket;
    @Value("${FOLDER_CATEGORY:category}")
     private String categoryBucket;
     
     @Value("${FOLDER_PRODUCTS:products}")
     private String productBucket;

      @Value("${FOLDER_PROFILE:profile-img}")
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

    String base = "https://" + awsS3BucketName + ".s3." + awsRegion + ".amazonaws.com/";
    model.addAttribute("bannerUrl", base + bannerBucket + "/");
    model.addAttribute("categoryUrl", base + categoryBucket + "/");
    model.addAttribute("productUrl", base + productBucket + "/");
    model.addAttribute("profileUrl", base + profileBucket + "/");
}

    @Override
    public UserDtls saveUser(UserDtls user) {
        user.setRole("ROLE_USER");
        user.setIsEnable(false);
        user.setEmailVerified(false);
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
        long UnLockTime= lockTime + AppConstant.UNLOCK_DURATION_TIME;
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

    // 🟢 Upload to S3 inside service
    if (img != null && !img.isEmpty()) {
        try {
        //  delete the old profile image from the storage
                        if (dbUser.getProfileImage() != null && img != null && !img.isEmpty()) {
                    s3StorageService.deleteFile(dbUser.getProfileImage(), "profile-img");
                         }
             
                        String imageUrl = s3StorageService.uploadFile(img,profileBucket);
            dbUser.setProfileImage(imageUrl); // store final URL in DB
        } catch (Exception e) {
            throw new RuntimeException("S3 upload failed: " + e.getMessage());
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
