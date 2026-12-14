package com.foxeek.printpipeline.repository;

import com.foxeek.printpipeline.entity.Creation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CreationRepository extends JpaRepository<Creation,Long> {

    public Optional<Creation> findByCultsId(String cultsId);
}
