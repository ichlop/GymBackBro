package com.example.repository;

import com.example.model.Day;
import com.example.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScheduleRepository extends JpaRepository<Schedule, Long> {
    Optional<Schedule> findById(Long dayId);

    Optional<Schedule> findByDayAndHour(Day day, String hour);

//    List<Schedule> findByDaySlot(Day daySlot);
//    Schedule findByDaySlotAndHourSlot(Day daySlot, String hourSlot);
}