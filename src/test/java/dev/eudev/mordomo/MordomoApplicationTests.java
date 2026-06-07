package dev.eudev.mordomo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "mordomo.open-browser=false")
class MordomoApplicationTests {

    @Test
    void contextLoads() {
    }
}
