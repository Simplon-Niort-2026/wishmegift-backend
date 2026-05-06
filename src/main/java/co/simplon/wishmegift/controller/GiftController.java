package co.simplon.wishmegift.controller;

import java.util.Optional;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import co.simplon.wishmegift.entity.GiftEntity;
import co.simplon.wishmegift.entity.UserEntity;
import co.simplon.wishmegift.entity.WishlistEntity;
import co.simplon.wishmegift.service.GiftService;
import co.simplon.wishmegift.service.UserService;
import co.simplon.wishmegift.service.WishlistService;

@RestController
@RequestMapping("/api/wishlists/{wishlistId}/gifts")
public class GiftController {

    private final WishlistService wishlistService;
    private final GiftService giftService;
    private final UserService userService;

    public GiftController(WishlistService wishlistServiceInjected, GiftService giftServiceInjected,
            UserService userServiceInjected) {
        this.wishlistService = wishlistServiceInjected;
        this.giftService = giftServiceInjected;
        this.userService = userServiceInjected;
    }

    @PostMapping("")
    @ResponseStatus(HttpStatus.OK)
    public WishlistEntity create(@PathVariable Long wishlistId, @RequestBody GiftEntity gift) {
        WishlistEntity wishlist = this.wishlistService.findById(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
        gift.setWishlist(wishlist);
        this.giftService.create(gift);
        return this.wishlistService.findById(wishlistId);
    }

    @GetMapping("")
    @ResponseStatus(HttpStatus.OK)
    public Set<GiftEntity> findAll(@PathVariable Long wishlistId) {
        WishlistEntity wishlist = this.wishlistService.findById(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
        return wishlist.getGifts();
    }

    @GetMapping("/{giftId}")
    @ResponseStatus(HttpStatus.OK)
    public GiftEntity findById(@PathVariable Long wishlistId, @PathVariable Long giftId) {
        WishlistEntity wishlist = this.wishlistService.findById(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
        Optional<GiftEntity> optional = wishlist.getGifts().stream().filter((gift) -> gift.getId().equals(giftId))
                .findFirst();
        if (optional.isPresent()) {
            return optional.get();
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No gift found with id: " + giftId);
    }

    @PutMapping("/{giftId}")
    @ResponseStatus(HttpStatus.OK)
    public GiftEntity update(@PathVariable Long wishlistId, @PathVariable Long giftId,
            @RequestBody GiftEntity giftUpdated) {
        WishlistEntity wishlist = this.wishlistService.findById(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
        Optional<GiftEntity> optional = wishlist.getGifts().stream().filter((gift) -> gift.getId().equals(giftId))
                .findFirst();
        if (optional.isPresent()) {
            return this.giftService.update(giftId, giftUpdated);
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No gift found with id: " + giftId);
    }

    @DeleteMapping("/{giftId}")
    @ResponseStatus(HttpStatus.OK)
    public WishlistEntity deleteById(@PathVariable Long wishlistId, @PathVariable Long giftId) {
        WishlistEntity wishlist = this.wishlistService.findById(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
        Optional<GiftEntity> optional = wishlist.getGifts().stream().filter((gift) -> gift.getId().equals(giftId))
                .findFirst();
        if (optional.isPresent()) {
            GiftEntity giftToRemove = optional.get();
            // remove gift from list
            wishlist.getGifts().remove(giftToRemove);
            WishlistEntity wishlistUpdated = this.wishlistService.update(wishlistId, wishlist);
            // delete gift from database
            this.giftService.deleteById(giftId);

            return wishlistUpdated;
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No gift found with id: " + giftId);
    }

    // réservation d'un cadeau
    @PostMapping("/{giftId}/booked/{bookedByUserId}")
    @ResponseStatus(HttpStatus.OK)
    public GiftEntity book(@PathVariable Long wishlistId, @PathVariable Long giftId,
            @PathVariable Long bookedByUserId) {
        WishlistEntity wishlist = this.wishlistService.findById(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
        Optional<GiftEntity> optionalGift = wishlist.getGifts().stream().filter((gift) -> gift.getId().equals(giftId))
                .findFirst();
        if (optionalGift.isPresent()) {
            Optional<UserEntity> optionalUser = this.userService.findById(bookedByUserId);
            if (optionalUser.isPresent()) {
                return this.giftService.book(optionalGift.get(), optionalUser.get());
            }
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found with id: " + bookedByUserId);
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No gift found with id: " + giftId);
    }

    // suppression d'une réservation
    @DeleteMapping("/{giftId}/booked/{bookedByUserId}")
    @ResponseStatus(HttpStatus.OK)
    public GiftEntity unbook(@PathVariable Long wishlistId, @PathVariable Long giftId,
            @PathVariable Long bookedByUserId) {
        WishlistEntity wishlist = this.wishlistService.findById(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
        Optional<GiftEntity> optionalGift = wishlist.getGifts().stream().filter((gift) -> gift.getId().equals(giftId))
                .findFirst();
        if (optionalGift.isPresent()) {
            Optional<UserEntity> optionalUser = this.userService.findById(bookedByUserId);
            if (optionalUser.isPresent()) {
                if (optionalGift.get().getBookedByUser() != null
                        && optionalGift.get().getBookedByUser().equals(optionalUser.get())) {
                    return this.giftService.unbook(optionalGift.get());
                }
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Gift not booked by user: " + bookedByUserId);
            }
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found with id: " + bookedByUserId);
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No gift found with id: " + giftId);
    }
}
