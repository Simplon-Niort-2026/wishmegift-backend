package co.simplon.wishmegift.config;

import java.time.LocalDate;
import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import co.simplon.wishmegift.entity.DesireLevel;
import co.simplon.wishmegift.entity.GiftEntity;
import co.simplon.wishmegift.entity.ThemeEnum;
import co.simplon.wishmegift.entity.UserEntity;
import co.simplon.wishmegift.entity.WishlistEntity;
import co.simplon.wishmegift.repository.GiftRepository;
import co.simplon.wishmegift.repository.UserRepository;
import co.simplon.wishmegift.repository.WishlistRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final WishlistRepository wishlistRepository;
    private final GiftRepository giftRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, WishlistRepository wishlistRepository,
            GiftRepository giftRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.wishlistRepository = wishlistRepository;
        this.giftRepository = giftRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {

        UserEntity michel = this.userRepository
                .save(new UserEntity("user@example.com", passwordEncoder.encode("SecurePassword$1")));
        System.out.println(michel.getEmail() + ", password: SecurePassword$1, id: " + michel.getId());

        UserEntity guest1 = this.userRepository
                .save(new UserEntity("guest1@example.com", passwordEncoder.encode("SecurePassword$1")));
        System.out.println(guest1.getEmail() + ", password: SecurePassword$1, id: " + guest1.getId());

        UserEntity guest2 = this.userRepository
                .save(new UserEntity("guest2@example.com", passwordEncoder.encode("SecurePassword$1")));
        System.out.println(guest2.getEmail() + ", password: SecurePassword$1, id: " + guest2.getId());

        WishlistEntity wishlist1 = new WishlistEntity("Noël", "Ma liste de noël pour 2026", LocalDate.of(2026, 12, 25),
                ThemeEnum.CHRISTMAS, michel);
        wishlist1.getSharedWithUsers().addAll(Set.of(guest1, guest2));
        this.wishlistRepository.save(wishlist1);

        GiftEntity gift1 = new GiftEntity("Chapeau", "Pointu", "https://www.chapeaupointu.fr", 12.50,
                DesireLevel.LEVEL3, wishlist1);
        GiftEntity gift2 = new GiftEntity("Bédé", "Franco-Belge, relativement drôle", "https://www.mabede.fr/bd", 18.,
                DesireLevel.LEVEL2, wishlist1);
        GiftEntity gift3 = new GiftEntity("Petite voiture", "Rouge, elle va vite",
                "https://www.majorette.fr/voiture-rouge", 8.99, DesireLevel.LEVEL5, wishlist1);
        gift1.setBookedByUser(guest2);
        gift1.setBooked(true);
        gift3.setBookedByUser(guest1);
        gift3.setBooked(true);
        this.giftRepository.save(gift1);
        this.giftRepository.save(gift2);
        this.giftRepository.save(gift3);

        wishlist1.getGifts().addAll(Set.of(gift1, gift2, gift3));

        this.wishlistRepository.save(wishlist1);
    }

}
