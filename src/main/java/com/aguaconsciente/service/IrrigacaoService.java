package com.aguaconsciente.service;

import com.aguaconsciente.entity.Irrigacao;
import com.aguaconsciente.entity.User;
import com.aguaconsciente.repository.IrrigacaoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class IrrigacaoService {
    
    private final IrrigacaoRepository irrigacaoRepository;
    
    /**
     * Cria um novo cálculo de irrigação
     */
    public Irrigacao criar(User user, Double areaM2, 
                          Irrigacao.TipoCultivo cultivo,
                          Irrigacao.SistemaIrrigacao sistema,
                          Irrigacao.ClimaRegiao clima) {
        
        Irrigacao irrigacao = Irrigacao.builder()
                .user(user)
                .areaMetrosQuadrados(areaM2)
                .tipoCultivo(cultivo)
                .sistemaIrrigacao(sistema)
                .climaRegiao(clima)
                .build();
        
        // Calcula baseado em fórmula científica
        irrigacao.calcularConsumo();
        
        return irrigacaoRepository.save(irrigacao);
    }
    
    /**
     * Atualiza um cálculo existente
     */
    public Irrigacao atualizar(Long id, Double areaM2,
                              Irrigacao.TipoCultivo cultivo,
                              Irrigacao.SistemaIrrigacao sistema,
                              Irrigacao.ClimaRegiao clima) {
        
        Irrigacao irrigacao = irrigacaoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cálculo não encontrado"));
        
        irrigacao.setAreaMetrosQuadrados(areaM2);
        irrigacao.setTipoCultivo(cultivo);
        irrigacao.setSistemaIrrigacao(sistema);
        irrigacao.setClimaRegiao(clima);
        
        irrigacao.calcularConsumo();
        
        return irrigacaoRepository.save(irrigacao);
    }
    
    /**
     * Deleta um cálculo
     */
    public void deletar(Long id) {
        irrigacaoRepository.deleteById(id);
    }
    
    /**
     * Busca cálculos do usuário com paginação
     */
    public Page<Irrigacao> findByUser(User user, Pageable pageable) {
        return irrigacaoRepository.findByUserOrderByDataCriacaoDesc(user, pageable);
    }
    
    /**
     * Busca últimos 5 cálculos do usuário
     */
    public List<Irrigacao> findRecentes(User user) {
        return irrigacaoRepository.findTop5ByUserOrderByDataCriacaoDesc(user);
    }
    
    /**
     * Compara consumo entre diferentes sistemas para o MESMO cultivo
     * Mostra quanto se economiza mudando de sistema
     */
    public Map<String, Object> compararSistemas(Double areaM2,
                                                 Irrigacao.TipoCultivo cultivo,
                                                 Irrigacao.ClimaRegiao clima) {
        
        Map<String, Object> comparacao = new LinkedHashMap<>();
        Double et0 = clima.et0;
        Double kc = cultivo.kc;
        
        // Calcula para cada sistema
        for (Irrigacao.SistemaIrrigacao sistema : Irrigacao.SistemaIrrigacao.values()) {
            Double consumoDiario = (et0 * kc * areaM2 * 10) / sistema.eficiencia;
            Double consumoMensal = consumoDiario * 30;
            
            comparacao.put(sistema.name(), Map.of(
                "sistema", sistema.descricao,
                "eficiencia", sistema.eficiencia + "%",
                "consumoDiario", Math.round(consumoDiario * 10.0) / 10.0,
                "consumoMensal", Math.round(consumoMensal * 10.0) / 10.0
            ));
        }
        
        return comparacao;
    }
    
    /**
     * Calcula economia ao migrar de um sistema para outro
     */
    public Map<String, Object> calcularEconomia(Double areaM2,
                                                 Irrigacao.TipoCultivo cultivo,
                                                 Irrigacao.ClimaRegiao clima,
                                                 Irrigacao.SistemaIrrigacao sistemaAtual,
                                                 Irrigacao.SistemaIrrigacao sistemaNovoAlvo) {
        
        Double et0 = clima.et0;
        Double kc = cultivo.kc;
        
        // Consumo atual
        Double consumoAtualDiario = (et0 * kc * areaM2 * 10) / sistemaAtual.eficiencia;
        Double consumoAtualMensal = consumoAtualDiario * 30;
        
        // Consumo novo
        Double consumoNovoDiario = (et0 * kc * areaM2 * 10) / sistemaNovoAlvo.eficiencia;
        Double consumoNovoMensal = consumoNovoDiario * 30;
        
        // Diferença
        Double diferencaDiaria = consumoAtualDiario - consumoNovoDiario;
        Double diferencaMensal = consumoAtualMensal - consumoNovoMensal;
        Double percentualEconomia = (diferencaDiaria / consumoAtualDiario) * 100;
        
        return Map.of(
            "sistemaAtual", sistemaAtual.descricao,
            "sistemaAlvo", sistemaNovoAlvo.descricao,
            "consumoAtualDiario", Math.round(consumoAtualDiario * 10.0) / 10.0,
            "consumoAtualMensal", Math.round(consumoAtualMensal * 10.0) / 10.0,
            "consumoNovoDiario", Math.round(consumoNovoDiario * 10.0) / 10.0,
            "consumoNovoMensal", Math.round(consumoNovoMensal * 10.0) / 10.0,
            "diferencaDiaria", Math.round(diferencaDiaria * 10.0) / 10.0,
            "diferencaMensal", Math.round(diferencaMensal * 10.0) / 10.0,
            "percentualEconomia", Math.round(percentualEconomia * 10.0) / 10.0 + "%"
        );
    }
    
    /**
     * Retorna estatísticas de economia do usuário
     */
    public Map<String, Object> getEstatisticas(User user) {
        List<Irrigacao> irrigacoes = irrigacaoRepository.findTop5ByUserOrderByDataCriacaoDesc(user);
        
        if (irrigacoes.isEmpty()) {
            return Map.of(
                "totalCalculos", 0L,
                "consumoMedioDiario", 0.0,
                "consumoMedioMensal", 0.0,
                "sistemaPreferido", "N/A"
            );
        }
        
        Double consumoTotalMedio = irrigacoes.stream()
                .mapToDouble(Irrigacao::getConsumoDiario)
                .average()
                .orElse(0.0);
        
        return Map.of(
            "totalCalculos", irrigacaoRepository.countByUser(user),
            "consumoMedioDiario", Math.round(consumoTotalMedio * 10.0) / 10.0,
            "consumoMedioMensal", Math.round(consumoTotalMedio * 30 * 10.0) / 10.0,
            "ultimosCalculos", irrigacoes.size()
        );
    }
}
