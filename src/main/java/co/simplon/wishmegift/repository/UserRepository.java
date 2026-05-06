package co.simplon.wishmegift.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import co.simplon.wishmegift.entity.UserEntity;


public interface UserRepository extends JpaRepository<UserEntity, Long>{

    public UserEntity findByEmail(String email);
}
