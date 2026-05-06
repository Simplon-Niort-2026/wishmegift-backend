package co.simplon.wishmegift.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import co.simplon.wishmegift.entity.UserEntity;
import co.simplon.wishmegift.entity.WishlistEntity;
import co.simplon.wishmegift.repository.WishlistRepository;

@Service
public class WishlistService {

    private final WishlistRepository wishlistRepository;

    public WishlistService(WishlistRepository wishlistRepository) {
        this.wishlistRepository = wishlistRepository;
    }

    public WishlistEntity create(WishlistEntity wishlist) {
        return this.wishlistRepository.save(wishlist);
    }

    public List<WishlistEntity> findAll() {
        return this.wishlistRepository.findAll();
    }

    public WishlistEntity findById(Long id) {
        return this.wishlistRepository.findById(id).orElse(null);
    }

    public WishlistEntity update(Long id, WishlistEntity wishlist) {

        Optional<WishlistEntity> optional = this.wishlistRepository.findById(id);
        if (optional.isPresent()) {
            WishlistEntity wishlistToUpdate = optional.get();
            if (wishlist.getTheme() != null) {
                wishlistToUpdate.setTheme(wishlist.getTheme());
            }
            if (wishlist.getTitle() != null && !wishlist.getTitle().isEmpty()) {
                wishlistToUpdate.setTitle(wishlist.getTitle());
            }
            if (wishlist.getDescription() != null && !wishlist.getDescription().isEmpty()) {
                wishlistToUpdate.setDescription(wishlist.getDescription());
            }
            if (wishlist.getGifts() != null && !wishlist.getGifts().isEmpty()) {
                wishlistToUpdate.setGifts(wishlist.getGifts());
            }
            if (wishlist.getCreator() != null) {
                wishlistToUpdate.setCreator(wishlist.getCreator());
            }
            if (wishlist.getEventDate() != null) {
                wishlistToUpdate.setEventDate(wishlist.getEventDate());
            }
            if (wishlist.getSharedWithUsers() != null) {
                wishlistToUpdate.setSharedWithUsers(wishlist.getSharedWithUsers());
            }
            return this.wishlistRepository.save(wishlistToUpdate);
        }
        return null;
    }

    public Boolean deleteById(Long id) {

        Optional<WishlistEntity> optional = this.wishlistRepository.findById(id);
        if (optional.isPresent()) {
            this.wishlistRepository.deleteById(id);
            return true;
        }

        return false;
    }

    public WishlistEntity shareWithUser(WishlistEntity wishlist, UserEntity user) {
        wishlist.getSharedWithUsers().add(user);
        return this.wishlistRepository.save(wishlist);
    }
}
