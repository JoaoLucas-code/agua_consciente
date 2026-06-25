package com.aguaconsciente.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "conteudos_educativos")
@Data
@NoArgsConstructor
public class ConteudoEducativo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String conteudo;

    @Column(name = "video_url")
    private String videoUrl;

    private String imagem;

    @Column(name = "tempo_leitura")
    private Integer tempoLeitura = 5;

    @Enumerated(EnumType.STRING)
    private Nivel nivel = Nivel.BASICO;

    @Column(nullable = false)
    private boolean ativo = true;

    private Integer visualizacoes = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum Nivel {
        BASICO, INTERMEDIARIO, AVANCADO
    }

    public String getNivelLabel() {
        return switch (nivel) {
            case INTERMEDIARIO -> "Intermediário";
            case AVANCADO -> "Avançado";
            default -> "Básico";
        };
    }

    public String getNivelBadgeColor() {
        return switch (nivel) {
            case INTERMEDIARIO -> "warning";
            case AVANCADO -> "danger";
            default -> "success";
        };
    }

    public String getVideoEmbedUrl() {
        if (videoUrl == null || videoUrl.isEmpty()) return null;
        if (videoUrl.contains("youtube.com/watch?v=")) {
            String id = videoUrl.split("v=")[1].split("&")[0];
            return "https://www.youtube.com/embed/" + id;
        }
        if (videoUrl.contains("youtu.be/")) {
            String id = videoUrl.split("youtu.be/")[1].split("\\?")[0];
            return "https://www.youtube.com/embed/" + id;
        }
        return videoUrl;
    }
}
