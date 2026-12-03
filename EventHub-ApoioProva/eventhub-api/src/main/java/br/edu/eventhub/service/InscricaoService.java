package br.edu.eventhub.service;

import br.edu.eventhub.dto.*;
import br.edu.eventhub.exception.EventoNaoEncontradoException;
import br.edu.eventhub.exception.RegraInscricaoException;
import br.edu.eventhub.model.*;
import br.edu.eventhub.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
@Service @RequiredArgsConstructor
public class InscricaoService {
    private final EventoRepository eventoRepository;
    private final InscricaoRepository inscricaoRepository;

    //Metodo para CRIAR (POST) uma inscricao
    public Inscricao inscrever(Long eventoId, InscricaoRequest request) {
        //Tratamento de erro do inscrever
        Evento evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new EventoNaoEncontradoException(
                        "Evento não encontrado: " + eventoId));

        //Tratamento para a data, caso tente se increver em um evento que ja ocorreu.
        if (evento.getData().isBefore(LocalDate.now())) {
            throw new RegraInscricaoException(
                    "Não é possível se inscrever em um evento que já ocorreu");
        }
        //Tratamento para inscricao duplicada
        if (inscricaoRepository.existsByEvento_IdAndEmailIgnoreCase(
                eventoId, request.email())) {
            throw new RegraInscricaoException(
                    "Este e-mail já está inscrito neste evento");
        }
        //Tratamento para caso nao tenha mais vagas disponiveis
        if (inscricaoRepository.countByEvento_Id(eventoId) >= evento.getCapacidade()) {
            throw new RegraInscricaoException("O evento está lotado");
        }

        Inscricao inscricao = new Inscricao();
        inscricao.setEvento(evento); //Coluna do evento id, obrigatoria para a inscricao.
        inscricao.setNomeParticipante(request.nomeParticipante());
        inscricao.setEmail(request.email());
        inscricao.setDataInscricao(LocalDate.now());

        return inscricaoRepository.save(inscricao);
    }

    //Metodo para listar por evento
    public List<Inscricao> listarPorEvento(Long eventoId) {
        eventoRepository.findById(eventoId)
                .orElseThrow(() -> new EventoNaoEncontradoException(
                        "Evento não encontrado: " + eventoId));

        return inscricaoRepository.findByEvento_Id(eventoId);
    }

    //Metodo para cancelar uma inscricao
    public void cancelar(Long id) {
        Inscricao inscricao = inscricaoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Inscrição não encontrada"));

        inscricaoRepository.delete(inscricao);
    }
}
