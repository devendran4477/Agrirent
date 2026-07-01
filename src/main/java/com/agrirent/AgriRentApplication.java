package com.agrirent;

import com.agrirent.model.Equipment;
import com.agrirent.model.Rental;
import com.agrirent.model.User;
import com.agrirent.repository.EquipmentRepository;
import com.agrirent.repository.RentalRepository;
import com.agrirent.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDate;
import java.util.List;

@SpringBootApplication
@RequiredArgsConstructor
@Profile("dev")
public class AgriRentApplication implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AgriRentApplication.class);

    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final RentalRepository rentalRepository;
    private final PasswordEncoder passwordEncoder;

    public static void main(String[] args) {
        SpringApplication.run(AgriRentApplication.class, args);
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0 || equipmentRepository.count() > 0) return;

        // Create users
        User u1 = userRepository.save(User.builder().username("rajesh_farmer").email("rajesh@farm.com").passwordHash(passwordEncoder.encode("password123")).userType("farmer").phone("+91-98765-43210").upiId("rajesh@paytm").address("Village Thanjavur, Tamil Nadu").build());
        User u2 = userRepository.save(User.builder().username("priya_agri").email("priya@agribiz.com").passwordHash(passwordEncoder.encode("password123")).userType("business").phone("+91-87654-32109").upiId("priya@gpay").address("Anna Nagar, Coimbatore, Tamil Nadu").build());
        User u3 = userRepository.save(User.builder().username("amit_ranch").email("amit@ranch.com").passwordHash(passwordEncoder.encode("password123")).userType("farmer").phone("+91-76543-21098").upiId("amit@phonepe").address("Erode District, Tamil Nadu").build());
        User u4 = userRepository.save(User.builder().username("sunita_coop").email("sunita@coop.com").passwordHash(passwordEncoder.encode("password123")).userType("business").phone("+91-65432-10987").upiId("sunita@paytm").address("Koyambedu Market, Chennai, Tamil Nadu").build());
        User u5 = userRepository.save(User.builder().username("vikram_fields").email("vikram@fields.com").passwordHash(passwordEncoder.encode("password123")).userType("farmer").phone("+91-54321-09876").upiId("vikram@gpay").address("Salem District, Tamil Nadu").build());

        // Create equipment
        List<Equipment> equipmentList = List.of(
            Equipment.builder().name("John Deere 5075E Tractor").category("tractor").description("Versatile utility tractor perfect for various farm tasks").dailyRate(150.0).condition("excellent").location("Thanjavur, Tamil Nadu").ownerContact("+91-98765-43210").imageUrl("/images.jpg").owner(u1).build(),
            Equipment.builder().name("Case IH Axial-Flow 250 Combine").category("harvester").description("High-capacity combine harvester for grain crops").dailyRate(400.0).condition("good").location("Coimbatore, Tamil Nadu").ownerContact("+91-87654-32109").imageUrl("/images.jpg").owner(u2).build(),
            Equipment.builder().name("New Holland T6.165 Tractor").category("tractor").description("Mid-range tractor with advanced hydraulics").dailyRate(180.0).condition("excellent").location("Erode, Tamil Nadu").ownerContact("+91-76543-21098").imageUrl("/images.jpg").owner(u3).build(),
            Equipment.builder().name("Kubota M7-172 Tractor").category("tractor").description("Premium tractor with GPS guidance system").dailyRate(200.0).condition("excellent").location("Chennai, Tamil Nadu").ownerContact("+91-65432-10987").imageUrl("/images.jpg").owner(u4).build(),
            Equipment.builder().name("Massey Ferguson 1840 Baler").category("baler").description("Square baler for hay and straw production").dailyRate(120.0).condition("good").location("Salem, Tamil Nadu").ownerContact("+91-54321-09876").imageUrl("/images.jpg").owner(u5).build(),
            Equipment.builder().name("Fendt 936 Vario Tractor").category("tractor").description("High-horsepower tractor for heavy-duty operations").dailyRate(250.0).condition("excellent").location("Madurai, Tamil Nadu").ownerContact("+91-98765-43210").imageUrl("/images.jpg").owner(u1).build(),
            Equipment.builder().name("Claas Lexion 760 Combine").category("harvester").description("Advanced combine with intelligent systems").dailyRate(450.0).condition("excellent").location("Trichy, Tamil Nadu").ownerContact("+91-87654-32109").imageUrl("/images.jpg").owner(u2).build(),
            Equipment.builder().name("Versatile 375 4WD Tractor").category("tractor").description("Four-wheel drive tractor for large operations").dailyRate(300.0).condition("good").location("Tirunelveli, Tamil Nadu").ownerContact("+91-76543-21098").imageUrl("/images.jpg").owner(u3).build(),
            Equipment.builder().name("Krone Big X 580 Forage Harvester").category("harvester").description("Self-propelled forage harvester for silage").dailyRate(350.0).condition("good").location("Vellore, Tamil Nadu").ownerContact("+91-65432-10987").imageUrl("/images.jpg").owner(u4).build(),
            Equipment.builder().name("Lemken Rubin 10 Cultivator").category("cultivator").description("Heavy-duty cultivator for soil preparation").dailyRate(80.0).condition("good").location("Dindigul, Tamil Nadu").ownerContact("+91-54321-09876").imageUrl("/images.jpg").owner(u5).build(),
            Equipment.builder().name("Amazone Centaur 6001 Planter").category("planter").description("Precision planter for row crops").dailyRate(100.0).condition("excellent").location("Karur, Tamil Nadu").ownerContact("+91-98765-43210").imageUrl("/images.jpg").owner(u1).build(),
            Equipment.builder().name("Horsch Pronto 9 DC Drill").category("drill").description("Direct seeding drill with fertilizer placement").dailyRate(90.0).condition("good").location("Namakkal, Tamil Nadu").ownerContact("+91-87654-32109").imageUrl("/images.jpg").owner(u2).build(),
            Equipment.builder().name("Grimme Varitron 470 Harvester").category("harvester").description("Potato harvester with cleaning system").dailyRate(280.0).condition("excellent").location("Cuddalore, Tamil Nadu").ownerContact("+91-76543-21098").imageUrl("/images.jpg").owner(u3).build(),
            Equipment.builder().name("Kuhn Knight RA142 Spreader").category("spreader").description("Reel auger spreader for manure application").dailyRate(70.0).condition("fair").location("Kanchipuram, Tamil Nadu").ownerContact("+91-65432-10987").imageUrl("/images.jpg").owner(u4).build(),
            Equipment.builder().name("Challenger MT775E Tractor").category("tractor").description("Track tractor for reduced soil compaction").dailyRate(320.0).condition("excellent").location("Villupuram, Tamil Nadu").ownerContact("+91-54321-09876").imageUrl("/images.jpg").owner(u5).build()
        );
        List<Equipment> saved = equipmentRepository.saveAll(equipmentList);
        rentalRepository.saveAll(List.of(
            Rental.builder().equipment(saved.get(0)).renter(u2).startDate(LocalDate.now().minusDays(10)).endDate(LocalDate.now().minusDays(5)).totalCost(750.0).status("completed").paymentStatus("paid").paymentMethod("cash").build(),
            Rental.builder().equipment(saved.get(1)).renter(u3).startDate(LocalDate.now().minusDays(7)).endDate(LocalDate.now().plusDays(3)).totalCost(4000.0).status("active").paymentStatus("paid").paymentMethod("upi").build(),
            Rental.builder().equipment(saved.get(2)).renter(u4).startDate(LocalDate.now().plusDays(5)).endDate(LocalDate.now().plusDays(10)).totalCost(900.0).status("pending").paymentStatus("pending").paymentMethod("cash").build(),
            Rental.builder().equipment(saved.get(3)).renter(u5).startDate(LocalDate.now().minusDays(15)).endDate(LocalDate.now().minusDays(10)).totalCost(1000.0).status("completed").paymentStatus("paid").paymentMethod("upi").build(),
            Rental.builder().equipment(saved.get(4)).renter(u1).startDate(LocalDate.now().minusDays(3)).endDate(LocalDate.now().plusDays(2)).totalCost(600.0).status("active").paymentStatus("paid").paymentMethod("cash").build()
        ));

        log.info("Sample data initialized!");
    }
}
