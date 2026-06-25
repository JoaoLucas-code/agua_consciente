package com.aguaconsciente.repository;

import com.aguaconsciente.entity.Dica;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DicaRepository extends JpaRepository<Dica, Long> {
    Page<Dica> findByAtivaTrue(Pageable pageable);
    List<Dica> findTop3ByAtivaTrueOrderByCreatedAtDesc();
    long countByAtivaTrue();

    @Query("SELECT d FROM Dica d WHERE d.ativa = true AND " +
           "(LOWER(d.titulo) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
           "LOWER(d.descricao) LIKE LOWER(CONCAT('%', :q, '%')))")
    Page<Dica> searchAtivas(@Param("q") String q, Pageable pageable);

    Page<Dica> findByAtivaFalse(Pageable pageable);
}
