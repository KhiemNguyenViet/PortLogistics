package com.port.logistics.repository;

import com.port.logistics.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface InvoiceItemRepository extends JpaRepository<InvoiceItem, Long> {

}
