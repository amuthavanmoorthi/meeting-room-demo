package com.onework.meeting_room_demo.dto;

import com.onework.meeting_room_demo.entity.Room;

public class RoomDto {
    private Long id;
    private String name;
    private Integer capacity;
    private String location;

    public RoomDto() {}

    public RoomDto(Long id, String name, Integer capacity, String location) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.location = location;
    }

    public static RoomDto from(Room r) {
        if (r == null) return null;
        return new RoomDto(
                r.getId(),
                r.getName(),
                r.getCapacity(),
                r.getLocation()
        );
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Integer getCapacity() { return capacity; }
    public String getLocation() { return location; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public void setLocation(String location) { this.location = location; }
}
