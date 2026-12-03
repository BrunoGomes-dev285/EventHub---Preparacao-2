package br.edu.eventhub.repository;

import br.edu.eventhub.model.Inscricao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {
    List<Inscricao> findByEvento_Id(Long eventoId);
    long countByEvento_Id(Long eventoId);
    boolean existsByEvento_IdAndEmailIgnoreCase(Long eventoId, String email);
}
