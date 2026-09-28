package itmo.is.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.bind.annotation.RestController;

@Configuration
@ComponentScan(
        basePackages = "itmo.is",
        excludeFilters = @ComponentScan.Filter(type = FilterType.ANNOTATION,
                classes = {RestController.class, WebConfig.class})
)
@Import(PersistenceConfig.class)
public class RootConfig implements WebMvcConfigurer {

}
