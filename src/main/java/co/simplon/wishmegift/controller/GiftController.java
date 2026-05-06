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

    public GiftController(WishlistService wishlistService, GiftService giftService,
            UserService userService) {
        this.wishlistService = wishlistService;
        this.giftService = giftService;
        this.userService = userService;
    }

    /**
     * Adds a new gift to an existing wishlist.
     *
     * @param wishlistId identifier of the wishlist that will receive the gift
     * @param gift       gift data sent by the client
     * @return the updated wishlist containing the newly created gift
     * @throws ResponseStatusException with HTTP 404 when the wishlist does not
     *                                 exist
     */
    @PostMapping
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

    /**
     * Retrieves all gifts attached to a wishlist.
     *
     * @param wishlistId identifier of the wishlist whose gifts must be returned
     * @return all gifts attached to the wishlist
     * @throws ResponseStatusException with HTTP 404 when the wishlist does not
     *                                 exist
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Set<GiftEntity> findAll(@PathVariable Long wishlistId) {
        WishlistEntity wishlist = this.wishlistService.findById(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
        return wishlist.getGifts();
    }

    /**
     * Retrieves a gift from a wishlist by its identifier.
     *
     * @param wishlistId identifier of the wishlist that should contain the gift
     * @param giftId     identifier of the gift to retrieve
     * @return the requested gift
     * @throws ResponseStatusException with HTTP 404 when the wishlist or gift does
     *                                 not exist
     */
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

    /**
     * Updates a gift belonging to a wishlist.
     *
     * @param wishlistId  identifier of the wishlist that should contain the gift
     * @param giftId      identifier of the gift to update
     * @param giftUpdated new gift data sent by the client
     * @return the updated gift
     * @throws ResponseStatusException with HTTP 404 when the wishlist or gift does
     *                                 not exist
     */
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

    /**
     * Removes a gift from a wishlist and deletes it from the database.
     *
     * @param wishlistId identifier of the wishlist that contains the gift
     * @param giftId     identifier of the gift to delete
     * @return the updated wishlist after the gift has been removed
     * @throws ResponseStatusException with HTTP 404 when the wishlist or gift does
     *                                 not exist
     */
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

    /**
     * Books a gift for a specific user.
     *
     * @param wishlistId     identifier of the wishlist that contains the gift
     * @param giftId         identifier of the gift to book
     * @param bookedByUserId identifier of the user booking the gift
     * @return the booked gift
     * @throws ResponseStatusException with HTTP 404 when the wishlist, gift, or
     *                                 user does not exist
     */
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
                if (optionalGift.get().getBooked()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gift is already booked");
                }
                return this.giftService.book(optionalGift.get(), optionalUser.get());
            }
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found with id: " + bookedByUserId);
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No gift found with id: " + giftId);
    }

    /**
     * Removes a booking from a gift for a specific user.
     *
     * @param wishlistId     identifier of the wishlist that contains the gift
     * @param giftId         identifier of the gift to unbook
     * @param bookedByUserId identifier of the user who booked the gift
     * @return the unbooked gift
     * @throws ResponseStatusException with HTTP 404 when the wishlist, gift, user,
     *                                 or matching booking does not exist
     */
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
                        && optionalGift.get().getBookedByUser().getId().equals(bookedByUserId)) {
                    return this.giftService.unbook(optionalGift.get());
                }
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Gift not booked by user: " + bookedByUserId);
            }
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found with id: " + bookedByUserId);
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No gift found with id: " + giftId);
    }
}
