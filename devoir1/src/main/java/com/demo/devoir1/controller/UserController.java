package com.demo.devoir1.controller;

import com.demo.devoir1.dao.*;
import com.demo.devoir1.model.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
import java.util.Map;
import static com.demo.devoir1.controller.ApiException.*;
import static com.demo.devoir1.controller.ListResponse.pagination;
import org.springframework.transaction.annotation.Transactional;
import org.hibernate.validator.constraints.URL;
import java.time.Instant;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/users")
public class UserController {
    @Autowired UserDao userDao;
    @Autowired ModelDao modelDao;
    @Autowired EvaluationDao evaluationDao;

    record UserPreview(String id, String title, String firstName, String lastName, String picture) {
        UserPreview(User u) {
            this(u.getId(), u.getTitle(), u.getFirstName(), u.getLastName(), u.getPicture());
        }
    }

    record LocationDto(@Size(min=5,max=100) String street, @Size(min=2,max=30) String city,
                       @Size(min=2,max=30) String state, @Size(min=2,max=30) String country,
                       @Pattern(regexp="[+-]((0?[0-9]|1[0-7]):[0-5][0-9]|18:00)") String timezone) {}

    record UserFull(String id, String title, String firstName, String lastName, String email,
                    String organization, LocalDate dateOfBirth, Instant registerDate, String phone,
                    String picture, LocationDto location) {
        UserFull(User u) {
            this(u.getId(), u.getTitle(), u.getFirstName(), u.getLastName(), u.getEmail(),
                 u.getOrganization(), u.getDateOfBirth(), u.getRegisterDate(), u.getPhone(),
                 u.getPicture(), toDto(u.getLocation()));
        }
    }

    private static LocationDto toDto(Location l) {
        if (l == null) return null;
        return new LocationDto(l.getStreet(), l.getCity(), l.getState(), l.getCountry(), l.getTimezone());
    }

    record UserCreate(@NotBlank @Size(min=2,max=50) String firstName,
                      @NotBlank @Size(min=2,max=50) String lastName,
                      @NotBlank @Email String email,
                      @Pattern(regexp="mr|miss|dr|") String title,
                      @Size(min=2,max=100) String organization,
                      @PastOrPresent LocalDate dateOfBirth, String phone,
                      @URL @Size(min=1) String picture, @Valid LocationDto location) {}

    // email ne figure pas ici. Toute clé inconnue est refusée.
    record UserUpdate(@Size(min=2,max=50) String firstName, @Size(min=2,max=50) String lastName,
                      @Pattern(regexp="mr|miss|dr|") String title,
                      @Size(min=2,max=100) String organization,
                      @PastOrPresent LocalDate dateOfBirth, String phone,
                      @URL @Size(min=1) String picture, @Valid LocationDto location) {}

    @GetMapping
    public ListResponse<UserPreview> usersList(@RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="20") int limit) {
        return new ListResponse<>(userDao.findAll(pagination(page, limit, "registerDate"))
                .map(UserPreview::new));
    }

    @GetMapping("/{id}")
    public UserFull getUser(@PathVariable String id) {
        return new UserFull(findUser(id));
    }

    private User findUser(String id) {
        return userDao.findById(checkId(id)).orElseThrow(ApiException::notFound);
    }

    @PostMapping
    public ResponseEntity<UserFull> createUser(@Valid @RequestBody UserCreate input) {
        checkBirth(input.dateOfBirth());
        User u = new User();
        u.setFirstName(input.firstName());
        u.setLastName(input.lastName());
        u.setEmail(input.email());
        u.setTitle(input.title());
        u.setOrganization(input.organization());
        u.setDateOfBirth(input.dateOfBirth());
        u.setPhone(input.phone());
        u.setPicture(input.picture());
        if (input.location() != null) updateLocation(u, input.location());
        userDao.save(u);
        return ResponseEntity.created(URI.create("/api/users/" + u.getId())).body(new UserFull(u));
    }

    @PatchMapping("/{id}")
    public UserFull updateUser(@PathVariable String id, @Valid @RequestBody UserUpdate input) {
        User u = findUser(id);
        checkBirth(input.dateOfBirth());
        if (input.firstName() != null) u.setFirstName(input.firstName());
        if (input.lastName() != null) u.setLastName(input.lastName());
        if (u.getFirstName().isBlank() || u.getLastName().isBlank()) throw badBody();
        if (input.title() != null) u.setTitle(input.title());
        if (input.organization() != null) u.setOrganization(input.organization());
        if (input.dateOfBirth() != null) u.setDateOfBirth(input.dateOfBirth());
        if (input.phone() != null) u.setPhone(input.phone());
        if (input.picture() != null) u.setPicture(input.picture());
        if (input.location() != null) updateLocation(u, input.location());
        return new UserFull(userDao.save(u));
    }

    private void checkBirth(LocalDate birth) {
        if (birth != null && birth.isBefore(LocalDate.of(1900, 1, 1))) throw badBody();
    }

    private void updateLocation(User u, LocationDto input) {
        if (u.getLocation() == null) u.setLocation(new Location());
        Location location = u.getLocation();
        if (input.street() != null) location.setStreet(input.street());
        if (input.city() != null) location.setCity(input.city());
        if (input.country() != null) location.setCountry(input.country());
        if (input.state() != null) location.setState(input.state());
        if (input.timezone() != null) location.setTimezone(input.timezone());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public Map<String,String> deleteUser(@PathVariable String id) {
        User u = findUser(id);
        // Supprimer les références avant les modèles et leur propriétaire.
        evaluationDao.deleteByAuthor_Id(u.getId());
        for (Model m : modelDao.findByOwner_Id(u.getId())) {
            evaluationDao.deleteByModel_Id(m.getId());
            modelDao.delete(m);
        }
        userDao.delete(u);
        return Map.of("id", u.getId());
    }
}
