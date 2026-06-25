package com.aguaconsciente.repository;

import com.aguaconsciente.entity.Irrigacao;
import com.aguaconsciente.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IrrigacaoRepository extends JpaRepository<Irrigacao, Long> {
    
    Page<Irrigacao> findByUserOrderByDataCriacaoDesc(User user, Pageable pageable);
    
    List<Irrigacao> findTop5ByUserOrderByDataCriacaoDesc(User user);
    
    long countByUser(User user);
}
