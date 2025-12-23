package com.owntech.shopping_cart.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {
     @Bean
    public FilterRegistrationBean<NoCacheFilter> noCacheFilter() {

        FilterRegistrationBean<NoCacheFilter> reg =
                new FilterRegistrationBean<>();

        reg.setFilter(new NoCacheFilter());

        reg.addUrlPatterns(
            "/user/cart",
            "/user/orders",
            "/admin/orders"
        );

        reg.setOrder(1); // priority (optional but good)

        return reg;
    }
}
