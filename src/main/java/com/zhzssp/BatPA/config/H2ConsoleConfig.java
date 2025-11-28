//// java
//package com.zhzssp.BatPA.config;
//
//import org.h2.server.web.WebServlet;
//import org.springframework.boot.web.servlet.ServletRegistrationBean;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class H2ConsoleConfig {
//
//    @Bean
//    public ServletRegistrationBean<WebServlet> h2ConsoleServletRegistration() {
//        ServletRegistrationBean<WebServlet> registration = new ServletRegistrationBean<>(new WebServlet(), "/h2-console/*");
//        registration.setName("H2Console");
//        // 可选：启用/禁用初始化参数，例如 webAllowOthers 等
//        // registration.addInitParameter("webAllowOthers", "true");
//        return registration;
//    }
//}
