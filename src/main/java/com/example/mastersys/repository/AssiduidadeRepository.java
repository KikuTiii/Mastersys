package com.example.mastersys.repository;

import com.example.mastersys.domain.Assiduidade;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AssiduidadeRepository extends JpaRepository<Assiduidade, Long> {
    boolean existsByMatricula_IdAndDataSaidaIsNull(Long matriculaId);

    Page<Assiduidade> findByMatricula_Id(Long matriculaId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Assiduidade a where a.id = :id")
    Optional<Assiduidade> buscarParaAlteracao(@Param("id") Long id);
}
