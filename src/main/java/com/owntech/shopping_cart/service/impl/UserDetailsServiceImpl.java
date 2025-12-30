package com.owntech.shopping_cart.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.owntech.shopping_cart.config.CustomUser;
import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.repository.UserRepository;


@Service
public class UserDetailsServiceImpl implements UserDetailsService{


    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

      UserDtls user=  userRepository.findByEmail(username);
      if(user==null){
        throw new UsernameNotFoundException("User not found");
      }
        else{
            return new CustomUser(user);
        }
        
        
    }
    
}
