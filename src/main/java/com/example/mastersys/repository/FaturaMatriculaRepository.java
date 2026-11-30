package com.example.mastersys.repository;

import com.example.mastersys.domain.FaturaMatricula;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface FaturaMatriculaRepository extends JpaRepository<FaturaMatricula, Long> {
    boolean existsByMatricula_IdAndDataVencimento(Long matriculaId, LocalDate dataVencimento);

    Page<FaturaMatricula> findByMatricula_Id(Long matriculaId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from FaturaMatricula f where f.id = :id")
    Optional<FaturaMatricula> buscarParaAlteracao(@Param("id") Long id);
}
