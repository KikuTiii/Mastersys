package com.example.mastersys.repository;

import com.example.mastersys.domain.Matricula;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MatriculaRepository extends JpaRepository<Matricula, Long> {
    Page<Matricula> findByAluno_Id(Long alunoId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select m from Matricula m where m.id = :id")
    Optional<Matricula> buscarParaAlteracao(@Param("id") Long id);
}
