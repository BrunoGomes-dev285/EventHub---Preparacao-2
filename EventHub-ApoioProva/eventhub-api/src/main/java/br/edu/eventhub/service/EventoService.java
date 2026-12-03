package br.edu.eventhub.service;

import br.edu.eventhub.dto.*;
import br.edu.eventhub.exception.EventoNaoEncontradoException;
import br.edu.eventhub.model.*;
import br.edu.eventhub.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
@Service @RequiredArgsConstructor
public class EventoService {
    private final EventoRepository repository;
    public List<Evento> listar() { return repository.findAll(); }

    //Metodo para BUSCAR (GET) um evento
    public Evento buscarPorId(Long id) {
        //Metodo com tratamento de erros (EventoNaoEncontradoExeption dento do diretorio exeption)
        return repository.findById(id)
                .orElseThrow(() -> new EventoNaoEncontradoException("Evento não encontrado"));
    }
    //Metodo para CRIAR (POST) um evento
    public Evento cadastrar(EventoRequest request) {
        Evento evento = new Evento();
        evento.setNome(request.nome());
        evento.setDescricao(request.descricao());
        evento.setData(request.data());
        evento.setCapacidade(request.capacidade());
        evento.setLocal(request.local());
        return repository.save(evento);
    }
    //Metodo para ATUALIZAR (PUT) Evento
    public Evento atualizar(Long id, EventoRequest request) {
        Evento evento = buscarPorId(id);

        evento.setNome(request.nome());
        evento.setDescricao(request.descricao());
        evento.setData(request.data());
        evento.setCapacidade(request.capacidade());
        evento.setLocal(request.local());

        return repository.save(evento);
    }
    //Metodo para DELETAR(DELETE) um evento
    public void excluir(Long id) {
        Evento evento = buscarPorId(id);
        repository.delete(evento);
    }
}
