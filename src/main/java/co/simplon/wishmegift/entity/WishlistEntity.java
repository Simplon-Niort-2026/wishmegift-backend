package co.simplon.wishmegift.entity;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "wishlist")
public class WishlistEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private String description;

    private LocalDate eventDate;

    @Enumerated(EnumType.STRING)
    private ThemeEnum theme;

    @ManyToOne
    @JsonIgnore
    @JoinColumn(name = "creator_id")
    private UserEntity creator;

    @OneToMany(mappedBy = "wishlist")
    @JsonIgnoreProperties({ "wishlist" })
    private Set<GiftEntity> gifts = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "wishlist_shared_with_users", joinColumns = @JoinColumn(name = "wishlist_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    @JsonIgnoreProperties({ "wishlists", "wishlistsShared" })
    private Set<UserEntity> sharedWithUsers = new HashSet<>();

    public WishlistEntity() {
    }

    public WishlistEntity(String title, String description, LocalDate eventDate, ThemeEnum theme,
            UserEntity creator) {
        this.title = title;
        this.description = description;
        this.eventDate = eventDate;
        this.theme = theme;
        this.creator = creator;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public ThemeEnum getTheme() {
        return theme;
    }

    public void setTheme(ThemeEnum theme) {
        this.theme = theme;
    }

    public UserEntity getCreator() {
        return creator;
    }

    public void setCreator(UserEntity creator) {
        this.creator = creator;
    }

    public Set<GiftEntity> getGifts() {
        return gifts;
    }

    public void setGifts(Set<GiftEntity> gifts) {
        this.gifts = gifts;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public Set<UserEntity> getSharedWithUsers() {
        return sharedWithUsers;
    }

    public void setSharedWithUsers(Set<UserEntity> sharedWithUsers) {
        this.sharedWithUsers = sharedWithUsers;
    }

}
