package com.owntech.shopping_cart.service.impl;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import com.owntech.shopping_cart.model.UserDtls;

public interface UserService {
    public UserDtls saveUser(UserDtls user);
    public UserDtls getUserByEmail(String email);
    public List<UserDtls> getUsers(String role);
    public Boolean updateAccountStatus(Long id, Boolean status);
    public void increaseFailedAttempts(UserDtls user);
    public void userAccountLock(UserDtls user);
    public boolean unlockWhenTimeExpired(UserDtls user);
    public void resetAttempts(Long id);
    public void updateUserResetToken(String resetToken, String email);
    public UserDtls getByResetToken(String token);
    public UserDtls updateUser(UserDtls user);
    public UserDtls updateUserProfile(UserDtls user,MultipartFile img);
        public UserDtls saveAdmin(UserDtls user);




}
