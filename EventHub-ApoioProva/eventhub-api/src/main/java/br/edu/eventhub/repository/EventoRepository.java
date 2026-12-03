package br.edu.eventhub.repository;

import br.edu.eventhub.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
public interface EventoRepository extends JpaRepository<Evento, Long> {
}
