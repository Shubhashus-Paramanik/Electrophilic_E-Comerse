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
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.repository.UserRepository;
import com.owntech.shopping_cart.util.AppConstant;


@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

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
        UserDtls userById=userRepository.findById(user.getId()).get();

        if(!img.isEmpty()){
            userById.setProfileImage(img.getOriginalFilename());
        }
        if(!ObjectUtils.isEmpty(userById)){
            userById.setUserName(user.getUserName());
            userById.setMobileNo(user.getMobileNo());
            userById.setAddress(user.getAddress());
            userById.setCity(user.getCity());
            userById.setState(user.getState());
            userById.setPincode(user.getPincode());  
           userById= userRepository.save(userById);       

        }
        try{
            if (!img.isEmpty()) {
                File saveFile = new ClassPathResource("static/img").getFile();
                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "profile_img" + File.separator
                        + img.getOriginalFilename());
                System.out.println(path);
                Files.copy(img.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
            }
        }catch(Exception e){
            e.printStackTrace();
        }
        return userById;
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
