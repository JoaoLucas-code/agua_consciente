package com.aguaconsciente.service;

import com.aguaconsciente.entity.User;
import com.aguaconsciente.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Page<User> findAll(int page, int size) {
        return userRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Page<User> search(String q, int page, int size) {
        return userRepository.search(q, PageRequest.of(page, size));
    }

    public long countAll() {
        return userRepository.count();
    }

    public long countAtivos() {
        return userRepository.countByAtivo(true);
    }

    public long countBanidos() {
        return userRepository.countByBanido(true);
    }

    @Transactional
    public User createUser(String nome, String email, String password) {
        User user = new User();
        user.setNome(nome);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(User.Role.USER);
        user.setAtivo(true);
        return userRepository.save(user);
    }

    @Transactional
    public User createAdmin(String nome, String email, String password) {
        User user = new User();
        user.setNome(nome);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(User.Role.ADMIN);
        user.setAtivo(true);
        return userRepository.save(user);
    }

    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }

    @Transactional
    public void banirUsuario(Long id, String motivo) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        user.setBanido(true);
        user.setAtivo(false);
        user.setMotivoBanimento(motivo);
        user.setDataBanimento(LocalDateTime.now());
        userRepository.save(user);
    }

    @Transactional
    public void desbanirUsuario(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
        user.setBanido(false);
        user.setAtivo(true);
        user.setMotivoBanimento(null);
        user.setDataBanimento(null);
        userRepository.save(user);
    }

    @Transactional
    public void updateUltimoLogin(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setUltimoLogin(LocalDateTime.now());
            userRepository.save(user);
        });
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Transactional
    public void alterarSenha(User user, String novaSenha) {
        user.setPassword(passwordEncoder.encode(novaSenha));
        userRepository.save(user);
    }
}
