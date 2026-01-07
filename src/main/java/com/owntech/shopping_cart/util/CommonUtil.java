package com.owntech.shopping_cart.util;

import java.io.UnsupportedEncodingException;
import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import com.owntech.shopping_cart.model.ProductOrder;
import com.owntech.shopping_cart.model.UserDtls;
import com.owntech.shopping_cart.service.UserService;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpServletRequest;


@Component
public class CommonUtil {

    @Autowired
    private JavaMailSender mailSender;
    @Autowired
    private UserService userService;
    @Value("${base-url}")
    private String appBaseUrl;


public Boolean sendWelcomeMail(UserDtls user)
        throws MessagingException, UnsupportedEncodingException {

    String subject = "Welcome to Electrophilic 🎉";

    String content = """
        <h2>Welcome to Electrophilic!</h2>
        <p>Hello <b>%s</b>,</p>
        <p>Thank you for creating an account with <b>Electrophilic</b>.</p>
        <p>Your account has been successfully created.</p>

        <hr>

        <p><b>Account Details:</b></p>
        <p>Email: %s</p>

        <hr>

        <p>You can now log in and start shopping with us.</p>

        <p>Happy Shopping! 🛒</p>

        <br>
        <p>Regards,<br>
        <b>Team Electrophilic</b></p>
        """.formatted(user.getUserName(), user.getEmail());

    sendHtmlMail(user.getEmail(), subject, content);
    return true;
}

public Boolean sendVerificationMail(UserDtls user, String verifyUrl)
        throws MessagingException, UnsupportedEncodingException {

    String subject = "Verify your Electrophilic Account ✅";

    String content = """
        <div style="font-family:Arial;padding:20px;">
            <h2 style="color:#ff9800;">Welcome to Electrophilic 🎉</h2>

            <p>Hello <b>%s</b>,</p>

            <p>Thank you for creating your account.</p>

            <p><b>Your Welcome Coupon:</b>
               <span style="color:green;">%s</span></p>

            <p>Please verify your email to activate your account:</p>

            <a href="%s"
               style="
               display:inline-block;
               padding:12px 20px;
               background:#ff9800;
               color:white;
               text-decoration:none;
               border-radius:5px;
               ">
               Verify Email
            </a>

            <hr>

            <p>If you didn’t create this account, ignore this email.</p>

            <p>Happy Shopping 🛒<br>
               <b>Team Electrophilic</b></p>
        </div>
        """.formatted(
            user.getUserName(),
            user.getWelcomeCoupon(),
            verifyUrl
        );

    sendHtmlMail(user.getEmail(), subject, content);
    return true;
}



    public Boolean sendMail(String url, String recipientEmail) throws UnsupportedEncodingException, MessagingException{
         
        MimeMessage mimeMessage= mailSender.createMimeMessage();
        MimeMessageHelper helper=new MimeMessageHelper(mimeMessage);

        helper.setFrom("paramanikcse2023@gmail.com","Electrophilic");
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

//     public Boolean sendMail(String url, String recipientEmail) {
//     try {
//         System.out.println("📧 Sending reset mail to: " + recipientEmail);
//         MimeMessage mimeMessage = mailSender.createMimeMessage();
//         MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
//         helper.setFrom("paramanikcse2023@gmail.com", "Electrophilic");
//         helper.setTo(recipientEmail);
//         helper.setSubject("Password Reset");
//         String content = """
//                 <p>Hello,</p>
//                 <p>You requested to reset your password.</p>
//                 <p>
//                   <a href="%s">Click here to reset password</a>
//                 </p>
//                 <p>If you did not request this, ignore this email.</p>
//                 """.formatted(url);
//         helper.setText(content, true);
//         mailSender.send(mimeMessage);
//         System.out.println("✅ Mail sent successfully");
//         return true;
//     } catch (Exception e) {
//         System.out.println("❌ Mail sending failed");
//         e.printStackTrace(); // 🔥 YOU WILL SEE THIS IN RENDER
//         return false;
//     }
// }


    public static String generateUrl(HttpServletRequest request) {


     String siteurl=  request.getRequestURL().toString();
      
     return    siteurl.replace(request.getServletPath(), "");
     
        
    }

    // String msg=null;
    // public Boolean sendMailForProductOrder(ProductOrder order,String status) throws MessagingException, UnsupportedEncodingException{
    //    String msg="<p>Hello [[name]]</p>"+
    //         "<P>Thank your order <b>[[orderStatus]]</b></p>" + 
    //         "<p><b>Product Details : </b></p>"+
    //         "<p>Name : [[productName]]</p>"+
    //         "<p>Quantity : [[quantity]]</p>"+
    //         "<p>Price : [[price]]</p>"+
    //         "<p>Price : [[price]]</p>"+
    //         "<p>Payment : [[paymentType]]</p>";
    //     MimeMessage mimeMessage1= mailSender.createMimeMessage();
    //     MimeMessageHelper helper=new MimeMessageHelper(mimeMessage1);
    //     helper.setFrom("paramanikcse2023@gmail.com","Own Tech");
    //     helper.setTo(order.getOrderAddress().getEmail());
    //     msg = msg.replace("[[name]]", order.getOrderAddress().getFirstName());
    //     msg = msg.replace("[[orderStatus]]", status);
    //     msg = msg.replace("[[productName]]", order.getProduct().getTitle());
    //     msg = msg.replace("[[quantity]]", order.getQuentity().toString());
    //     msg = msg.replace("[[price]]", order.getPrice().toString());
    //     msg = msg.replace("[[paymentType]]", order.getPaymentType());
    //     helper.setSubject("Product Order Status");
    //     helper.setText(msg, true);
    //     mailSender.send(mimeMessage1);
    //     return true;
    // }

public Boolean sendMailForProductOrder(
        ProductOrder order,
        String status
) throws MessagingException, UnsupportedEncodingException {

    StringBuilder msg = new StringBuilder();

    double itemTotal = order.getPrice() * order.getQuentity();

    msg.append("<h3>Hello ")
       .append(order.getOrderAddress().getFirstName())
       .append("</h3>");

    msg.append("<p>Your order has been <b>")
       .append(status)
       .append("</b>.</p>");

    msg.append("<hr>");

    msg.append("<p><b>Product Details</b></p>")
       .append("<p>")
       .append("<b>Name:</b> ").append(order.getProduct().getTitle()).append("<br>")
       .append("<b>Quantity:</b> ").append(order.getQuentity()).append("<br>")
       .append("<b>Unit Price:</b> ₹").append(order.getPrice()).append("<br>")
       .append("<b>Item Total:</b> ₹").append(itemTotal).append("<br>")
       .append("<b>Payment Method:</b> ").append(order.getPaymentType())
       .append("</p>");

    msg.append("<hr>")
       .append("<p>Thank you for shopping with <b>Electrophilic</b> 🙏</p>");

    // Send email
    sendHtmlMail(
        order.getOrderAddress().getEmail(),
        "Order Confirmation - Electrophilic",
        msg.toString()
    );

    return true;
}


    public void sendCombinedOrderMail(UserDtls user, List<ProductOrder> orders ) throws MessagingException, UnsupportedEncodingException {

    StringBuilder msg = new StringBuilder();
    msg.append("<h3>Hello ").append(user.getUserName()).append("</h3>");
    msg.append("<p>Your order has been placed successfully.</p>");

    double total = 0;

    for (ProductOrder o : orders) {
        
        double itemTotal = o.getPrice() * o.getQuentity();

        msg.append("<hr>")
           .append("<p><b>")
           .append(o.getProduct().getTitle())
           .append("</b><br>")
           .append("Qty: ").append(o.getQuentity()).append("<br>")
           .append("Price: ₹").append(o.getPrice())
           .append("<b> | Item Total: ₹").append(itemTotal).append("</b>")
           .append("</p>");

        total += o.getPrice() * o.getQuentity();
    }

    msg.append("<hr>")
       .append("<p><b>Delivery:</b> ₹49</p>")
       .append("<p><b>Total:</b> ₹").append(total + 49).append("</p>");

    sendHtmlMail(user.getEmail(), "Order Confirmation", msg.toString());
}

public void sendHtmlMail(String to, String subject, String htmlContent)
        throws MessagingException, UnsupportedEncodingException {

    MimeMessage message = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message, true);

    helper.setFrom("paramanikcse2023@gmail.com", "Electrophilic");
    helper.setTo(to);
    helper.setSubject(subject);
    helper.setText(htmlContent, true); // true = HTML

    mailSender.send(message);
}



    public UserDtls getLoggedInUserDetails(Principal p) {

    String email = p.getName();
    UserDtls userDtls = userService.getUserByEmail(email);
    return userDtls;
  }

}