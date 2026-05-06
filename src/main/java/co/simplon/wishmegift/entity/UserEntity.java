package co.simplon.wishmegift.entity;

import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String email;

    private String password;

    @OneToMany(mappedBy = "creator")
    private Set<WishlistEntity> wishlists = new HashSet<>();

    @OneToMany(mappedBy = "bookedByUser")
    @JsonIgnore
    private Set<GiftEntity> bookedGifts = new HashSet<>();

    @ManyToMany(mappedBy = "sharedWithUsers")
    @JsonIgnoreProperties({ "sharedWithUsers" })
    private Set<WishlistEntity> wishlistsShared = new HashSet<>();

    public UserEntity() {
    }

    public UserEntity(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Set<WishlistEntity> getWishlists() {
        return wishlists;
    }

    public void setWishlists(Set<WishlistEntity> wishlists) {
        this.wishlists = wishlists;
    }

    public Set<GiftEntity> getBookedGifts() {
        return bookedGifts;
    }

    public void setBookedGifts(Set<GiftEntity> bookedGifts) {
        this.bookedGifts = bookedGifts;
    }

    public Set<WishlistEntity> getWishlistsShared() {
        return wishlistsShared;
    }

    public void setWishlistsShared(Set<WishlistEntity> wishlistsShared) {
        this.wishlistsShared = wishlistsShared;
    }

}
