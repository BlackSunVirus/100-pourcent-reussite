package com.reussite.app;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "desktop.system-tray.enabled=false",
        "desktop.open-browser-on-start=false",
        "spring.datasource.url=jdbc:h2:mem:application-tests;DB_CLOSE_DELAY=-1",
        "journal.donnees-demo=false"
})
class ApplicationTests {

    @Test
    void contextLoads() {
    }

}
