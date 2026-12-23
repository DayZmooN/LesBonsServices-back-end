package com.example.lesbonsservices.configuration;

import com.example.lesbonsservices.model.Professional;
import com.example.lesbonsservices.model.Service;
import com.example.lesbonsservices.model.User;
import com.example.lesbonsservices.model.enums.RoleEnum;
import com.example.lesbonsservices.repository.CategoryRepository;
import com.example.lesbonsservices.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Professionnels fictifs pour les essais, uniquement avec le profil "demo".
 * Ne jamais activer ce profil en production : le mot de passe ci-dessous est public.
 */
@Component
@Profile("demo")
public class DemoDataLoader implements CommandLineRunner {

    static final String DEMO_PASSWORD = "Demo-LBS-2026";

    private final UserRepository users;
    private final CategoryRepository categories;
    private final PasswordEncoder encoder;

    public DemoDataLoader(UserRepository users, CategoryRepository categories, PasswordEncoder encoder) {
        this.users = users;
        this.categories = categories;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        add("menage@demo.test", "Net'Lyon (démo)", "Ménage régulier et grand nettoyage.", "Ménage", "Ménage 2 h", 120, "48.00");
        add("jardin@demo.test", "Les Jardins du Rhône (démo)", "Tonte et taille de haies.", "Jardinage", "Tonte de pelouse", 60, "35.00");
        add("bricolage@demo.test", "Atelier Croix-Rousse (démo)", "Montage de meubles et petites réparations.", "Bricolage", "Montage de meuble", 90, "55.00");
    }

    private void add(String email, String business, String description, String categoryName,
                     String serviceName, int minutes, String price) {
        if (users.existsByEmail(email)) {
            return;
        }
        var category = categories.findAll().stream()
                .filter(c -> c.getName().equals(categoryName)).findFirst().orElseThrow();
        User user = new User();
        user.setEmail(email);
        user.setPassword(encoder.encode(DEMO_PASSWORD));
        user.setFirstName("Compte");
        user.setLastName("Démo");
        user.setPhone("0600000000");
        user.setRole(RoleEnum.PROFESSIONAL);

        Professional professional = new Professional();
        professional.setUser(user);
        professional.setBusinessName(business);
        professional.setDescription(description);
        professional.setCity("Lyon");
        professional.setPhone("0400000000");
        user.setProfessional(professional);

        Service service = new Service();
        service.setName(serviceName);
        service.setCategory(category);
        service.setDurationMinutes(minutes);
        service.setPrice(new BigDecimal(price));
        service.setProfessional(professional);
        professional.getServices().add(service);

        users.save(user);
    }
}
