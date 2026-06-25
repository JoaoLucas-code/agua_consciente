package com.aguaconsciente.repository;

import com.aguaconsciente.entity.ConteudoEducativo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConteudoEducativoRepository extends JpaRepository<ConteudoEducativo, Long> {
    Page<ConteudoEducativo> findByAtivoTrue(Pageable pageable);
    List<ConteudoEducativo> findTop3ByAtivoTrueOrderByCreatedAtDesc();
    long countByAtivoTrue();
}
