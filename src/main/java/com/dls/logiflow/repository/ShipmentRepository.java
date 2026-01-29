package com.dls.logiflow.repository;

import com.dls.logiflow.entity.ShipmentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<ShipmentEntity,Long> {

    Optional<ShipmentEntity> findByOrderId(String orderId);

}
