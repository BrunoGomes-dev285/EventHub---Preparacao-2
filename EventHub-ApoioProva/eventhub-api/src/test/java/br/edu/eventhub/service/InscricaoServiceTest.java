package br.edu.eventhub.service;

import br.edu.eventhub.dto.InscricaoRequest;
import br.edu.eventhub.exception.EventoNaoEncontradoException;
import br.edu.eventhub.exception.RegraInscricaoException;
import br.edu.eventhub.model.Evento;
import br.edu.eventhub.model.Inscricao;
import br.edu.eventhub.repository.EventoRepository;
import br.edu.eventhub.repository.InscricaoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InscricaoServiceTest {
    @Mock
    private EventoRepository eventoRepository;

    @Mock
    private InscricaoRepository inscricaoRepository;

    @InjectMocks
    private InscricaoService service;

    @Test
    void deveRealizarInscricaoComSucesso() {
        Evento evento = criarEvento(LocalDate.now().plusDays(5), 2);
        InscricaoRequest request =
                new InscricaoRequest("Ana Silva", "ana@example.com");

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(inscricaoRepository
                .existsByEvento_IdAndEmailIgnoreCase(1L, request.email()))
                .thenReturn(false);
        when(inscricaoRepository.countByEvento_Id(1L)).thenReturn(0L);
        when(inscricaoRepository.save(any(Inscricao.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Inscricao resultado = service.inscrever(1L, request);

        assertEquals("Ana Silva", resultado.getNomeParticipante());
        assertEquals("ana@example.com", resultado.getEmail());
        assertEquals(LocalDate.now(), resultado.getDataInscricao());
        assertSame(evento, resultado.getEvento());
        verify(inscricaoRepository).save(any(Inscricao.class));
    }

    @Test
    void deveImpedirInscricaoDuplicada() {
        Evento evento = criarEvento(LocalDate.now().plusDays(5), 10);
        InscricaoRequest request =
                new InscricaoRequest("Ana Silva", "ana@example.com");

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(inscricaoRepository
                .existsByEvento_IdAndEmailIgnoreCase(1L, request.email()))
                .thenReturn(true);

        assertThrows(RegraInscricaoException.class,
                () -> service.inscrever(1L, request));

        verify(inscricaoRepository, never()).save(any(Inscricao.class));
    }

    @Test
    void deveImpedirInscricaoQuandoEventoLotado() {
        Evento evento = criarEvento(LocalDate.now().plusDays(5), 2);
        InscricaoRequest request =
                new InscricaoRequest("Ana Silva", "ana@example.com");

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));
        when(inscricaoRepository
                .existsByEvento_IdAndEmailIgnoreCase(1L, request.email()))
                .thenReturn(false);
        when(inscricaoRepository.countByEvento_Id(1L)).thenReturn(2L);

        assertThrows(RegraInscricaoException.class,
                () -> service.inscrever(1L, request));

        verify(inscricaoRepository, never()).save(any(Inscricao.class));
    }

    @Test
    void deveImpedirInscricaoEmEventoInexistente() {
        InscricaoRequest request =
                new InscricaoRequest("Ana Silva", "ana@example.com");

        when(eventoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EventoNaoEncontradoException.class,
                () -> service.inscrever(99L, request));

        verify(inscricaoRepository, never()).save(any(Inscricao.class));
    }

    @Test
    void deveImpedirInscricaoEmEventoPassado() {
        Evento evento = criarEvento(LocalDate.now().minusDays(1), 10);
        InscricaoRequest request =
                new InscricaoRequest("Ana Silva", "ana@example.com");

        when(eventoRepository.findById(1L)).thenReturn(Optional.of(evento));

        assertThrows(RegraInscricaoException.class,
                () -> service.inscrever(1L, request));

        verify(inscricaoRepository, never()).save(any(Inscricao.class));
    }

    private Evento criarEvento(LocalDate data, Integer capacidade) {
        Evento evento = new Evento();
        evento.setId(1L);
        evento.setData(data);
        evento.setCapacidade(capacidade);
        return evento;
    }
}