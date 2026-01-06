package com.owntech.shopping_cart.repository;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.owntech.shopping_cart.model.UserDtls;

public interface UserRepository extends JpaRepository<UserDtls, Long> {
    
    public UserDtls findByEmail(String email);
    // public UserDtls findById(long id);

    public List<UserDtls> findByRole(String role);

    public UserDtls findByResetToken(String token);

    public UserDtls findByEmailVerifyToken(String token);

   
}
