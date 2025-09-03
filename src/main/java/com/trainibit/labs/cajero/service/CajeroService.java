package com.trainibit.labs.cajero.service;

import com.trainibit.labs.cajero.model.Denomination;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface CajeroService {
    BigDecimal getSaldo();
    List<Denomination> getAllDenominations();
    Map<BigDecimal, Integer> retirar(BigDecimal monto) throws Exception;
    void recargar(List<Denomination> nuevasDenominaciones);
}
