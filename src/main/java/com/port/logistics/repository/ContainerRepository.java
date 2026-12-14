package com.port.logistics.repository;

import com.port.logistics.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ContainerRepository extends JpaRepository<Container, Long> {
    List<Container> findByStatus(Container.Status status);
    List<Container> findByStatusIn(Collection<Container.Status> statuses);
    long countByStatus(Container.Status status);
}
