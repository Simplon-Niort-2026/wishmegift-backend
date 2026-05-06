package co.simplon.wishmegift.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import co.simplon.wishmegift.entity.WishlistEntity;

public interface WishlistRepository extends JpaRepository<WishlistEntity, Long> {

}
