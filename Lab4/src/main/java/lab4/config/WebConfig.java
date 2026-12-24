package lab4.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;

@Configuration
@EnableWebMvc
@ComponentScan("lab4")
public class WebConfig implements WebMvcConfigurer {

    @Bean
    public SpringResourceTemplateResolver templateResolver() {
        SpringResourceTemplateResolver tmpres = new SpringResourceTemplateResolver();
        tmpres.setPrefix("/WEB-INF/templates/");
        tmpres.setSuffix(".html");
        tmpres.setTemplateMode("HTML");
        tmpres.setCharacterEncoding("UTF-8");
        tmpres.setCacheable(false);
        return tmpres;
    }


    @Bean
    public SpringTemplateEngine templateEngine(SpringResourceTemplateResolver resolver) {
        SpringTemplateEngine sprtmpen = new SpringTemplateEngine();
        sprtmpen.setTemplateResolver(resolver);
        return sprtmpen;
        }

    @Bean
    public ThymeleafViewResolver viewResolver(SpringTemplateEngine engine) {
        ThymeleafViewResolver thmviewres = new ThymeleafViewResolver();
        thmviewres.setTemplateEngine(engine);
        thmviewres.setCharacterEncoding("UTF-8");
        return thmviewres;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/css/**").addResourceLocations("/css/");
        registry.addResourceHandler("/js/**").addResourceLocations("/js/");
    }
}
