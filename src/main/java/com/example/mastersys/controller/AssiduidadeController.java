package com.example.mastersys.controller;

import com.example.mastersys.dto.AssiduidadeResponse;
import com.example.mastersys.service.AssiduidadeService;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/assiduidade")
public class AssiduidadeController {

    private final AssiduidadeService assiduidadeService;

    public AssiduidadeController(AssiduidadeService assiduidadeService) {
        this.assiduidadeService = assiduidadeService;
    }

    @PostMapping("/matriculas/{matriculaId}/entrada")
    @ResponseStatus(HttpStatus.CREATED)
    public AssiduidadeResponse registrarEntrada(
            @PathVariable("matriculaId") @Positive(message = "O ID da matrícula deve ser maior que zero.")
            Long matriculaId) {
        return assiduidadeService.registrarEntrada(matriculaId);
    }

    @PutMapping("/{id}/saida")
    public AssiduidadeResponse registrarSaida(@PathVariable("id") Long id) {
        return assiduidadeService.registrarSaida(id);
    }

    @GetMapping
    public PagedModel<AssiduidadeResponse> listar(
            @RequestParam(name = "matriculaId", required = false) Long matriculaId,
            @PageableDefault(sort = "id") Pageable pageable) {
        return new PagedModel<>(assiduidadeService.listar(matriculaId, pageable));
    }
}
