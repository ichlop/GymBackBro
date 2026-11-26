package com.example.service;

import com.example.model.Day;
import com.example.model.Schedule;
import com.example.model.ScheduleEntry;
import com.example.repository.ScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the weekly activity schedule grid (Day + hour -> activity text)
 * shown on the public home page and edited from the admin dashboard.
 */
@Service
public class IndexScheduleService {

    private static final Logger log = LoggerFactory.getLogger(IndexScheduleService.class);

    private final ScheduleRepository scheduleRepository;

    public IndexScheduleService(ScheduleRepository scheduleRepository) {
        this.scheduleRepository = scheduleRepository;
    }

    public List<Schedule> getAllSchedules() {
        return scheduleRepository.findAll();
    }

    public void clearAll() {
        scheduleRepository.deleteAll();
    }

    /**
     * Builds the weekly schedule grid (one row per distinct hour, one
     * column per day) used to render the public home page timetable.
     */
    public List<ScheduleEntry> getScheduleEntriesForDisplay() {
        Map<Day, Map<String, String>> activitiesByDay = new EnumMap<>(Day.class);
        getAllSchedules().forEach(item ->
                activitiesByDay.computeIfAbsent(item.getDay(), ignored -> new HashMap<>())
                        .put(item.getHour(), item.getActivity()));

        List<String> hours = activitiesByDay.values().stream()
                .flatMap(dayActivities -> dayActivities.keySet().stream())
                .distinct()
                .sorted(Comparator.naturalOrder())
                .toList();

        List<ScheduleEntry> schedule = new ArrayList<>();
        for (String hour : hours) {
            ScheduleEntry entry = new ScheduleEntry();
            entry.setTime(hour);
            entry.setDays(Arrays.stream(Day.values())
                    .map(day -> activitiesByDay.getOrDefault(day, Map.of()).getOrDefault(hour, ""))
                    .toList());
            schedule.add(entry);
        }
        return schedule;
    }

    /**
     * Applies a batch of schedule updates submitted as "DAY_HOUR" -> activity
     * form fields (e.g. {@code MONDAY_08:00 -> "Yoga"}). Entries that don't
     * match the expected format or reference an unknown day are skipped and
     * logged, rather than throwing and aborting the whole update.
     */
    public void applyScheduleUpdates(Map<String, String> formData) {
        formData.forEach((key, value) -> {
            String[] parts = key.split("_", 2);
            if (parts.length != 2) {
                log.warn("Skipping malformed schedule field key: '{}'", key);
                return;
            }

            Day day;
            try {
                day = Day.valueOf(parts[0]);
            } catch (IllegalArgumentException e) {
                log.warn("Skipping schedule field with unknown day: '{}'", key);
                return;
            }
            String hour = parts[1];

            Schedule schedule = scheduleRepository.findByDayAndHour(day, hour)
                    .orElse(new Schedule(day, hour));
            schedule.setActivity(value);
            scheduleRepository.save(schedule);
        });
    }
}
