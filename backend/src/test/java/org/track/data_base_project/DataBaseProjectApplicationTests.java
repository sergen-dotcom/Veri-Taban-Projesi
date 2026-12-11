package org.track.data_base_project;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "jwt.secret=test-icin-en-az-32-karakterlik-sahte-anahtar") // gerçek anahtar .env'de, testte yok
class DataBaseProjectApplicationTests {

    @Test
    void contextLoads() {
    }

}
