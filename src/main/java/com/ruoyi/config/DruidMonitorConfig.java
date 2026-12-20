package com.ruoyi.config;

import com.alibaba.druid.support.http.StatViewServlet;
import com.alibaba.druid.support.http.WebStatFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Druid 监控控制台。dynamic-datasource 接管连接池后，需手动注册
 * StatViewServlet/WebStatFilter（原 druid-spring-boot-starter 的自动装配已移除）
 */
@Configuration
@ConditionalOnProperty(name = "spring.datasource.druid.stat-view-servlet.enabled", havingValue = "true")
public class DruidMonitorConfig
{
    @Value("${spring.datasource.druid.stat-view-servlet.url-pattern:/druid/*}")
    private String urlPattern;

    @Value("${spring.datasource.druid.stat-view-servlet.login-username:}")
    private String loginUsername;

    @Value("${spring.datasource.druid.stat-view-servlet.login-password:}")
    private String loginPassword;

    @Bean
    public ServletRegistrationBean<StatViewServlet> statViewServlet()
    {
        ServletRegistrationBean<StatViewServlet> bean = new ServletRegistrationBean<>(new StatViewServlet(), urlPattern);
        bean.addInitParameter("loginUsername", loginUsername);
        bean.addInitParameter("loginPassword", loginPassword);
        return bean;
    }

    @Bean
    public FilterRegistrationBean<WebStatFilter> webStatFilter()
    {
        FilterRegistrationBean<WebStatFilter> bean = new FilterRegistrationBean<>(new WebStatFilter());
        bean.addUrlPatterns("/*");
        bean.addInitParameter("exclusions", "*.js,*.gif,*.jpg,*.png,*.css,*.ico,/druid/*");
        return bean;
    }
}
