package com.foxeek.printpipeline.repository;


import com.foxeek.printpipeline.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface SaleRepository extends JpaRepository<Sale,Long> {
    @Query("select s.cultsSaleId from Sale s")
    List<String> findAllCultsSaleIds();
}
