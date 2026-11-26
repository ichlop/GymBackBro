package com.example.controller;

import com.example.model.Day;
import com.example.model.Schedule;
import com.example.service.IndexScheduleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/schedule")
public class ScheduleController {

    private final IndexScheduleService indexScheduleService;

    public ScheduleController(IndexScheduleService indexScheduleService) {
        this.indexScheduleService = indexScheduleService;
    }

    @GetMapping("/schedule")
    public String showSchedule(Model model) {
        List<Schedule> schedules = indexScheduleService.getAllSchedules();

        Map<String, Schedule> scheduleMap = schedules.stream()
                .collect(Collectors.toMap(
                        s -> s.getDay() + "_" + s.getHour(),
                        Function.identity()
                ));

        model.addAttribute("scheduleMap", scheduleMap);
        model.addAttribute("days", Day.values());
        model.addAttribute("hours", Arrays.asList("08:00", "09:00", "10:00", "11:00"));

        return "adminIndexUpdate";
    }

    @PostMapping("/update")
    public String handleScheduleUpdate(
            @RequestParam Map<String, String> allParams,
            RedirectAttributes redirectAttributes) {

        indexScheduleService.applyScheduleUpdates(allParams);
        redirectAttributes.addFlashAttribute("success", true);
        return "redirect:/admin/schedule/schedule";
    }

    @PostMapping("/clear")
    public String clearSchedule(RedirectAttributes redirectAttributes) {
        indexScheduleService.clearAll();
        redirectAttributes.addFlashAttribute("cleared", true);
        return "redirect:/admin/schedule/schedule";
    }
}

