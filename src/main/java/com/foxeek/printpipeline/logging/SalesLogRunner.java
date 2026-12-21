package com.foxeek.printpipeline.logging;

import com.foxeek.printpipeline.client.CultsClient;
import com.foxeek.printpipeline.dto.SaleDto;
import com.foxeek.printpipeline.service.SyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class SalesLogRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SalesLogRunner.class);
    private final CultsClient client;
    private final SyncService service;

    public SalesLogRunner(CultsClient client, SyncService service) {
        this.client = client;
        this.service = service;
    }

    @Override
    public void run(String... args) throws Exception {
        long totalCents = 0;
        List<SaleDto> salesDto = client.fetchMySales();
        log.info("Found {} sales",salesDto.size());

        for (SaleDto saleDto : salesDto){
            totalCents += saleDto.income().cents();
            log.info("- {}", saleDto.income());
        }

        BigDecimal totalIncome = BigDecimal.valueOf(totalCents,2);
        log.info("Total net income {} EUR", totalIncome);

        service.syncSales();
    }
}
