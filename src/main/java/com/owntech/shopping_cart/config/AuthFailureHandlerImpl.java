package com.owntech.shopping_cart.config;

import java.io.IOException;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.repository.UserRepository;
import com.owntech.shopping_cart.service.impl.UserService;
import com.owntech.shopping_cart.util.AppConstant;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Component
public class AuthFailureHandlerImpl extends  SimpleUrlAuthenticationFailureHandler{
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserService userService;
    

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException exception)throws IOException, ServletException {
               String email= request.getParameter("username");
               UserDtls userDtls= userRepository.findByEmail(email);
    if(userDtls !=null){
               if(userDtls.getIsEnable()){

                if(userDtls.getAccountNonLocked()){

                    if(userDtls.getFailedAttempt()<=AppConstant.ATTEMPT_LIMIT){
                        userService.increaseFailedAttempts(userDtls);
                    }
                    else{
                        userService.userAccountLock(userDtls);
                        exception=new LockedException("Your account is locked due to 5 failed attempts");
                         
                    }


                }
                else{
                    if(userService.unlockWhenTimeExpired(userDtls)){
                        exception=new LockedException("Your account is unlocked. Please try to login again");
                    }
                    else{
                        exception=new LockedException("Your account is Locked !! It will be unlocked after 1 hour"); 
                    }
                }


               }else{
                exception=new LockedException("Your account is inactive");
               }
            }else{
                exception=new LockedException("Email & Password is invalid");
            }

                super.setDefaultFailureUrl("/signin?error");
               super.onAuthenticationFailure(request, response, exception);

                
        
    }
}
