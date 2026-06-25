package com.aguaconsciente.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "dicas")
@Data
@NoArgsConstructor
public class Dica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String conteudo;

    private String imagem;

    @Enumerated(EnumType.STRING)
    private Categoria categoria = Categoria.SISTEMAS_IRRIGACAO;

    @Enumerated(EnumType.STRING)
    private IconeFontAwesome icone = IconeFontAwesome.LIGHTBULB;

    @Enumerated(EnumType.STRING)
    private CorBadge corBadge = CorBadge.PRIMARY;

    @Column(nullable = false)
    private boolean ativa = true;

    private Long curtidas = 0L;

    private Long visualizacoes = 0L;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ===== CATEGORIAS FOCADAS EM IRRIGAÇÃO =====
    public enum Categoria {
        SISTEMAS_IRRIGACAO("🚰 Sistemas de Irrigação", "fa-water", "Gotejamento, aspersão, microaspersão e outros sistemas"),
        EFICIENCIA_AGUA("💧 Eficiência de Água", "fa-droplet", "Economia e redução de desperdício"),
        HORTA_CULTIVOS("🌱 Horta e Cultivos", "fa-seedling", "Dicas para plantas, vegetais e frutas"),
        SENSORES_AUTOMACAO("📊 Sensores e Automação", "fa-chart-line", "Tecnologia inteligente de irrigação"),
        CAPTACAO_REUSO("🌧️ Captação e Reuso de Água", "fa-cloud-rain", "Coleta de água da chuva"),
        MANUTENCAO("🔧 Manutenção", "fa-wrench", "Limpeza, reparos e cuidados com sistemas"),
        CLIMA_REGIAO("🌡️ Clima e Região", "fa-thermometer", "Adaptação por clima, evapotranspiração"),
        PRATICAS_SUSTENTAVEIS("🌿 Práticas Sustentáveis", "fa-leaf", "Técnicas ecológicas e sustentáveis");

        public final String label;
        public final String iconeDefault;
        public final String descricao;

        Categoria(String label, String iconeDefault, String descricao) {
            this.label = label;
            this.iconeDefault = iconeDefault;
            this.descricao = descricao;
        }

        public String getLabel() {
            return this.label;
        }
    }

    // ===== ENUMS DE ICONES FONT AWESOME (IRRIGAÇÃO) =====
    public enum IconeFontAwesome {
        LIGHTBULB("fa-lightbulb", "💡 Ideia/Dica"),
        LIGHTBULB_ON("fa-lightbulb-on", "💡 Economia"),
        DROPLET("fa-droplet", "💧 Gota de Água"),
        WATER("fa-water", "💦 Água Fluindo"),
        SEEDLING("fa-seedling", "🌱 Plantinha"),
        LEAF("fa-leaf", "🍃 Folha/Natureza"),
        TREE("fa-tree", "🌳 Árvore"),
        FLOWER("fa-flower", "🌸 Flor"),
        CLOUD_RAIN("fa-cloud-rain", "🌧️ Chuva"),
        CHART_LINE("fa-chart-line", "📈 Gráfico"),
        WRENCH("fa-wrench", "🔧 Ferramenta"),
        HAMMER("fa-hammer", "🔨 Martelo"),
        GEARS("fa-gears", "⚙️ Engrenagens"),
        THERMOMETER("fa-thermometer", "🌡️ Termômetro"),
        INFO("fa-info", "ℹ️ Informação"),
        CHECK("fa-check", "✓ Verificado"),
        CIRCLE_CHECK("fa-circle-check", "✓ Concluído"),
        HEART("fa-heart", "❤️ Favorito"),
        STAR("fa-star", "⭐ Destaque"),
        THUMBS_UP("fa-thumbs-up", "👍 Positivo"),
        TRIANGLE_EXCLAMATION("fa-triangle-exclamation", "⚠️ Aviso");

        public final String css;
        public final String descricao;

        IconeFontAwesome(String css, String descricao) {
            this.css = css;
            this.descricao = descricao;
        }
    }

    // ===== ENUMS DE CORES PARA BADGES =====
    public enum CorBadge {
        PRIMARY("primary", "Azul"),
        SUCCESS("success", "Verde"),
        WARNING("warning", "Amarelo"),
        DANGER("danger", "Vermelho"),
        INFO("info", "Ciano"),
        SECONDARY("secondary", "Cinza"),
        LIGHT("light", "Claro"),
        DARK("dark", "Escuro");

        public final String valor;
        public final String label;

        CorBadge(String valor, String label) {
            this.valor = valor;
            this.label = label;
        }
    }

    // ===== MÉTODOS AUXILIARES =====
    public String getCategoriaLabel() {
        return categoria.getLabel();
    }

    public String getIconeCss() {
        return icone.css;
    }

    public String getCorBadgeValor() {
        return corBadge.valor;
    }
}