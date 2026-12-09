package io.github.joaojps.springbank.controller;

import io.github.joaojps.springbank.dto.TransferenciaRequestDTO;
import io.github.joaojps.springbank.dto.TransferenciaResponseDTO;
import io.github.joaojps.springbank.service.TransferenciaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transferencias")
public class TransferenciaController {

    private final TransferenciaService transferenciaService;

    public TransferenciaController (TransferenciaService transferenciaService) {
        this.transferenciaService = transferenciaService;
    }

    //Endpoint de Transferência
    @PostMapping
    public TransferenciaResponseDTO transferir(@RequestBody @Valid TransferenciaRequestDTO dto, @RequestHeader("Idempotency-Key")UUID chave) { // TransferenciaResponseDTO para n expor dados sensiveis da conta destino
        return transferenciaService.transferir(
                dto.getNumeroContaOrigem(),
                dto.getValor(),
                dto.getNumeroContaDestino(),
                chave
        );
    }


}
