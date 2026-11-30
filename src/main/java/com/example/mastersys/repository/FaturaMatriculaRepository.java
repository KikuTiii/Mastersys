package com.example.mastersys.repository;

import com.example.mastersys.domain.FaturaMatricula;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface FaturaMatriculaRepository extends JpaRepository<FaturaMatricula, Long> {
    boolean existsByMatricula_IdAndDataVencimento(Long matriculaId, LocalDate dataVencimento);

    Page<FaturaMatricula> findByMatricula_Id(Long matriculaId, Pageable pageable);
}
