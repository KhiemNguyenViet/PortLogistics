package com.port.logistics.repository;

import com.port.logistics.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ContainerMovementRepository extends JpaRepository<ContainerMovement, Long> {
    List<ContainerMovement> findTop200ByOrderByMovedAtDesc();
    List<ContainerMovement> findTop200ByContainerContainerNoContainingIgnoreCaseOrderByMovedAtDesc(String q);
}
