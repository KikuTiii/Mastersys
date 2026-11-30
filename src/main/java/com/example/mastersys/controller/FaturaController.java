package com.example.mastersys.controller;

import com.example.mastersys.dto.FaturaGeracaoRequest;
import com.example.mastersys.dto.FaturaMatriculaResponse;
import com.example.mastersys.service.FaturaService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/faturas")
public class FaturaController {

    private final FaturaService faturaService;

    public FaturaController(FaturaService faturaService) {
        this.faturaService = faturaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FaturaMatriculaResponse gerar(@Valid @RequestBody FaturaGeracaoRequest request) {
        return faturaService.gerar(request);
    }

    @GetMapping
    public PagedModel<FaturaMatriculaResponse> listar(
            @RequestParam(name = "matriculaId", required = false) Long matriculaId,
            @PageableDefault(sort = "id") Pageable pageable) {
        return new PagedModel<>(faturaService.listar(matriculaId, pageable));
    }

    @GetMapping("/{id}")
    public FaturaMatriculaResponse buscarPorId(@PathVariable("id") Long id) {
        return faturaService.buscarPorId(id);
    }

    @PutMapping("/{id}/pagamento")
    public FaturaMatriculaResponse registrarPagamento(@PathVariable("id") Long id) {
        return faturaService.registrarPagamento(id);
    }
}
