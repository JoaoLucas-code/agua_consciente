package com.aguaconsciente.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "irrigacoes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Irrigacao {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    // Dados da horta
    private Double areaMetrosQuadrados;
    
    // Enums para os dados
    @Enumerated(EnumType.STRING)
    private TipoCultivo tipoCultivo;
    
    @Enumerated(EnumType.STRING)
    private SistemaIrrigacao sistemaIrrigacao;
    
    @Enumerated(EnumType.STRING)
    private ClimaRegiao climaRegiao;
    
    // Resultados dos cálculos (em litros)
    private Double consumoDiario;
    private Double consumoSemanal;
    private Double consumoMensal;
    
    // Eficiência do sistema usado
    private Double eficienciaPercentual;
    
    // Metadados
    private LocalDateTime dataCriacao;
    private LocalDateTime dataUltimaAtualizacao;
    
    @PrePersist
    protected void onCreate() {
        dataCriacao = LocalDateTime.now();
        dataUltimaAtualizacao = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        dataUltimaAtualizacao = LocalDateTime.now();
    }
    
    // ENUMS COM DADOS CIENTÍFICOS
    
    public enum ClimaRegiao {
        FRIO(2.5, "Região Sul - Santa Catarina, RS (15-18°C)"),
        TEMPERADO(4.5, "Região Sudeste - SP, MG (18-22°C)"),
        TROPICAL(6.0, "Região Nordeste, Centro-Oeste (22-28°C)"),
        SEMIARIDO(8.0, "Caatinga - Semiárido (25-30°C)");
        
        public final Double et0;
        public final String descricao;
        
        ClimaRegiao(Double et0, String descricao) {
            this.et0 = et0;
            this.descricao = descricao;
        }
    }
    
    public enum TipoCultivo {
        // HORTALIÇAS
        ALFACE(0.7, "Alface - Folhosa ciclo curto"),
        TOMATE(0.95, "Tomate - Demandante de água"),
        MELANCIA(0.8, "Melancia - Fruto ciclo médio"),
        CENOURA(0.7, "Cenoura - Raiz"),
        ABOBORA(0.8, "Abóbora - Fruto"),
        BROCOLIS(0.78, "Brócolis - Folhosa dura"),
        REPOLHO(0.7, "Repolho - Folhosa"),
        BATATA(0.75, "Batata - Tubérculo"),
        CEBOLA(0.6, "Cebola - Bulbo"),
        PIMENTAO(0.9, "Pimentão - Fruto"),
        
        // FRUTAS
        MELAO(0.9, "Melão - Fruto ciclo médio"),
        BANANA(1.0, "Banana - Perene alta demanda"),
        LARANJA(0.8, "Laranja - Perene"),
        LIMAO(0.8, "Limão - Perene"),
        MORANGO(0.8, "Morango - Ciclo curto"),
        UVA(0.75, "Uva - Perene"),
        
        // GRÃOS
        FEIJAO(0.9, "Feijão - Ciclo 90 dias"),
        MILHO(0.9, "Milho - Ciclo 120 dias"),
        ARROZ(1.1, "Arroz - Precisa mais água"),
        SOJA(0.85, "Soja - Ciclo 120 dias"),
        
        // TEMPEROS E ERVAS
        HORTELÃ(0.8, "Hortelã - Perene"),
        COENTRO(0.7, "Coentro - Ciclo muito curto"),
        SALSA(0.7, "Salsa - Ciclo curto"),
        MANJERICAO(0.75, "Manjericão - Aromático"),
        ALECRIM(0.65, "Alecrim - Perene, pouca água");
        
        public final Double kc;  // Coeficiente da cultura
        public final String descricao;
        
        TipoCultivo(Double kc, String descricao) {
            this.kc = kc;
            this.descricao = descricao;
        }
    }
    
    public enum SistemaIrrigacao {
        GOTEJAMENTO(90.0, "Gotejamento - Água direto na raiz, mínima evaporação"),
        MICROASPERSAO(82.0, "Microaspersão - Gotas pequenas, boa cobertura"),
        ASPERSAO(70.0, "Aspersão Convencional - Simula chuva, sofre com vento"),
        SUPERFICIES(55.0, "Irrigação por Superfície - Água escoa, perdas altas"),
        MANGUEIRA(50.0, "Mangueira Manual - Controle manual, variação alta");
        
        public final Double eficiencia;
        public final String descricao;
        
        SistemaIrrigacao(Double eficiencia, String descricao) {
            this.eficiencia = eficiencia;
            this.descricao = descricao;
        }
    }
    
    /**
     * Calcula o consumo de água baseado em:
     * Consumo (L/dia) = ET₀ × Kc × Área (m²) × 10 / Eficiência (%)
     * 
     * Referência: Allen et al. 1998, Bernardo et al. 2006
     */
    public void calcularConsumo() {
        if (areaMetrosQuadrados == null || areaMetrosQuadrados <= 0) {
            throw new IllegalArgumentException("Área deve ser maior que zero");
        }
        
        Double et0 = climaRegiao.et0;
        Double kc = tipoCultivo.kc;
        Double eficiencia = sistemaIrrigacao.eficiencia;
        
        // Fórmula: ET₀ × Kc × Área × 10 / Eficiência
        this.consumoDiario = (et0 * kc * areaMetrosQuadrados * 10) / eficiencia;
        this.consumoSemanal = consumoDiario * 7;
        this.consumoMensal = consumoDiario * 30;
        this.eficienciaPercentual = eficiencia;
    }
}
