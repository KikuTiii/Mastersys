package com.example.mastersys.service;

import com.example.mastersys.domain.FaturaMatricula;
import com.example.mastersys.domain.Matricula;
import com.example.mastersys.domain.enums.StatusFatura;
import com.example.mastersys.domain.enums.StatusMatricula;
import com.example.mastersys.dto.FaturaGeracaoRequest;
import com.example.mastersys.dto.FaturaMatriculaResponse;
import com.example.mastersys.exception.RecursoNaoEncontradoException;
import com.example.mastersys.exception.RegraNegocioException;
import com.example.mastersys.repository.FaturaMatriculaRepository;
import com.example.mastersys.repository.MatriculaModalidadeRepository;
import com.example.mastersys.repository.MatriculaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class FaturaService {

    private final FaturaMatriculaRepository faturaMatriculaRepository;
    private final MatriculaRepository matriculaRepository;
    private final MatriculaModalidadeRepository matriculaModalidadeRepository;

    public FaturaService(FaturaMatriculaRepository faturaMatriculaRepository,
                         MatriculaRepository matriculaRepository,
                         MatriculaModalidadeRepository matriculaModalidadeRepository) {
        this.faturaMatriculaRepository = faturaMatriculaRepository;
        this.matriculaRepository = matriculaRepository;
        this.matriculaModalidadeRepository = matriculaModalidadeRepository;
    }

    @Transactional
    public FaturaMatriculaResponse gerar(FaturaGeracaoRequest request) {
        Matricula matricula = matriculaRepository.buscarParaAlteracao(request.matriculaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada."));
        if (matricula.getStatus() != StatusMatricula.ATIVA) {
            throw new RegraNegocioException("A matrícula precisa estar ativa para gerar uma fatura.");
        }
        if (faturaMatriculaRepository.existsByMatricula_IdAndDataVencimento(
                matricula.getId(), request.dataVencimento())) {
            throw new RegraNegocioException("Já existe uma fatura para esta matrícula e vencimento.");
        }

        BigDecimal valor = matriculaModalidadeRepository.somarPlanosVigentes(
                matricula.getId(), request.dataVencimento());
        if (valor == null) {
            throw new RegraNegocioException("A matrícula não tem planos vigentes na data de vencimento.");
        }
        if (valor.precision() - valor.scale() > 8) {
            throw new RegraNegocioException("O total ultrapassa o valor máximo de uma fatura.");
        }

        FaturaMatricula fatura = new FaturaMatricula();
        fatura.setMatricula(matricula);
        fatura.setDataVencimento(request.dataVencimento());
        fatura.setValor(valor);
        return FaturaMatriculaResponse.fromEntity(faturaMatriculaRepository.save(fatura));
    }

    @Transactional(readOnly = true)
    public Page<FaturaMatriculaResponse> listar(Long matriculaId, Pageable pageable) {
        Page<FaturaMatricula> faturas = matriculaId == null
                ? faturaMatriculaRepository.findAll(pageable)
                : faturaMatriculaRepository.findByMatricula_Id(matriculaId, pageable);
        return faturas.map(FaturaMatriculaResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public FaturaMatriculaResponse buscarPorId(Long id) {
        return faturaMatriculaRepository.findById(id)
                .map(FaturaMatriculaResponse::fromEntity)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fatura não encontrada."));
    }

    @Transactional
    public FaturaMatriculaResponse registrarPagamento(Long id) {
        FaturaMatricula fatura = faturaMatriculaRepository.buscarParaAlteracao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fatura não encontrada."));
        if (fatura.getStatus() == StatusFatura.PAGA) {
            return FaturaMatriculaResponse.fromEntity(fatura);
        }
        if (fatura.getStatus() == StatusFatura.CANCELADA) {
            throw new RegraNegocioException("Uma fatura cancelada não pode ser paga.");
        }

        fatura.setStatus(StatusFatura.PAGA);
        fatura.setDataPagamento(LocalDateTime.now());
        return FaturaMatriculaResponse.fromEntity(fatura);
    }
}
