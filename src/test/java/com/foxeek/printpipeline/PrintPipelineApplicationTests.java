package com.foxeek.printpipeline;

import com.foxeek.printpipeline.client.CultsClient;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test") // application-test.yml: H2 in memory instead of Postgres (D14)
class PrintPipelineApplicationTests {


    @MockitoBean
    CultsClient client;

    // Passes if the Spring context starts without errors (all beans can be created).
    @Test
    void contextLoads() {
    }
}
