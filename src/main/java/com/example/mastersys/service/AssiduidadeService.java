package com.example.mastersys.service;

import com.example.mastersys.domain.Assiduidade;
import com.example.mastersys.domain.Matricula;
import com.example.mastersys.domain.enums.StatusMatricula;
import com.example.mastersys.dto.AssiduidadeResponse;
import com.example.mastersys.exception.RecursoNaoEncontradoException;
import com.example.mastersys.exception.RegraNegocioException;
import com.example.mastersys.repository.AssiduidadeRepository;
import com.example.mastersys.repository.MatriculaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AssiduidadeService {

    private final AssiduidadeRepository assiduidadeRepository;
    private final MatriculaRepository matriculaRepository;

    public AssiduidadeService(AssiduidadeRepository assiduidadeRepository,
                             MatriculaRepository matriculaRepository) {
        this.assiduidadeRepository = assiduidadeRepository;
        this.matriculaRepository = matriculaRepository;
    }

    @Transactional
    public AssiduidadeResponse registrarEntrada(Long matriculaId) {
        Matricula matricula = matriculaRepository.buscarParaAlteracao(matriculaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada."));
        if (matricula.getStatus() != StatusMatricula.ATIVA) {
            throw new RegraNegocioException("A matrícula precisa estar ativa para registrar uma entrada.");
        }
        if (assiduidadeRepository.existsByMatricula_IdAndDataSaidaIsNull(matriculaId)) {
            throw new RegraNegocioException("Já existe uma entrada sem saída para esta matrícula.");
        }

        Assiduidade registro = new Assiduidade();
        registro.setMatricula(matricula);
        return AssiduidadeResponse.fromEntity(assiduidadeRepository.save(registro));
    }

    @Transactional
    public AssiduidadeResponse registrarSaida(Long id) {
        Assiduidade registro = assiduidadeRepository.buscarParaAlteracao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Registro de assiduidade não encontrado."));
        if (registro.getDataSaida() == null) {
            LocalDateTime agora = LocalDateTime.now();
            if (agora.isBefore(registro.getDataEntrada())) {
                throw new RegraNegocioException("A saída não pode ocorrer antes da entrada.");
            }
            registro.setDataSaida(agora);
        }
        return AssiduidadeResponse.fromEntity(registro);
    }

    @Transactional(readOnly = true)
    public Page<AssiduidadeResponse> listar(Long matriculaId, Pageable pageable) {
        Page<Assiduidade> registros = matriculaId == null
                ? assiduidadeRepository.findAll(pageable)
                : assiduidadeRepository.findByMatricula_Id(matriculaId, pageable);
        return registros.map(AssiduidadeResponse::fromEntity);
    }
}
