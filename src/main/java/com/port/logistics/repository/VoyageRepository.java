package com.port.logistics.repository;

import com.port.logistics.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface VoyageRepository extends JpaRepository<Voyage, Long> {
    List<Voyage> findTop6ByStatusInOrderByEtaAsc(Collection<Voyage.Status> statuses);
}
