package co.simplon.wishmegift.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "gift")
public class GiftEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String description;

    private String link;

    private Double price;

    @Enumerated(EnumType.ORDINAL)
    private DesireLevel desireLevel;

    @ManyToOne
    @JoinColumn(name = "wishlist_id")
    @JsonIgnore
    private WishlistEntity wishlist;

    @Column(columnDefinition = "BOOLEAN DEFAULT FALSE")
    private Boolean booked = false;

    @ManyToOne
    @JoinColumn(name = "booked_by_user_id")
    @JsonIgnoreProperties({ "wishlists", "wishlistsShared" })
    private UserEntity bookedByUser;

    public GiftEntity() {
    }

    public GiftEntity(String name, String description, String link, Double price, DesireLevel desireLevel,
            WishlistEntity wishlist) {
        this.name = name;
        this.description = description;
        this.link = link;
        this.price = price;
        this.desireLevel = desireLevel;
        this.wishlist = wishlist;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public DesireLevel getDesireLevel() {
        return desireLevel;
    }

    public void setDesireLevel(DesireLevel desireLevel) {
        this.desireLevel = desireLevel;
    }

    public WishlistEntity getWishlist() {
        return wishlist;
    }

    public void setWishlist(WishlistEntity wishlist) {
        this.wishlist = wishlist;
    }

    public Boolean getBooked() {
        return booked;
    }

    public void setBooked(Boolean booked) {
        this.booked = booked;
    }

    public UserEntity getBookedByUser() {
        return bookedByUser;
    }

    public void setBookedByUser(UserEntity bookedByUser) {
        this.bookedByUser = bookedByUser;
    }

}
