package co.simplon.wishmegift.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import co.simplon.wishmegift.entity.GiftEntity;

public interface GiftRepository extends JpaRepository<GiftEntity, Long> {

}
