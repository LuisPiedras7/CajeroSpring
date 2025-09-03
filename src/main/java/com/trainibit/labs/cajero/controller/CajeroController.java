package com.trainibit.labs.cajero.controller;

import com.trainibit.labs.cajero.model.Denomination;
import com.trainibit.labs.cajero.service.CajeroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cajero")
public class CajeroController {

    @Autowired
    private CajeroService service;

    @GetMapping("/saldo")
    public ResponseEntity<?> getSaldo() {
        return ResponseEntity.ok(Map.of(
                "saldo", service.getSaldo(),
                "denominaciones", service.getAllDenominations()
        ));
    }

    @PutMapping("/retirar/{monto}")
    public ResponseEntity<?> retirar(@PathVariable BigDecimal monto) {
        try {
            Map<BigDecimal, Integer> resultado = service.retirar(monto);
            return ResponseEntity.ok(resultado);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/recargar")
    public ResponseEntity<Void> recargar(@RequestBody List<Denomination> nuevas) {
        service.recargar(nuevas);
        return ResponseEntity.noContent().build();
    }
}
