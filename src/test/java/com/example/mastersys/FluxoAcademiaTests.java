package com.example.mastersys;

import com.example.mastersys.domain.enums.StatusFatura;
import com.example.mastersys.dto.FaturaGeracaoRequest;
import com.example.mastersys.dto.MatriculaCadastroRequest;
import com.example.mastersys.exception.RegraNegocioException;
import com.example.mastersys.repository.RelatorioAcademiaRepositoy;
import com.example.mastersys.service.AssiduidadeService;
import com.example.mastersys.service.FaturaService;
import com.example.mastersys.service.MatriculaService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class FluxoAcademiaTests {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private MatriculaService matriculaService;

    @Autowired
    private FaturaService faturaService;

    @Autowired
    private AssiduidadeService assiduidadeService;

    @Autowired
    private RelatorioAcademiaRepositoy relatorios;

    @Test
    void geraFaturaRegistraPagamentoEAtualizaRelatorios() {
        Long matriculaId = cadastrarMatricula();
        var pedido = new FaturaGeracaoRequest(matriculaId, LocalDate.now().plusMonths(1));
        var fatura = faturaService.gerar(pedido);
        assertThat(fatura.valor()).isEqualByComparingTo("140.00");
        assertThat(fatura.status()).isEqualTo(StatusFatura.ABERTA);
        assertThat(faturaService.listar(matriculaId, PageRequest.of(0, 10)).getTotalElements()).isEqualTo(1);
        assertThat(relatorios.faturasEmAberto()).anyMatch(item -> matriculaId.equals(item.getMatriculaId()));

        faturaService.registrarPagamento(fatura.id());
        entityManager.flush();
        entityManager.clear();
        var pagamento = faturaService.buscarPorId(fatura.id());
        assertThat(pagamento.status()).isEqualTo(StatusFatura.PAGA);
        assertThat(pagamento.dataPagamento()).isNotNull();
        assertThat(faturaService.registrarPagamento(fatura.id()).dataPagamento())
                .isEqualTo(pagamento.dataPagamento());
        assertThat(relatorios.faturasEmAberto()).noneMatch(item -> matriculaId.equals(item.getMatriculaId()));

        assertThatThrownBy(() -> faturaService.gerar(pedido))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Já existe uma fatura");
    }

    @Test
    void registraEntradaSaidaEConsultaHistorico() {
        Long matriculaId = cadastrarMatricula();
        var entrada = assiduidadeService.registrarEntrada(matriculaId);
        assertThat(entrada.dataSaida()).isNull();

        var saida = assiduidadeService.registrarSaida(entrada.id());
        entityManager.flush();
        entityManager.clear();
        assertThat(saida.dataSaida()).isAfterOrEqualTo(entrada.dataEntrada());
        assertThat(assiduidadeService.listar(matriculaId, PageRequest.of(0, 10)).getContent())
                .singleElement().satisfies(registro -> assertThat(registro.dataSaida()).isNotNull());

        assiduidadeService.registrarEntrada(matriculaId);
        assertThatThrownBy(() -> assiduidadeService.registrarEntrada(matriculaId))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("entrada sem saída");
    }

    private Long cadastrarMatricula() {
        Long alunoId = jdbc.queryForObject(
                "insert into alunos (nome) values ('Aluno de teste') returning id", Long.class);
        Long modalidadeId = jdbc.queryForObject(
                "insert into modalidades (nome) values ('Modalidade de teste do fluxo') returning id", Long.class);
        Long planoId = jdbc.queryForObject("""
                insert into planos (modalidade_id, nome, valor_mensal)
                values (?, 'Mensal', 140.00) returning id
                """, Long.class, modalidadeId);
        Long graduacaoId = jdbc.queryForObject("""
                insert into graduacoes (modalidade_id, nome)
                values (?, 'Iniciante') returning id
                """, Long.class, modalidadeId);
        return matriculaService.cadastrar(
                new MatriculaCadastroRequest(alunoId, modalidadeId, planoId, graduacaoId, 10)).id();
    }
}
