package com.reussite.app;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DesktopApplication {

    public static void main(String[] args) {
        // OBLIGATOIRE : désactiver le mode headless pour autoriser SystemTray et Desktop.browse()
        new SpringApplicationBuilder(DesktopApplication.class)
                .headless(false)
                .run(args);
    }

}
