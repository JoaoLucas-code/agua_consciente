package com.aguaconsciente.service;

import com.aguaconsciente.entity.ConteudoEducativo;
import com.aguaconsciente.repository.ConteudoEducativoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ConteudoEducativoService {

    private final ConteudoEducativoRepository repository;

    public List<ConteudoEducativo> findTop3() {
        return repository.findTop3ByAtivoTrueOrderByCreatedAtDesc();
    }

    public Page<ConteudoEducativo> findAll(int page, int size) {
        return repository.findByAtivoTrue(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Page<ConteudoEducativo> findAllAdmin(int page, int size) {
        return repository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Optional<ConteudoEducativo> findById(Long id) {
        return repository.findById(id);
    }

    public long countAll() {
        return repository.countByAtivoTrue();
    }

    public long countTotal() {
        return repository.count();
    }

    @Transactional
    public ConteudoEducativo save(ConteudoEducativo conteudo) {
        return repository.save(conteudo);
    }

    @Transactional
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
}
