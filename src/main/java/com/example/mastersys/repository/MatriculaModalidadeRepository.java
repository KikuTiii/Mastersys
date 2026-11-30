package com.example.mastersys.repository;

import com.example.mastersys.domain.MatriculaModalidade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;

public interface MatriculaModalidadeRepository extends JpaRepository<MatriculaModalidade, Long> {
    @Query("""
            select sum(v.plano.valorMensal)
            from MatriculaModalidade v
            where v.matricula.id = :matriculaId
              and v.dataInicio <= :vencimento
              and (v.dataFim is null or v.dataFim >= :vencimento)
            """)
    BigDecimal somarPlanosVigentes(@Param("matriculaId") Long matriculaId,
                                  @Param("vencimento") LocalDate vencimento);
}
