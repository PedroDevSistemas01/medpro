package com.medpro.medpro.service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.medpro.medpro.infra.exception.ValidacaoException;
import com.medpro.medpro.model.dto.DadosAgendamentoConsulta;
import com.medpro.medpro.model.dto.DadosCancelamentoConsulta;
import com.medpro.medpro.model.dto.DadosDetalhamentoConsulta;
import com.medpro.medpro.model.entity.Consulta;
import com.medpro.medpro.model.entity.Medico;
import com.medpro.medpro.repository.ConsultaRepository;
import com.medpro.medpro.repository.MedicoRepository;
import com.medpro.medpro.repository.PacienteRepository;
import com.medpro.medpro.service.validacoes.agendamento.ValidadorAgendamentoDeConsulta;
import com.medpro.medpro.service.validacoes.cancelamento.ValidadorCancelamentoDeConsulta;

import jakarta.persistence.EntityNotFoundException;

@Service
public class AgendaDeConsultasService {

    private final ConsultaRepository consultaRepository;
    private final MedicoRepository medicoRepository;
    private final PacienteRepository pacienteRepository;
    private final List<ValidadorAgendamentoDeConsulta> validadoresAgendamento;
    private final List<ValidadorCancelamentoDeConsulta> validadoresCancelamento;

    public AgendaDeConsultasService(ConsultaRepository consultaRepository,
            MedicoRepository medicoRepository,
            PacienteRepository pacienteRepository,
            List<ValidadorAgendamentoDeConsulta> validadoresAgendamento,
            List<ValidadorCancelamentoDeConsulta> validadoresCancelamento) {
        this.consultaRepository = consultaRepository;
        this.medicoRepository = medicoRepository;
        this.pacienteRepository = pacienteRepository;
        this.validadoresAgendamento = validadoresAgendamento;
        this.validadoresCancelamento = validadoresCancelamento;
    }

    @Transactional
    public DadosDetalhamentoConsulta agendar(DadosAgendamentoConsulta dados) {
        var paciente = pacienteRepository.findById(dados.idPaciente())
                .orElseThrow(() -> new EntityNotFoundException("Paciente não encontrado"));

        if (dados.idMedico() != null && !medicoRepository.existsById(dados.idMedico())) {
            throw new EntityNotFoundException("Médico não encontrado");
        }

        for (var validador : validadoresAgendamento) {
            validador.validar(dados);
        }

        var medico = escolherMedico(dados);
        var consulta = new Consulta(medico, paciente, dados.data());

        consultaRepository.save(consulta);

        return new DadosDetalhamentoConsulta(consulta);
    }

    @Transactional
    public void cancelar(DadosCancelamentoConsulta dados) {
        if (!consultaRepository.existsById(dados.idConsulta())) {
            throw new EntityNotFoundException("Consulta não encontrada");
        }

        for (var validador : validadoresCancelamento) {
            validador.validar(dados);
        }

        var consulta = consultaRepository.getReferenceById(dados.idConsulta());
        consulta.cancelar(dados.motivo());
    }

    private Medico escolherMedico(DadosAgendamentoConsulta dados) {
        if (dados.idMedico() != null) {
            return medicoRepository.getReferenceById(dados.idMedico());
        }

        var medicosDisponiveis = medicoRepository.findMedicosLivresNaData(dados.data());

        if (medicosDisponiveis.isEmpty()) {
            throw new ValidacaoException("Não existe médico disponível nessa data/hora.");
        }

        int indice = ThreadLocalRandom.current().nextInt(medicosDisponiveis.size());
        return medicosDisponiveis.get(indice);
    }
}
