package co.simplon.wishmegift.controller;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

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

import co.simplon.wishmegift.entity.UserEntity;
import co.simplon.wishmegift.entity.WishlistEntity;
import co.simplon.wishmegift.service.UserService;
import co.simplon.wishmegift.service.WishlistService;

@RestController
@RequestMapping("/api/wishlists")
public class WishlistController {

    private final WishlistService wishlistService;
    private final UserService userService;

    public WishlistController(WishlistService wishlistServiceInjected, UserService userServiceInjected) {
        this.wishlistService = wishlistServiceInjected;
        this.userService = userServiceInjected;
    }

    /**
     * Creates a wishlist for a specific user.
     *
     * @param userId identifier of the user creating the wishlist
     * @param wishlist wishlist data sent by the client
     * @return the created wishlist
     * @throws ResponseStatusException with HTTP 404 when the user does not exist
     */
    @PostMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public WishlistEntity create(@PathVariable Long userId, @RequestBody WishlistEntity wishlist) {
        Optional<UserEntity> optionalUser = this.userService.findById(userId);
        if (optionalUser.isPresent()) {
            wishlist.setCreator(optionalUser.get());
            return this.wishlistService.create(wishlist);
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found with id: " + userId);
    }

    /**
     * Retrieves all wishlists created by a specific user.
     *
     * @param userId identifier of the user whose wishlists must be returned
     * @return all wishlists created by the user
     * @throws ResponseStatusException with HTTP 404 when the user does not exist
     */
    @GetMapping("/users/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public Set<WishlistEntity> findAll(@PathVariable Long userId) {
        Optional<UserEntity> optionalUser = this.userService.findById(userId);
        if (optionalUser.isPresent()) {
            return optionalUser.get().getWishlists();
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found with id: " + userId);
    }

    /**
     * Retrieves a wishlist by its identifier.
     *
     * @param wishlistId identifier of the wishlist to retrieve
     * @return the requested wishlist
     * @throws ResponseStatusException with HTTP 404 when the wishlist does not exist
     */
    @GetMapping("/{wishlistId}")
    @ResponseStatus(HttpStatus.OK)
    public WishlistEntity findById(@PathVariable Long wishlistId) {
        WishlistEntity wishlist = this.wishlistService.findById(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
        return wishlist;
    }

    /**
     * Updates an existing wishlist.
     *
     * @param wishlistId identifier of the wishlist to update
     * @param wishlist new wishlist data sent by the client
     * @return the updated wishlist
     * @throws ResponseStatusException with HTTP 404 when the wishlist does not exist
     */
    @PutMapping("/{wishlistId}")
    public WishlistEntity update(@PathVariable Long wishlistId, @RequestBody WishlistEntity wishlist) {

        WishlistEntity wishlistUpdated = this.wishlistService.update(wishlistId, wishlist);
        if (wishlistUpdated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
        return wishlistUpdated;
    }

    /**
     * Deletes a wishlist by its identifier.
     *
     * @param wishlistId identifier of the wishlist to delete
     * @throws ResponseStatusException with HTTP 404 when the wishlist does not exist
     */
    @DeleteMapping("/{wishlistId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long wishlistId) {
        if (!this.wishlistService.deleteById(wishlistId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
    }

    /**
     * Shares a wishlist with another user.
     *
     * @param wishlistId identifier of the wishlist to share
     * @param userId identifier of the user who will receive access to the wishlist
     * @return the updated wishlist after sharing
     * @throws ResponseStatusException with HTTP 404 when the wishlist or user does not exist
     * @throws ResponseStatusException with HTTP 400 when trying to share the wishlist with its creator
     */
    @PostMapping("/{wishlistId}/shares/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public WishlistEntity share(@PathVariable Long wishlistId, @PathVariable Long userId) {
        WishlistEntity wishlist = this.wishlistService.findById(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
        Optional<UserEntity> optionalUser = this.userService.findById(userId);
        if (optionalUser.isPresent()) {
            if (userId.equals(wishlist.getCreator().getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Cannot share wishlist with its creator: " + userId);
            }
            return this.wishlistService.shareWithUser(wishlist, optionalUser.get());
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found with id: " + userId);
    }

    /**
     * Removes a user's access to a shared wishlist.
     *
     * @param wishlistId identifier of the wishlist to unshare
     * @param userId identifier of the user whose access must be removed
     * @return the updated wishlist after unsharing
     * @throws ResponseStatusException with HTTP 404 when the wishlist or user does not exist
     * @throws ResponseStatusException with HTTP 400 when the wishlist is not shared with the user
     */
    @DeleteMapping("/{wishlistId}/shares/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public WishlistEntity unshare(@PathVariable Long wishlistId, @PathVariable Long userId) {
        WishlistEntity wishlist = this.wishlistService.findById(wishlistId);
        if (wishlist == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No wishlist found with id: " + wishlistId);
        }
        Optional<UserEntity> optionalUser = this.userService.findById(userId);
        if (optionalUser.isPresent()) {
            if (wishlist.getSharedWithUsers().stream().anyMatch((eachUser) -> eachUser.getId().equals(userId))) {
                wishlist.setSharedWithUsers(wishlist.getSharedWithUsers().stream()
                        .filter((eachUser) -> !eachUser.getId().equals(userId)).collect(Collectors.toSet()));
                return this.wishlistService.update(wishlistId, wishlist);
            }
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wishlist not shared with user: " + userId);
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found with id: " + userId);
    }
}
