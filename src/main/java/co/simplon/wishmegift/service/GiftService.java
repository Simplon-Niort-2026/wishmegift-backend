package co.simplon.wishmegift.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import co.simplon.wishmegift.entity.GiftEntity;
import co.simplon.wishmegift.entity.UserEntity;
import co.simplon.wishmegift.repository.GiftRepository;

@Service
public class GiftService {

    private final GiftRepository giftRepository;

    public GiftService(GiftRepository giftRepository) {
        this.giftRepository = giftRepository;
    }

    public GiftEntity create(GiftEntity giftEntity) {
        return this.giftRepository.save(giftEntity);
    }

    public GiftEntity update(Long giftId, GiftEntity giftUpdated) {
        Optional<GiftEntity> optional = this.giftRepository.findById(giftId);
        if (optional.isPresent()) {
            GiftEntity giftToUpdate = optional.get();
            if (giftUpdated.getDesireLevel() != null) {
                giftToUpdate.setDesireLevel(giftUpdated.getDesireLevel());
            }
            if (giftUpdated.getName() != null && !giftUpdated.getName().isEmpty()) {
                giftToUpdate.setName(giftUpdated.getName());
            }
            if (giftUpdated.getDescription() != null && !giftUpdated.getDescription().isEmpty()) {
                giftToUpdate.setDescription(giftUpdated.getDescription());
            }
            if (giftUpdated.getLink() != null && !giftUpdated.getLink().isEmpty()) {
                giftToUpdate.setLink(giftUpdated.getLink());
            }
            if (giftUpdated.getPrice() != null) {
                giftToUpdate.setPrice(giftUpdated.getPrice());
            }
            return this.giftRepository.save(giftToUpdate);
        }
        return null;
    }

    public void deleteById(Long giftId) {
        this.giftRepository.deleteById(giftId);
    }

    public GiftEntity book(GiftEntity giftEntity, UserEntity userEntity) {
        giftEntity.setBookedByUser(userEntity);
        giftEntity.setBooked(true);
        return this.giftRepository.save(giftEntity);
    }

    public GiftEntity unbook(GiftEntity giftEntity) {
        giftEntity.setBookedByUser(null);
        giftEntity.setBooked(false);
        return this.giftRepository.save(giftEntity);
    }
}
