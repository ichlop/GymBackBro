package com.example.controller;

import com.example.model.*;
import com.example.repository.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Admin-only CMS controller for rooms, about/contact page content, public
 * room-content listings and trainer profiles. All endpoints require ADMIN
 * authority (see SecurityConfig). Unexpected errors are handled centrally
 * by {@link com.example.exception.GlobalExceptionHandler} rather than
 * individual try/catch blocks leaking exception details to the client.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final RoomRepository roomRepository;
    private final AboutRepository aboutRepository;
    private final ContactRepository contactRepository;
    private final RoomContentRepository roomContentRepository;
    private final TrainerRepository trainerRepository;

    public AdminController(RoomRepository roomRepository,
                            AboutRepository aboutRepository,
                            ContactRepository contactRepository,
                            RoomContentRepository roomContentRepository,
                            TrainerRepository trainerRepository) {
        this.roomRepository = roomRepository;
        this.aboutRepository = aboutRepository;
        this.contactRepository = contactRepository;
        this.roomContentRepository = roomContentRepository;
        this.trainerRepository = trainerRepository;
    }

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        model.addAttribute("username", "Admin");
        return "admin/dashboard";
    }

    @GetMapping("/payments")
    public String showPaymentsReport(Model model) {
        return "admin/payments";
    }

    @GetMapping("/memberships")
    public String showMemberships(Model model) {
        return "adminMemberships";
    }

    @GetMapping("/init-data")
    public String showInitData(Model model) {
        return "adminInitData";
    }

    @GetMapping("/rooms")
    public String showRooms(Model model) {
        List<Room> rooms = roomRepository.findAll();
        model.addAttribute("rooms", rooms);
        return "adminRooms";
    }

    @GetMapping("/rooms/list")
    @ResponseBody
    public List<Room> listRooms() {
        return roomRepository.findAll();
    }

    @PostMapping("/rooms/add")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addRoom(@RequestBody Room room) {
        if (roomRepository.existsByName(room.getName())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Room name already exists"));
        }
        Room savedRoom = roomRepository.save(room);
        return ResponseEntity.ok(Map.of("success", true, "room", savedRoom));
    }

    @GetMapping("/athletes")
    public String showAthletes() {
        return "adminAthletes";
    }

    // ============ ABOUT PAGE ============
    @GetMapping("/about")
    public String showAboutAdmin(Model model) {
        List<About> aboutList = aboutRepository.findAll();
        if (aboutList.isEmpty()) {
            aboutRepository.save(new About("Enter About content here..."));
            aboutList = aboutRepository.findAll();
        }
        model.addAttribute("about", aboutList.get(0));
        return "adminAbout";
    }

    @PostMapping("/about/save")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> saveAbout(@RequestBody About about) {
        List<About> existingAbout = aboutRepository.findAll();
        if (!existingAbout.isEmpty()) {
            about.setId(existingAbout.get(0).getId());
        }
        aboutRepository.save(about);
        return ResponseEntity.ok(Map.of("success", true, "message", "About updated successfully"));
    }

    // ============ CONTACT PAGE ============
    @GetMapping("/contact")
    public String showContactAdmin(Model model) {
        List<Contact> contactList = contactRepository.findAll();
        if (contactList.isEmpty()) {
            contactRepository.save(new Contact("+30 2101234567", "info@bfit.com", "Athens, Greece", "Mon-Fri: 6am-10pm"));
            contactList = contactRepository.findAll();
        }
        model.addAttribute("contact", contactList.get(0));
        return "adminContact";
    }

    @PostMapping("/contact/save")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> saveContact(@RequestBody Contact contact) {
        List<Contact> existingContact = contactRepository.findAll();
        if (!existingContact.isEmpty()) {
            contact.setId(existingContact.get(0).getId());
        }
        contactRepository.save(contact);
        return ResponseEntity.ok(Map.of("success", true, "message", "Contact updated successfully"));
    }

    // ============ ROOMS CONTENT PAGE ============
    @GetMapping("/rooms-content")
    public String showRoomsContent(Model model) {
        List<RoomContent> rooms = roomContentRepository.findAllByOrderByPositionAsc();
        model.addAttribute("rooms", rooms);
        return "adminRoomsContent";
    }

    @GetMapping("/rooms-content/list")
    @ResponseBody
    public List<RoomContent> listRoomsContent() {
        return roomContentRepository.findAllByOrderByPositionAsc();
    }

    @PostMapping("/rooms-content/add")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addRoomContent(
            @RequestParam("roomName") String roomName,
            @RequestParam("description") String description,
            @RequestParam("position") Integer position,
            @RequestParam(value = "image", required = false) MultipartFile image) throws IOException {
        RoomContent roomContent = new RoomContent(roomName, description, position);
        if (image != null && !image.isEmpty()) {
            if (!isAllowedImage(image)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Only JPEG/PNG/WEBP images are allowed"));
            }
            roomContent.setImageData(image.getBytes());
        }
        RoomContent saved = roomContentRepository.save(roomContent);
        return ResponseEntity.ok(Map.of("success", true, "room", saved));
    }

    @DeleteMapping("/rooms-content/delete/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteRoomContent(@PathVariable Long id) {
        roomContentRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Room content deleted"));
    }

    // ============ TRAINERS PAGE ============
    @GetMapping("/trainers")
    public String showTrainers(Model model) {
        List<Trainer> trainers = trainerRepository.findAllByOrderByPositionAsc();
        model.addAttribute("trainers", trainers);
        return "adminTrainers";
    }

    @GetMapping("/trainers/list")
    @ResponseBody
    public List<Trainer> listTrainers() {
        return trainerRepository.findAllByOrderByPositionAsc();
    }

    @PostMapping("/trainers/add")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addTrainer(
            @RequestParam("name") String name,
            @RequestParam("specialty") String specialty,
            @RequestParam("description") String description,
            @RequestParam("position") Integer position,
            @RequestParam(value = "image", required = false) MultipartFile image) throws IOException {
        Trainer trainer = new Trainer(name, specialty, description, position);
        if (image != null && !image.isEmpty()) {
            if (!isAllowedImage(image)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Only JPEG/PNG/WEBP images are allowed"));
            }
            trainer.setImageData(image.getBytes());
        }
        Trainer saved = trainerRepository.save(trainer);
        return ResponseEntity.ok(Map.of("success", true, "trainer", saved));
    }

    @DeleteMapping("/trainers/delete/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteTrainer(@PathVariable Long id) {
        trainerRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true, "message", "Trainer deleted"));
    }

    /** Whitelists image MIME types accepted for CMS image uploads. */
    private boolean isAllowedImage(MultipartFile image) {
        String contentType = image.getContentType();
        return contentType != null && (
                contentType.equals("image/jpeg")
                        || contentType.equals("image/png")
                        || contentType.equals("image/webp")
        );
    }
}

