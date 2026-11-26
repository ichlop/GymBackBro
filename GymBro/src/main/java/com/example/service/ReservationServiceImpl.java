package com.example.service;

import com.example.exception.ResourceNotFoundException;
import com.example.model.*;
import com.example.repository.ReservationRepository;
import com.example.repository.UsageLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.time.LocalDateTime;

@Service
public class ReservationServiceImpl implements ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationServiceImpl.class);

    private final ReservationRepository reservationRepository;
    private final MembershipService membershipService;
    private final UsageLogRepository usageLogRepository;

    public ReservationServiceImpl(ReservationRepository reservationRepository,
                                 MembershipService membershipService,
                                 UsageLogRepository usageLogRepository) {
        this.reservationRepository = reservationRepository;
        this.membershipService = membershipService;
        this.usageLogRepository = usageLogRepository;
    }

    @Override
    @Transactional
    public Reservation addReservation(User user, Room room, LocalDateTime dateTime) {
        return addReservation(user, room, dateTime, "SELF");
    }

    @Override
    @Transactional
    public Reservation addReservation(User user, Room room, LocalDateTime dateTime, String createdBy) {
        // Check if user already has a reservation on this date
        Reservation existingReservation = getReservationOnDate(user, dateTime.toLocalDate());
        if (existingReservation != null) {
            String existingTime = String.format("%02d:%02d", 
                existingReservation.getDateTime().getHour(), 
                existingReservation.getDateTime().getMinute());
            String existingRoom = existingReservation.getRoom().getName();
            throw new IllegalStateException(String.format(
                "You already have a reservation on this date in %s at %s", 
                existingRoom, existingTime));
        }
        
        long existing = reservationRepository.countByRoomIdAndDateTime(room.getId(), dateTime);
        if (existing >= room.getCapacity()) {
            throw new IllegalStateException("Room capacity reached for this time slot");
        }
        
        // Check that the reservation date doesn't exceed the membership's end date
        // This applies regardless of who creates the reservation (athlete or admin)
        Membership membership = membershipService.getActiveMembershipByUser(user).orElse(null);
        if (membership == null) {
            throw new IllegalStateException("User does not have an active membership");
        }
        
        LocalDate reservationDate = dateTime.toLocalDate();
        if (reservationDate.isAfter(membership.getEndDate())) {
            throw new IllegalStateException(String.format(
                "Cannot book reservation on %s - membership expires on %s", 
                reservationDate, membership.getEndDate()));
        }
        
        // Check membership and deduct visit immediately when reservation is made
        if (createdBy.equals("SELF")) {
            // User is making the reservation themselves
            if (!membershipService.canUserUseRoom(user, room.getRoomType())) {
                throw new IllegalStateException("You don't have available visits for this room type");
            }
            
            // Deduct visit from membership
            membershipService.deductVisit(user, room.getRoomType());
            log.info("Deducted visit for user {} on room type {}", user.getUsername(), room.getRoomType());
        } else {
            // Admin is creating the reservation - still check availability
            if (!membershipService.canUserUseRoom(user, room.getRoomType())) {
                throw new IllegalStateException("Athlete doesn't have available visits for this room type");
            }
            
            // Deduct visit from membership
            membershipService.deductVisit(user, room.getRoomType());
            log.info("Admin deducted visit for user {} on room type {}", user.getUsername(), room.getRoomType());
        }
        
        Reservation reservation = reservationRepository.save(new Reservation(user, room, dateTime, createdBy));
        
        // Create usage log entry
        UsageLog usageLog = new UsageLog(
            membershipService.getMembershipByUser(user).orElse(null),
            room,
            dateTime.toLocalDate(),
            room.getRoomType()
        );
        usageLog.setStatus(UsageLog.UsageStatus.RESERVED);
        usageLogRepository.save(usageLog);
        
        return reservation;
    }

    @Override
    public boolean hasAvailableCapacity(Long roomId, LocalDateTime dateTime, int capacity) {
        return reservationRepository.countByRoomIdAndDateTime(roomId, dateTime) < capacity;
    }

    @Override
    public Map<String, List<Map<String, String>>> getScheduleForRoomAndDate(Long roomId, LocalDate date) {
        List<Reservation> reservations = reservationRepository.findByRoomAndDate(roomId, date);

        Map<String, List<Map<String, String>>> scheduleMap = new TreeMap<>();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        for (Reservation res : reservations) {
            String timeSlot = res.getDateTime().format(timeFormatter);
            Map<String, String> reservationData = new LinkedHashMap<>();
            reservationData.put("reservationId", String.valueOf(res.getId()));
            reservationData.put("athleteName", res.getUser().getFullName());

            scheduleMap.computeIfAbsent(timeSlot, k -> new ArrayList<>()).add(reservationData);
        }
        return scheduleMap;
    }

    @Override
    @Transactional
    public void deleteReservation(Long reservationId) {
        if (!reservationRepository.existsById(reservationId)) {
            throw new ResourceNotFoundException("Reservation not found: " + reservationId);
        }
        reservationRepository.deleteById(reservationId);
    }

    @Override
    public List<Reservation> getUserReservations(User user) {
        return reservationRepository.findByUser(user);
    }

    @Override
    public boolean hasReservationOnDate(User user, LocalDate date) {
        return !reservationRepository.findByUserAndDate(user, date).isEmpty();
    }

    @Override
    public Reservation getReservationOnDate(User user, LocalDate date) {
        List<Reservation> reservations = reservationRepository.findByUserAndDate(user, date);
        return reservations.isEmpty() ? null : reservations.get(0);
    }
}
