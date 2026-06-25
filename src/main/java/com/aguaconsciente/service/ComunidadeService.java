package com.aguaconsciente.service;

import com.aguaconsciente.entity.MensagemComunidade;
import com.aguaconsciente.entity.User;
import com.aguaconsciente.repository.MensagemComunidadeRepository;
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
public class ComunidadeService {

    private final MensagemComunidadeRepository repository;

    public List<MensagemComunidade> findLatest50Messages() {
        return repository.findTop50ByAtivaTrueOrderByCreatedAtAsc();
    }

    public List<MensagemComunidade> findLatest5Messages() {
        return repository.findTop5ByAtivaTrueOrderByCreatedAtDesc();
    }

    public Page<MensagemComunidade> findAll(int page, int size) {
        return repository.findAll(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Page<MensagemComunidade> findDenunciadas(int page, int size) {
        return repository.findByDenunciadaTrue(PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Optional<MensagemComunidade> findById(Long id) {
        return repository.findById(id);
    }

    public long countAll() {
        return repository.countByAtivaTrue();
    }

    public long countDenunciadas() {
        return repository.countByDenunciadaTrue();
    }

    public long countTotal() {
        return repository.count();
    }

    @Transactional
    public MensagemComunidade enviarMensagem(User user, String conteudo) {
        MensagemComunidade msg = new MensagemComunidade();
        msg.setUser(user);
        msg.setConteudo(conteudo);
        msg.setAtiva(true);
        return repository.save(msg);
    }

    @Transactional
    public void deleteById(Long id) {
        repository.deleteById(id);
    }

    @Transactional
    public void removerMensagem(Long id, String motivo) {
        repository.findById(id).ifPresent(msg -> {
            msg.setAtiva(false);
            msg.setMotivoRemocao(motivo);
            repository.save(msg);
        });
    }

    @Transactional
    public void denunciarMensagem(Long id) {
        repository.findById(id).ifPresent(msg -> {
            msg.setDenunciada(true);
            repository.save(msg);
        });
    }
}
