package com.trainibit.labs.cajero.service.impl;

import com.trainibit.labs.cajero.model.Denomination;
import com.trainibit.labs.cajero.repository.DenominationRepository;
import com.trainibit.labs.cajero.service.CajeroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CajeroServiceImpl implements CajeroService {
    @Autowired
    private DenominationRepository repo;

    @Override
    public BigDecimal getSaldo() {
        return repo.findAll().stream()
                .map(d -> d.getDenominacion().multiply(BigDecimal.valueOf(d.getCantidad())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public List<Denomination> getAllDenominations() {
        return repo.findAllByOrderByDenominacionDesc();
    }

    @Override
    public Map<BigDecimal, Integer> retirar(BigDecimal monto) throws Exception {
        List<Denomination> available = repo.findAllByOrderByDenominacionDesc();
        Map<BigDecimal, Integer> result = new LinkedHashMap<>();

        for (Denomination d : available) {
            int needed = monto.divideToIntegralValue(d.getDenominacion()).intValue();
            int toUse = Math.min(needed, d.getCantidad());

            if (toUse > 0) {
                result.put(d.getDenominacion(), toUse);
                monto = monto.subtract(d.getDenominacion().multiply(BigDecimal.valueOf(toUse)));
                d.setCantidad(d.getCantidad() - toUse);
            }
        }

        if (monto.compareTo(BigDecimal.ZERO) > 0) {
            throw new Exception("No hay suficientes denominaciones para completar el retiro.");
        }

        repo.saveAll(available);
        return result;
    }

    @Override
    public void recargar(List<Denomination> nuevasDenominaciones) {
        for (Denomination nueva : nuevasDenominaciones) {
            Optional<Denomination> existente = repo.findAll().stream()
                    .filter(d -> d.getDenominacion().compareTo(nueva.getDenominacion()) == 0)
                    .findFirst();

            if (existente.isPresent()) {
                Denomination existenteD = existente.get();
                existenteD.setCantidad(existenteD.getCantidad() + nueva.getCantidad());
                repo.save(existenteD);
            } else {
                repo.save(nueva);
            }
        }
    }
}
