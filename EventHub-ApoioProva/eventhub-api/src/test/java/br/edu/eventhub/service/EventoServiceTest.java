package br.edu.eventhub.service;
import br.edu.eventhub.model.Evento;
import br.edu.eventhub.repository.EventoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import br.edu.eventhub.dto.EventoRequest;
import br.edu.eventhub.exception.EventoNaoEncontradoException;


@ExtendWith(MockitoExtension.class)
class EventoServiceTest {
    @Mock private EventoRepository repository;
    @InjectMocks private EventoService service;
    @Test
    void deveBuscarEventoPorId() {
        // Arrange
        Evento evento = new Evento();
        evento.setId(1L);
        evento.setNome("Tech Conference");
        evento.setData(LocalDate.now().plusDays(10));
        evento.setCapacidade(100);
        when(repository.findById(1L)).thenReturn(Optional.of(evento));
        // Act
        Evento resultado = service.buscarPorId(1L);
        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Tech Conference", resultado.getNome());
        verify(repository).findById(1L);
    }
    @Test
    void deveFalharAoBuscarEventoInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                EventoNaoEncontradoException.class,
                () -> service.buscarPorId(99L)
        );

        verify(repository).findById(99L);
    }

    @Test
    void deveCadastrarEventoValido() {
        LocalDate data = LocalDate.now().plusDays(10);
        EventoRequest request = new EventoRequest(
                "Tech Conference",
                "Evento de tecnologia",
                data,
                100,
                "São Paulo"
        );

        when(repository.save(any(Evento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Evento resultado = service.cadastrar(request);

        assertEquals("Tech Conference", resultado.getNome());
        assertEquals("Evento de tecnologia", resultado.getDescricao());
        assertEquals(data, resultado.getData());
        assertEquals(100, resultado.getCapacidade());
        assertEquals("São Paulo", resultado.getLocal());
        verify(repository).save(any(Evento.class));
    }
}
