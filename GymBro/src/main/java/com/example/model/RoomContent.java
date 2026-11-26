package com.example.model;

import jakarta.persistence.*;
import java.util.Base64;

@Entity
@Table(name = "room_content")
public class RoomContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "room_name", columnDefinition = "VARCHAR(100)")
    private String roomName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_path", columnDefinition = "VARCHAR(255)")
    private String imagePath;

    @Column(name = "image_data", columnDefinition = "LONGBLOB")
    private byte[] imageData;

    @Column(name = "position")
    private Integer position;

    @Column(name = "updated_at")
    private Long updatedAt;

    public RoomContent() {
    }

    public RoomContent(String roomName, String description, Integer position) {
        this.roomName = roomName;
        this.description = description;
        this.position = position;
        this.updatedAt = System.currentTimeMillis();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public byte[] getImageData() {
        return imageData;
    }

    public void setImageData(byte[] imageData) {
        this.imageData = imageData;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Long updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Returns the imageData encoded as Base64 string, or null if no image data.
     * This is used by Thymeleaf templates to display images.
     */
    public String getImageDataBase64() {
        if (imageData == null || imageData.length == 0) {
            return null;
        }
        return Base64.getEncoder().encodeToString(imageData);
    }
}
