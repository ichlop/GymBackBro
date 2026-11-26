package com.example.controller;

import com.example.model.*;
import com.example.repository.*;
import com.example.service.IndexScheduleService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Public-facing pages: home, about, rooms, trainers, contact and the
 * generic post-login dashboard. View-model building for the weekly
 * schedule grid is delegated to {@link IndexScheduleService}.
 */
@Controller
public class HomeController {

    private final IndexScheduleService scheduleService;
    private final AboutRepository aboutRepository;
    private final ContactRepository contactRepository;
    private final RoomContentRepository roomContentRepository;
    private final TrainerRepository trainerRepository;

    public HomeController(IndexScheduleService scheduleService,
                           AboutRepository aboutRepository,
                           ContactRepository contactRepository,
                           RoomContentRepository roomContentRepository,
                           TrainerRepository trainerRepository) {
        this.scheduleService = scheduleService;
        this.aboutRepository = aboutRepository;
        this.contactRepository = contactRepository;
        this.roomContentRepository = roomContentRepository;
        this.trainerRepository = trainerRepository;
    }

    @GetMapping("/")
    public String showProgram(Model model) {
        model.addAttribute("schedule", scheduleService.getScheduleEntriesForDisplay());
        return "index";
    }


    @GetMapping("/about")
    public String showAboutPage(Model model) {
        List<About> aboutList = aboutRepository.findAll();
        if (!aboutList.isEmpty()) {
            model.addAttribute("about", aboutList.get(0));
        }
        return "about";
    }

    @GetMapping("/rooms")
    public String showRoomsPage(Model model) {
        List<RoomContent> rooms = roomContentRepository.findAllByOrderByPositionAsc();
        model.addAttribute("rooms", rooms);
        return "rooms";
    }

    @GetMapping("/trainers")
    public String showTrainersPage(Model model) {
        List<Trainer> trainers = trainerRepository.findAllByOrderByPositionAsc();
        model.addAttribute("trainers", trainers);
        return "trainers";
    }

    @GetMapping("/contact")
    public String showContactPage(Model model) {
        List<Contact> contactList = contactRepository.findAll();
        if (!contactList.isEmpty()) {
            model.addAttribute("contact", contactList.get(0));
        }
        return "contact";
    }

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        model.addAttribute("username", authentication.getName());
        return "dashboard";
    }
}
