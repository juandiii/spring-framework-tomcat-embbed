package xyz.juandiii.config;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

public class CustomWebApplicationInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(ConfigurableApplicationContext ctx) {
        String activeProfile = System.getProperty("spring.profiles.active");
        if (activeProfile == null) {
            activeProfile = "dev";
        }

        ctx.getEnvironment()
                .setDefaultProfiles(activeProfile);
        ctx.getEnvironment()
                .setActiveProfiles(activeProfile);
    }
}
