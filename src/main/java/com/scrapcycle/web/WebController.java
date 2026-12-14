package com.scrapcycle.web;

import com.scrapcycle.model.*;
import com.scrapcycle.repository.*;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class WebController {

    private final UserRepository users;
    private final CategoryRepository categories;
    private final PickupRepository pickups;
    private final OrderRepository orders;
    private final PasswordEncoder encoder;

    public WebController(UserRepository users,
                         CategoryRepository categories,
                         PickupRepository pickups,
                         OrderRepository orders,
                         PasswordEncoder encoder) {
        this.users = users;
        this.categories = categories;
        this.pickups = pickups;
        this.orders = orders;
        this.encoder = encoder;
    }

    private AppUser current(HttpSession session) {
        return (AppUser) session.getAttribute("user");
    }

    @GetMapping("/")
    public String home(HttpSession session) {
        return current(session) == null
                ? "redirect:/login"
                : "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        return current(session) == null
                ? "login"
                : "redirect:/dashboard";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes flash) {

        AppUser user = users.findByEmailIgnoreCase(email.trim()).orElse(null);

        if (user == null || !user.isEnabled()
                || !encoder.matches(password, user.getPassword())) {

            flash.addFlashAttribute(
                    "error",
                    "Invalid email or password, or account disabled."
            );

            return "redirect:/login";
        }

        session.setAttribute("user", user);
        return "redirect:/dashboard";
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        return current(session) == null
                ? "register"
                : "redirect:/dashboard";
    }

    // Registration with Customer, Collector and Recycler roles
    @PostMapping("/register")
    public String register(@RequestParam @NotBlank String fullName,
                           @RequestParam @Email String email,
                           @RequestParam @Size(min = 6) String password,
                           @RequestParam(required = false) String phone,
                           @RequestParam Role role,
                           RedirectAttributes flash) {

        String normalized = email.trim().toLowerCase();

        if (users.existsByEmailIgnoreCase(normalized)) {
            flash.addFlashAttribute(
                    "error",
                    "This email is already registered."
            );
            return "redirect:/register";
        }

        if (role == Role.ADMIN) {
            flash.addFlashAttribute(
                    "error",
                    "Admin registration is not allowed."
            );
            return "redirect:/register";
        }

        AppUser user = users.save(new AppUser(
                fullName.trim(),
                normalized,
                encoder.encode(password),
                phone,
                role
        ));

        flash.addFlashAttribute(
                "success",
                "Account created. Please log in."
        );

        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session,
                            Model model,
                            @RequestParam(required = false) String denied) {

        AppUser user = current(session);

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        model.addAttribute(
                "categories",
                categories.findByActiveTrueOrderByNameAsc()
        );

        model.addAttribute(
                "message",
                denied == null
                        ? null
                        : "You do not have permission for that page."
        );

        List<PickupRequest> visible;

        switch (user.getRole()) {

            case CUSTOMER ->
                    visible = pickups.findByCustomerIdOrderByCreatedAtDesc(
                            user.getId()
                    );

            case COLLECTOR -> {
                List<PickupRequest> assigned =
                        pickups.findByCollectorIdOrderByCreatedAtDesc(
                                user.getId()
                        );

                List<PickupRequest> available =
                        pickups.findByStatusOrderByCreatedAtDesc(
                                PickupStatus.REQUESTED
                        );

                java.util.LinkedHashMap<Long, PickupRequest> combined =
                        new java.util.LinkedHashMap<>();

                available.forEach(p -> combined.put(p.getId(), p));
                assigned.forEach(p -> combined.put(p.getId(), p));

                visible = combined.values().stream().toList();
            }

            case RECYCLER ->
                    visible = pickups.findByStatusOrderByCreatedAtDesc(
                            PickupStatus.COLLECTED
                    );

            case ADMIN ->
                    visible = pickups.findAllByOrderByCreatedAtDesc();

            default -> visible = List.of();
        }

        model.addAttribute("pickups", visible);
        model.addAttribute("totalUsers", users.count());
        model.addAttribute("totalPickups", pickups.count());
        model.addAttribute(
                "requestedCount",
                pickups.countByStatus(PickupStatus.REQUESTED)
        );
        model.addAttribute(
                "collectedCount",
                pickups.countByStatus(PickupStatus.COLLECTED)
        );

        model.addAttribute(
                "myOrders",
                orders.findByRecyclerIdOrderByCreatedAtDesc(user.getId())
        );

        if (user.getRole() == Role.ADMIN) {
            model.addAttribute("allUsers", users.findAll());
            model.addAttribute(
                    "allOrders",
                    orders.findAllByOrderByCreatedAtDesc()
            );
        }

        return "dashboard";
    }

    @PostMapping("/pickups")
    public String createPickup(
            @RequestParam Long categoryId,
            @RequestParam @DecimalMin("0.1") BigDecimal quantityKg,
            @RequestParam @NotBlank String address,
            @RequestParam @FutureOrPresent LocalDate preferredDate,
            @RequestParam(required = false) String notes,
            HttpSession session,
            RedirectAttributes flash) {

        AppUser user = current(session);

        if (user.getRole() != Role.CUSTOMER) {
            return "redirect:/dashboard";
        }

        ScrapCategory category =
                categories.findById(categoryId).orElse(null);

        if (category == null || !category.isActive()) {
            flash.addFlashAttribute(
                    "error",
                    "Please select a valid scrap category."
            );
            return "redirect:/dashboard";
        }

        pickups.save(new PickupRequest(
                user,
                category,
                quantityKg,
                address.trim(),
                preferredDate,
                notes
        ));

        flash.addFlashAttribute(
                "success",
                "Pickup request submitted successfully."
        );

        return "redirect:/dashboard";
    }

    @PostMapping("/pickups/{id}/status")
    public String updatePickup(
            @PathVariable Long id,
            @RequestParam String status,
            HttpSession session,
            RedirectAttributes flash) {

        AppUser user = current(session);
        PickupRequest pickup = pickups.findById(id).orElse(null);

        if (pickup == null) {
            flash.addFlashAttribute("error", "Pickup not found.");
            return "redirect:/dashboard";
        }

        try {
            PickupStatus next = PickupStatus.valueOf(status);

            if (user.getRole() == Role.ADMIN) {

                pickup.setStatus(next);

                if (next == PickupStatus.ACCEPTED
                        && pickup.getCollector() == null) {
                    pickup.setCollector(user);
                }

            } else if (user.getRole() == Role.COLLECTOR) {

                if (pickup.getCollector() != null
                        && !pickup.getCollector().getId().equals(user.getId())) {
                    throw new IllegalStateException(
                            "This pickup is assigned to another collector."
                    );
                }

                boolean valid =
                        (pickup.getStatus() == PickupStatus.REQUESTED
                                && (next == PickupStatus.ACCEPTED
                                || next == PickupStatus.CANCELLED))
                                ||
                                (pickup.getStatus() == PickupStatus.ACCEPTED
                                        && (next == PickupStatus.PICKED_UP
                                        || next == PickupStatus.CANCELLED))
                                ||
                                (pickup.getStatus() == PickupStatus.PICKED_UP
                                        && next == PickupStatus.COLLECTED);

                if (!valid) {
                    throw new IllegalStateException(
                            "This status change is not allowed."
                    );
                }

                if (next == PickupStatus.ACCEPTED) {
                    pickup.setCollector(user);
                }

                pickup.setStatus(next);

            } else {
                throw new IllegalStateException(
                        "You do not have permission to update pickups."
                );
            }

            pickups.save(pickup);

            flash.addFlashAttribute(
                    "success",
                    "Pickup status updated."
            );

        } catch (IllegalArgumentException | IllegalStateException ex) {

            flash.addFlashAttribute(
                    "error",
                    ex.getMessage() == null
                            ? "Invalid status."
                            : ex.getMessage()
            );
        }

        return "redirect:/dashboard";
    }

    @PostMapping("/orders")
    public String placeOrder(
            @RequestParam Long pickupId,
            @RequestParam @DecimalMin("0.1") BigDecimal quantityKg,
            @RequestParam @DecimalMin("0.01") BigDecimal offeredPrice,
            HttpSession session,
            RedirectAttributes flash) {

        AppUser user = current(session);

        if (user.getRole() != Role.RECYCLER) {
            flash.addFlashAttribute(
                    "error",
                    "Only recyclers can place material orders."
            );
            return "redirect:/dashboard";
        }

        PickupRequest pickup =
                pickups.findById(pickupId).orElse(null);

        if (pickup == null
                || pickup.getStatus() != PickupStatus.COLLECTED) {

            flash.addFlashAttribute(
                    "error",
                    "This material is not available."
            );
            return "redirect:/dashboard";
        }

        if (quantityKg.compareTo(pickup.getQuantityKg()) > 0) {
            flash.addFlashAttribute(
                    "error",
                    "Order quantity cannot exceed available quantity."
            );
            return "redirect:/dashboard";
        }

        orders.save(new PurchaseOrder(
                user,
                pickup,
                quantityKg,
                offeredPrice
        ));

        flash.addFlashAttribute(
                "success",
                "Purchase order placed successfully."
        );

        return "redirect:/dashboard";
    }

    @GetMapping("/admin/users")
    public String adminUsers(HttpSession session, Model model) {

        AppUser user = current(session);

        if (user.getRole() != Role.ADMIN) {
            return "redirect:/dashboard?denied";
        }

        model.addAttribute("user", user);
        model.addAttribute("allUsers", users.findAll());

        return "admin-users";
    }

    @PostMapping("/admin/users/{id}/role")
    public String changeRole(
            @PathVariable Long id,
            @RequestParam Role role,
            HttpSession session,
            RedirectAttributes flash) {

        AppUser admin = current(session);

        if (admin.getRole() != Role.ADMIN) {
            return "redirect:/dashboard?denied";
        }

        AppUser target = users.findById(id).orElse(null);

        if (target == null || target.getId().equals(admin.getId())) {
            flash.addFlashAttribute(
                    "error",
                    "User not found or cannot change your own role."
            );
            return "redirect:/admin/users";
        }

        target.setRole(role);
        users.save(target);

        flash.addFlashAttribute(
                "success",
                "User role updated."
        );

        return "redirect:/admin/users";
    }

    @PostMapping("/admin/users/{id}/toggle")
    public String toggleUser(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes flash) {

        AppUser admin = current(session);

        if (admin.getRole() != Role.ADMIN) {
            return "redirect:/dashboard?denied";
        }

        AppUser target = users.findById(id).orElse(null);

        if (target == null || target.getId().equals(admin.getId())) {
            flash.addFlashAttribute(
                    "error",
                    "Cannot disable this account."
            );
            return "redirect:/admin/users";
        }

        target.setEnabled(!target.isEnabled());
        users.save(target);

        flash.addFlashAttribute(
                "success",
                "User account updated."
        );

        return "redirect:/admin/users";
    }

    @PostMapping("/admin/categories")
    public String addCategory(
            @RequestParam String name,
            @RequestParam(required = false) String description,
            HttpSession session,
            RedirectAttributes flash) {

        if (current(session).getRole() != Role.ADMIN) {
            return "redirect:/dashboard?denied";
        }

        if (name == null
                || name.isBlank()
                || categories.existsByNameIgnoreCase(name.trim())) {

            flash.addFlashAttribute(
                    "error",
                    "Enter a category name that is not already used."
            );

            return "redirect:/dashboard";
        }

        categories.save(new ScrapCategory(name.trim(), description));

        flash.addFlashAttribute("success", "Category added.");

        return "redirect:/dashboard";
    }
}
