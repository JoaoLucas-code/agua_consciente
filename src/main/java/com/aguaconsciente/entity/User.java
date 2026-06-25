package com.aguaconsciente.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(nullable = false)
    private boolean banido = false;

    @Column(name = "motivo_banimento")
    private String motivoBanimento;

    @Column(name = "data_banimento")
    private LocalDateTime dataBanimento;

    @Column(name = "pontos_economia")
    private Integer pontosEconomia = 0;

    @Column(name = "meta_consumo_diario")
    private Double metaConsumoDiario = 150.0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "ultimo_login")
    private LocalDateTime ultimoLogin;

    public enum Role {
        USER, ADMIN, MODERADOR
    }

    public String getInitials() {
        if (nome == null || nome.isEmpty()) return "?";
        String[] parts = nome.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, 1).toUpperCase();
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    public String getNomeAbreviado() {
        if (nome == null) return "";
        String[] parts = nome.trim().split("\\s+");
        if (parts.length <= 1) return nome;
        return parts[0] + " " + parts[parts.length - 1];
    }
}
