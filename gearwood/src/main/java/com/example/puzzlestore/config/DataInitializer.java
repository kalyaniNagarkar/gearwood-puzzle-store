package com.example.puzzlestore.config;

import com.example.puzzlestore.entity.*;
import com.example.puzzlestore.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ManufacturerRepository manufacturerRepository;
    private final ProductRepository productRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedRoles();
        seedUsers();
        seedManufacturers();
        seedProducts();
    }

    private void seedRoles() {
        if (roleRepository.count() == 0) {
            roleRepository.save(new Role("CUSTOMER"));
            roleRepository.save(new Role("ADMIN"));
        }
    }

    private void seedUsers() {
        if (!userRepository.existsByEmail("admin.user@gmail.com")) {
            Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
            User admin = new User();
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setEmail("admin.user@gmail.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(adminRole);
            userRepository.save(admin);
        }
        if (!userRepository.existsByEmail("customer@example.com")) {
            Role customerRole = roleRepository.findByName("CUSTOMER").orElseThrow();
            User customer = new User();
            customer.setFirstName("Jane");
            customer.setLastName("Smith");
            customer.setEmail("customer@example.com");
            customer.setPassword(passwordEncoder.encode("password123"));
            customer.setRole(customerRole);
            userRepository.save(customer);
        }
    }

    private void seedManufacturers() {
        if (manufacturerRepository.count() == 0) {
            manufacturerRepository.save(new Manufacturer("TimberTech Models", "123 Maple St, Denver, CO 80202", "contact@timbertechmodels.com", "303-555-0141"));
            manufacturerRepository.save(new Manufacturer("Ironwood Creations", "456 Oak Ave, Chicago, IL 60607", "info@ironwoodcreations.com", "312-555-0182"));
            manufacturerRepository.save(new Manufacturer("NordicCraft", "789 Fjord Rd, Seattle, WA 98101", "support@nordiccraft.com", "206-555-0193"));
            manufacturerRepository.save(new Manufacturer("Orbital Labs", "101 Space Park Dr, Houston, TX 77058", "hello@orbitallabs.com", "713-555-0114"));
            manufacturerRepository.save(new Manufacturer("Skyline Structures", "202 Tower Blvd, New York, NY 10001", "info@skylinestructures.com", "212-555-0155"));
            manufacturerRepository.save(new Manufacturer("ArcaneWorks", "303 Mystic Lane, Portland, OR 97201", "orders@arcaneworks.com", "503-555-0176"));
            manufacturerRepository.save(new Manufacturer("LumaScenes", "404 Glow Ave, Austin, TX 78701", "hello@lumascenes.com", "512-555-0197"));
        }
    }

    private void seedProducts() {
        if (productRepository.count() == 0) {
            Manufacturer timberTech = mfr("TimberTech Models");
            Manufacturer ironwood = mfr("Ironwood Creations");
            Manufacturer nordic = mfr("NordicCraft");
            Manufacturer orbital = mfr("Orbital Labs");
            Manufacturer skyline = mfr("Skyline Structures");
            Manufacturer arcane = mfr("ArcaneWorks");
            Manufacturer luma = mfr("LumaScenes");

            addProduct("P1001","Luminous Globe 3D Wooden Puzzle", timberTech, 180, Difficulty.MEDIUM, Category.MECHANICAL, "59.99",
                "Rotating wooden globe with gears and warm LED lighting for display.",
                "A beautifully engineered wooden globe featuring a visible gear system that powers smooth rotation. The integrated LED lighting adds a warm ambient glow, making it both a mechanical marvel and a decorative centerpiece for any room.");
            addProduct("P1002","Steam Engine Mechanical 3D Wooden Puzzle", ironwood, 320, Difficulty.HARD, Category.MECHANICAL, "64.99",
                "Detailed steam engine model with moving pistons and crankshaft parts.",
                "This detailed wooden model recreates the power of a vintage steam locomotive with fully visible pistons and crankshaft movement. Designed for advanced builders, it offers a rewarding assembly experience and a striking mechanical display.");
            addProduct("P1003","Pendulum Clock Wooden Mechanical Puzzle", skyline, 275, Difficulty.MEDIUM, Category.MECHANICAL, "54.99",
                "Functional pendulum clock with exposed gear train and escapement mechanism.",
                "Assemble a fully functional pendulum clock from precision-cut wooden pieces. The visible gear train and escapement mechanism reveal the inner workings of timekeeping in a beautiful display piece that actually keeps time.");
            addProduct("P1004","Skyrail Marble Run", timberTech, 210, Difficulty.MEDIUM, Category.MECHANICAL, "49.99",
                "Elevated marble run with helical tracks, lifts, and switching gates.",
                "Engineer an elevated marble highway featuring helical descents, motorized lifts, and switching track gates. Watch marbles navigate the complex wooden infrastructure in a mesmerizing display of gravity and motion.");
            addProduct("P1005","Velocity Racer Car", ironwood, 95, Difficulty.EASY, Category.MECHANICAL, "39.99",
                "Streamlined wooden race car with rubber-band powered drivetrain.",
                "Build a sleek wooden race car powered by a rubber-band drivetrain. Simple enough for beginners yet satisfying to assemble, this model captures classic racing aesthetics while demonstrating basic mechanical energy principles.");
            addProduct("P1006","Nordic Dragon Longship", nordic, 265, Difficulty.MEDIUM, Category.HISTORICAL, "59.99",
                "Viking longship model with carved dragon prow and woven sail detail.",
                "Reconstruct a fearsome Viking longship complete with an intricately carved dragon prow and detailed woven sail. This historically inspired model celebrates Norse maritime engineering and craftsmanship.");
            addProduct("P1007","Seahaven Barque", nordic, 380, Difficulty.HARD, Category.NAUTICAL, "64.99",
                "Three-masted barque with rigging, ratlines, and working block-and-tackle.",
                "Construct a fully rigged three-masted barque with cotton thread rigging, rope-ladder ratlines, and working block-and-tackle systems. A serious undertaking for experienced builders seeking an authentic tall ship model.");
            addProduct("P1008","Sailing Ship Model 3D Wooden Puzzle", ironwood, 330, Difficulty.HARD, Category.HISTORICAL, "69.99",
                "Classic tall ship with full sail rigging and detailed hull planking.",
                "Assemble a classic tall ship featuring individually planked hull sections and a complete sail and rigging system. This highly detailed model rewards patient builders with an impressive historical sailing vessel.");
            addProduct("P1009","Harbor Tugboat", timberTech, 155, Difficulty.EASY, Category.NAUTICAL, "42.99",
                "Sturdy harbor tugboat model with working propeller and detailed wheelhouse.",
                "Build a classic harbor tugboat complete with a working propeller mechanism and fully detailed wheelhouse interior. A satisfying entry-level nautical model with authentic working features.");
            addProduct("P1010","Orbital Explorer Shuttle", orbital, 290, Difficulty.HARD, Category.SCI_FI, "74.99",
                "Space shuttle replica with deployable cargo bay doors and robotic arm.",
                "Assemble a detailed space shuttle replica featuring deployable cargo bay doors, a poseable robotic arm, and authentic NASA-inspired livery. A challenging and rewarding build celebrating human space exploration.");
            addProduct("P1011","Galactic Rover", orbital, 195, Difficulty.MEDIUM, Category.SCI_FI, "57.99",
                "Mars rover model with articulating suspension and rotating solar panels.",
                "Build a Mars-inspired exploration rover with a fully articulating rocker-bogie suspension system and rotating solar panels. This scientifically inspired model captures the engineering ingenuity behind real planetary rovers.");
            addProduct("P1012","Dragonfire Siege Engine", arcane, 240, Difficulty.MEDIUM, Category.FANTASY, "52.99",
                "Fantasy trebuchet siege weapon with launching mechanism and dragon motifs.",
                "Assemble a fantasy-themed trebuchet siege engine featuring a functional launching mechanism and ornate dragon carvings throughout. This imaginative model blends medieval engineering with high fantasy aesthetics.");
            addProduct("P1013","Arcane Codex Box", arcane, 175, Difficulty.MEDIUM, Category.FANTASY, "48.99",
                "Puzzle box styled as an ancient spellbook with hidden compartment.",
                "Construct an enigmatic puzzle box designed to resemble an ancient spellbook. Hidden locking mechanisms and secret compartments make this a functional mystery to solve as well as a striking display piece.");
            addProduct("P1014","Grand Windmill Tower", skyline, 220, Difficulty.MEDIUM, Category.ARCHITECTURE, "51.99",
                "Dutch windmill model with rotating sails and working grain mill mechanism.",
                "Build a classic Dutch windmill with rotating sail blades and an authentic working grain mill mechanism inside the tower. A charming architectural model that celebrates centuries of wind-powered engineering.");
            addProduct("P1015","Parisian Clock Tower", skyline, 305, Difficulty.HARD, Category.ARCHITECTURE, "58.99",
                "Ornate French clock tower with animated clock face and bell mechanism.",
                "Reconstruct an ornate Parisian clock tower complete with an animated clock face that tracks real time and a bell-strike mechanism. An architecturally detailed model that celebrates French Belle Époque design.");
            addProduct("P1016","Skyline Observation Tower", skyline, 185, Difficulty.MEDIUM, Category.ARCHITECTURE, "49.99",
                "Modern observation tower with enclosed viewing deck and elevator simulation.",
                "Assemble a contemporary observation tower featuring an enclosed glass-panel viewing deck and a simulated elevator mechanism. Clean modern lines and precision engineering make this a striking display piece.");
            addProduct("P1017","Melody Music Box", luma, 120, Difficulty.EASY, Category.DECORATIVE, "44.99",
                "Hand-cranked music box with visible pin cylinder and resonating comb.",
                "Build a charming hand-cranked music box with a fully visible pin cylinder and metal resonating comb. Crank the handle to play a short melody while watching the elegant mechanical music-making process in action.");
            addProduct("P1018","Mechanical Butterfly Display", luma, 85, Difficulty.EASY, Category.DECORATIVE, "39.99",
                "Kinetic butterfly sculpture with cam-driven wing motion for desk display.",
                "Assemble a graceful kinetic butterfly sculpture driven by a cam-and-linkage mechanism that creates lifelike wing movement. A delightful desktop display that brings gentle mechanical motion to any space.");
            addProduct("P1019","Vintage Camera Model", luma, 165, Difficulty.MEDIUM, Category.DECORATIVE, "46.99",
                "Replica vintage rangefinder camera with working shutter and lens bellows.",
                "Construct a beautifully detailed replica of a vintage rangefinder camera featuring a working shutter mechanism and extending lens bellows. A nostalgic tribute to classic photographic craftsmanship.");
            addProduct("P1020","Illuminated Book Nook Diorama", luma, 230, Difficulty.MEDIUM, Category.DECORATIVE, "55.99",
                "Fantasy library scene diorama with LED lighting and tiny bookshelf details.",
                "Build a magical fantasy library scene designed to sit between books on a shelf. Integrated LED lighting illuminates tiny hand-crafted details including miniature book spines, a spiral staircase, and hidden reading nooks.");
            addProduct("P1021","Atlas Airship", orbital, 310, Difficulty.HARD, Category.SCI_FI, "67.99",
                "Steampunk airship with spinning propellers and detailed gondola interior.",
                "Assemble a magnificent steampunk airship featuring spinning propeller arrays, a detailed gondola interior with navigational instruments, and an ornate gas envelope structure. A fantasy engineering masterpiece.");
            addProduct("P1022","Summit Cable Car", skyline, 140, Difficulty.EASY, Category.ARCHITECTURE, "43.99",
                "Alpine cable car system with working pulley mechanism and two cabins.",
                "Build an alpine cable car system with a working pulley-and-cable mechanism that shuttles two wooden cabins between stations. A charming mechanical model celebrating mountain transportation engineering.");
            addProduct("P1023","Runekeeper Treasure Chest", arcane, 195, Difficulty.MEDIUM, Category.FANTASY, "50.99",
                "Ornate locking chest with rune-activated multi-stage locking mechanism.",
                "Construct an ornate treasure chest featuring a multi-stage locking mechanism activated by positioning decorative rune tiles in the correct sequence. A beautifully crafted functional puzzle box with fantasy flair.");
            addProduct("P1024","Midnight Planetarium", luma, 260, Difficulty.MEDIUM, Category.DECORATIVE, "56.99",
                "Orrery-style planetarium with rotating planets and star projection dome.",
                "Assemble a stunning orrery-style planetarium that mechanically rotates planetary models around a central sun. The included star projection dome creates a magical nighttime astronomy display when lit from within.");
            addProduct("P1025","Coastal Lighthouse", timberTech, 170, Difficulty.MEDIUM, Category.NAUTICAL, "47.99",
                "Classic lighthouse model with rotating Fresnel lens and LED beacon.",
                "Build a classic coastal lighthouse complete with a rotating Fresnel-style lens assembly and an LED beacon light. Coastal details including a wraparound gallery and lantern room make this a charming nautical display.");
            addProduct("P1026","Siege Ram Cart", ironwood, 215, Difficulty.MEDIUM, Category.HISTORICAL, "53.99",
                "Medieval battering ram cart with working ram swing and protective roof.",
                "Construct a medieval siege battering ram cart featuring a functional swinging ram mechanism suspended beneath a protective wooden roof. An authentic recreation of classic siege warfare engineering.");
            addProduct("P1027","Polar Research Submarine", orbital, 340, Difficulty.HARD, Category.SCI_FI, "68.99",
                "Deep-sea research submarine with opening hatch and detailed interior.",
                "Assemble a detailed polar research submarine featuring an opening command hatch, fully detailed interior compartments, and external sensor arrays. A challenging build celebrating oceanic exploration technology.");
            addProduct("P1028","Valewood Carousel", luma, 285, Difficulty.MEDIUM, Category.DECORATIVE, "58.99",
                "Ornate carousel with hand-painted horses and working rotation mechanism.",
                "Build a beautifully ornate carousel featuring individually carved and hand-painted horses suspended from a central rotation mechanism with decorative canopy. A whimsical display piece that evokes the magic of a fairground.");
            addProduct("P1029","Longbow Ballista Tower", arcane, 255, Difficulty.HARD, Category.FANTASY, "61.99",
                "Fantasy siege tower with working ballista and rotating targeting platform.",
                "Construct a towering fantasy ballista siege platform with a functional bolt-launching mechanism and a fully rotating targeting platform. Detailed fantasy stonework carvings and defensive battlements complete the design.");
            addProduct("P1030","Heritage Tram", nordic, 200, Difficulty.MEDIUM, Category.HISTORICAL, "52.49",
                "Classic city tram model with working trolley pole and sliding doors.",
                "Assemble a nostalgic city tram model featuring a working spring-loaded trolley pole, sliding passenger doors, and authentic period livery details. A charming tribute to the golden age of urban rail transit.");
        }
    }

    private Manufacturer mfr(String name) {
        return manufacturerRepository.findByName(name).orElseThrow(() -> new RuntimeException("Manufacturer not found: " + name));
    }

    private void addProduct(String code, String name, Manufacturer mfr, int pieces,
                             Difficulty difficulty, Category category, String price,
                             String shortDesc, String longDesc) {
        if (!productRepository.existsByProductCode(code)) {
            Product p = new Product();
            p.setProductCode(code);
            p.setName(name);
            p.setManufacturer(mfr);
            p.setNumberOfPieces(pieces);
            p.setDifficulty(difficulty);
            p.setCategory(category);
            p.setPrice(new BigDecimal(price));
            p.setShortDescription(shortDesc);
            p.setLongDescription(longDesc);
            p.setActive(true);
            p.setAcquiredDate(LocalDate.now());
            productRepository.save(p);
        }
    }
}
