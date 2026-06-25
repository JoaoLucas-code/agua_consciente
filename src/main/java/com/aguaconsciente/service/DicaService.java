package com.aguaconsciente.service;

import com.aguaconsciente.entity.Dica;
import com.aguaconsciente.repository.DicaRepository;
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
public class DicaService {

    private final DicaRepository dicaRepository;

    public List<Dica> findTop3() {
        return dicaRepository.findTop3ByAtivaTrueOrderByCreatedAtDesc();
    }

    public Page<Dica> findAll(int page, int size) {
        return dicaRepository.findByAtivaTrue(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Page<Dica> findAllAdmin(int page, int size) {
        return dicaRepository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Page<Dica> search(String q, int page, int size) {
        return dicaRepository.searchAtivas(q, PageRequest.of(page, size));
    }

    public Optional<Dica> findById(Long id) {
        return dicaRepository.findById(id);
    }

    public long countAll() {
        return dicaRepository.countByAtivaTrue();
    }

    public long countTotal() {
        return dicaRepository.count();
    }

    @Transactional
    public Dica save(Dica dica) {
        return dicaRepository.save(dica);
    }

    @Transactional
    public void deleteById(Long id) {
        dicaRepository.deleteById(id);
    }

    @Transactional
    public void toggleAtiva(Long id) {
        dicaRepository.findById(id).ifPresent(d -> {
            d.setAtiva(!d.isAtiva());
            dicaRepository.save(d);
        });
    }
}
