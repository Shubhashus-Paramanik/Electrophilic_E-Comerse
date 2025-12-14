package com.owntech.shopping_cart.util;

import java.io.UnsupportedEncodingException;
import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.owntech.shopping_cart.model.ProductOrder;
import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.service.impl.UserService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;


@Component
public class CommonUtil {

    @Autowired
    private JavaMailSender mailSender;
    @Autowired
    private UserService userService;

    public Boolean sendMail(String url, String recipientEmail) throws UnsupportedEncodingException, MessagingException{
         
        MimeMessage mimeMessage= mailSender.createMimeMessage();
        MimeMessageHelper helper=new MimeMessageHelper(mimeMessage);

        helper.setFrom("paramanikcse2023@gmail.com","Own Tech");
        helper.setTo(recipientEmail);

        String content="<p>Hello,</p>"
                + "<p>You have requested to reset your password.</p>"
                + "<p>Click the link below to change your password:</p>"
                + "<p><a href=\"" + url + "\">Change my password</a></p>"
                + "<br>"
                + "<p>Ignore this email if you do remember your password, "
                + "or you have not made the request.</p>";

        helper.setSubject("Password Reset");
        helper.setText(content, true);

        mailSender.send(mimeMessage);

        return true;
    }

    public static String generateUrl(HttpServletRequest request) {


     String siteurl=  request.getRequestURL().toString();
      
     return    siteurl.replace(request.getServletPath(), "");
     
        
    }

    String msg=null;

    public Boolean sendMailForProductOrder(ProductOrder order,String status) throws MessagingException, UnsupportedEncodingException{

        msg="<p>Hello [[name]]</p>"+
            "<P>Thank your order <b>[[orderStatus]]</b></p>" + 
            "<p><b>Product Details : </b></p>"+
            "<p>Name : [[productName]]</p>"+
            "<p>Category : [[category]]</p>"+
            "<p>Quantity : [[quantity]]</p>"+
            "<p>Price : [[price]]</p>"+
            "<p>Payment : [[paymentType]]</p>";

        MimeMessage mimeMessage1= mailSender.createMimeMessage();
        MimeMessageHelper helper=new MimeMessageHelper(mimeMessage1);

        helper.setFrom("paramanikcse2023@gmail.com","Own Tech");
        helper.setTo(order.getOrderAddress().getEmail());
        
        msg = msg.replace("[[name]]", order.getOrderAddress().getFirstName());
        msg = msg.replace("[[orderStatus]]", status);
        msg = msg.replace("[[productName]]", order.getProduct().getTitle());
        msg = msg.replace("[[category]]", order.getProduct().getCategory());
        msg = msg.replace("[[quantity]]", order.getQuentity().toString());
        msg = msg.replace("[[price]]", order.getPrice().toString());
        msg = msg.replace("[[paymentType]]", order.getPaymentType());

       
        helper.setSubject("Product Order Status");
        helper.setText(msg, true);

        mailSender.send(mimeMessage1);

        return true;
    }

    public UserDtls getLoggedInUserDetails(Principal p) {

    String email = p.getName();
    UserDtls userDtls = userService.getUserByEmail(email);
    return userDtls;
  }

}