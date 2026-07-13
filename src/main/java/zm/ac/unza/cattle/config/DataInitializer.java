package zm.ac.unza.cattle.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import zm.ac.unza.cattle.entity.Cattle;
import zm.ac.unza.cattle.entity.Farm;
import zm.ac.unza.cattle.entity.User;
import zm.ac.unza.cattle.repository.CattleRepository;
import zm.ac.unza.cattle.repository.FarmRepository;
import zm.ac.unza.cattle.repository.UserRepository;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CattleRepository cattleRepository;
    private final FarmRepository farmRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return;
        List<User> users = seedUsers();
        List<Farm> farms = seedFarms(users);
        seedCattle(users.get(0), farms);
    }

    private List<User> seedUsers() {
        List<User> users = List.of(
            User.builder().username("admin").password(passwordEncoder.encode("admin123")).role(User.Role.ADMIN).build(),
            User.builder().username("researcher").password(passwordEncoder.encode("research123")).role(User.Role.USER).build(),
            User.builder().username("mwanza").password(passwordEncoder.encode("mwanza123")).role(User.Role.FARM_OWNER).build(),
            User.builder().username("banda").password(passwordEncoder.encode("banda123")).role(User.Role.FARM_OWNER).build()
        );
        users = userRepository.saveAll(users);
        log.info("Seeded {} users", users.size());
        return users;
    }

    private List<Farm> seedFarms(List<User> users) {
        User admin = users.get(0);
        User mwanza = users.get(2);
        User banda = users.get(3);

        List<Farm> farms = List.of(
            Farm.builder()
                .name("Mwanza Cattle Ranch")
                .owner(mwanza)
                .ownerName("Joseph Mwanza")
                .ownerPhone("+260 97 1234567")
                .ownerEmail("joseph.mwanza@ranch.zm")
                .address("Plot 12, Great East Road, Lusaka, Zambia")
                .latitude(-15.3875).longitude(28.3228)
                .farmSizeHectares(450.0)
                .notes("Mixed cattle farm, specialising in Brahman and Hereford breeds")
                .build(),
            Farm.builder()
                .name("UNZA Research Farm")
                .owner(admin)
                .ownerName("Dr. Chanda Phiri")
                .ownerPhone("+260 97 9876543")
                .ownerEmail("research.farm@unza.zm")
                .address("University of Zambia, Kafue Road, Lusaka, Zambia")
                .latitude(-15.4138).longitude(28.3136)
                .farmSizeHectares(120.0)
                .notes("Academic research farm for animal science studies")
                .build(),
            Farm.builder()
                .name("Banda Dairy Farm")
                .owner(banda)
                .ownerName("Grace Banda")
                .ownerPhone("+260 96 5551234")
                .ownerEmail("grace.banda@dairy.zm")
                .address("Chisamba, Central Province, Zambia")
                .latitude(-14.8745).longitude(28.3728)
                .farmSizeHectares(200.0)
                .notes("Dairy specialisation, primarily Holstein cattle")
                .build(),
            Farm.builder()
                .name("Mazabuka Southern Ranch")
                .owner(mwanza)
                .ownerName("Joseph Mwanza")
                .ownerPhone("+260 97 1234567")
                .ownerEmail("joseph.mwanza@ranch.zm")
                .address("Mazabuka, Southern Province, Zambia")
                .latitude(-15.8561).longitude(27.7604)
                .farmSizeHectares(680.0)
                .notes("Large beef production ranch in the Southern Province")
                .build()
        );
        farms = farmRepository.saveAll(farms);
        log.info("Seeded {} farms", farms.size());
        return farms;
    }

    private void seedCattle(User admin, List<Farm> farms) {
        Farm mwanzaRanch = farms.get(0);
        Farm unzaFarm = farms.get(1);
        Farm bandaDairy = farms.get(2);
        Farm mazabuka = farms.get(3);

        List<Cattle> cattle = List.of(
            Cattle.builder()
                .cattleId("CATTLE-SAMPLE-001").owner("Joseph Mwanza")
                .dateOfBirth(LocalDate.of(2020, 3, 12))
                .gender(Cattle.Gender.FEMALE).color("Brown & White")
                .weightKg(420.0).breed("Brahman").hornStatus(Cattle.HornStatus.HORNED)
                .farmLocation("Lusaka, Zambia").farm(mwanzaRanch)
                .notes("Healthy, regular checkups").registeredBy(admin).build(),
            Cattle.builder()
                .cattleId("CATTLE-SAMPLE-002").owner("UNZA Research")
                .dateOfBirth(LocalDate.of(2019, 7, 22))
                .gender(Cattle.Gender.MALE).color("Black")
                .weightKg(560.0).breed("Angus").hornStatus(Cattle.HornStatus.POLLED)
                .farmLocation("Kafue, Zambia").farm(unzaFarm)
                .notes("Research specimen, vaccinations up to date").registeredBy(admin).build(),
            Cattle.builder()
                .cattleId("CATTLE-SAMPLE-003").owner("Grace Banda")
                .dateOfBirth(LocalDate.of(2021, 11, 4))
                .gender(Cattle.Gender.FEMALE).color("White")
                .weightKg(380.0).breed("Holstein").hornStatus(Cattle.HornStatus.POLLED)
                .farmLocation("Chisamba, Zambia").farm(bandaDairy)
                .notes("Dairy cow, high milk yield").registeredBy(admin).build(),
            Cattle.builder()
                .cattleId("CATTLE-SAMPLE-004").owner("Joseph Mwanza")
                .dateOfBirth(LocalDate.of(2018, 5, 18))
                .gender(Cattle.Gender.MALE).color("Red & White")
                .weightKg(610.0).breed("Hereford").hornStatus(Cattle.HornStatus.HORNED)
                .farmLocation("Lusaka, Zambia").farm(mwanzaRanch)
                .notes("Stud bull").registeredBy(admin).build(),
            Cattle.builder()
                .cattleId("CATTLE-SAMPLE-005").owner("Joseph Mwanza")
                .dateOfBirth(LocalDate.of(2022, 2, 28))
                .gender(Cattle.Gender.FEMALE).color("Tawny")
                .weightKg(290.0).breed("Zebu").hornStatus(Cattle.HornStatus.HORNED)
                .farmLocation("Mazabuka, Zambia").farm(mazabuka)
                .notes("Young heifer").registeredBy(admin).build()
        );
        cattleRepository.saveAll(cattle);
        log.info("Seeded {} cattle records", cattle.size());
    }
}
