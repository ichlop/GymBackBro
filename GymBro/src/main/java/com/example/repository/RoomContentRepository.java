package com.example.repository;

import com.example.model.RoomContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RoomContentRepository extends JpaRepository<RoomContent, Long> {
    List<RoomContent> findAllByOrderByPositionAsc();
}
