package com.trainibit.labs.cajero.repository;

import com.trainibit.labs.cajero.model.Denomination;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DenominationRepository extends JpaRepository<Denomination, Long> {
    List<Denomination> findAllByOrderByDenominacionDesc();
}
