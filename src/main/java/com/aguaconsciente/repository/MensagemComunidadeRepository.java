package com.aguaconsciente.repository;

import com.aguaconsciente.entity.MensagemComunidade;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MensagemComunidadeRepository extends JpaRepository<MensagemComunidade, Long> {
    Page<MensagemComunidade> findByAtivaTrue(Pageable pageable);
    List<MensagemComunidade> findTop50ByAtivaTrueOrderByCreatedAtAsc();
    List<MensagemComunidade> findTop5ByAtivaTrueOrderByCreatedAtDesc();
    long countByAtivaTrue();
    long countByDenunciadaTrue();
    Page<MensagemComunidade> findByDenunciadaTrue(Pageable pageable);
}
