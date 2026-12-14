package com.port.logistics.repository;

import com.port.logistics.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface YardSlotRepository extends JpaRepository<YardSlot, Long> {
    List<YardSlot> findByYardIdOrderByBlockAscBayAscRowNoAscTierAsc(Long yardId);
    List<YardSlot> findByStatusOrderByYardIdAscBlockAscBayAscRowNoAscTierAsc(YardSlot.Status status);
    long countByYardIdAndStatus(Long yardId, YardSlot.Status status);
    long countByYardId(Long yardId);
}
