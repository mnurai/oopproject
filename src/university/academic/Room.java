package university.academic;

import java.io.Serializable;

public class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    private String roomId;
    private String building;
    private String number;
    private int capacity;
    private RoomType roomType;

    public Room() {
        this("", "", "", 0, RoomType.CLASSROOM);
    }

    public Room(String roomId, String building, String number, int capacity, RoomType roomType) {
        this.roomId = roomId;
        this.building = building;
        this.number = number;
        this.capacity = capacity;
        this.roomType = roomType;
    }

    public String getRoomId() { return roomId; }
    public String getBuilding() { return building; }
    public String getNumber() { return number; }
    public int getCapacity() { return capacity; }
    public RoomType getRoomType() { return roomType; }

    public void setBuilding(String building) { this.building = building; }
    public void setNumber(String number) { this.number = number; }
    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Room capacity must be positive.");
        }
        this.capacity = capacity;
    }
    public void setRoomType(RoomType roomType) { this.roomType = roomType; }

    public boolean isSuitableFor(LessonType lessonType) {
        if (lessonType == LessonType.LECTURE) {
            return roomType == RoomType.LECTURE_HALL || roomType == RoomType.CLASSROOM;
        }
        return roomType == RoomType.LAB || roomType == RoomType.CLASSROOM;
    }

    @Override
    public String toString() {
        return building + "-" + number + " (" + roomType + ", " + capacity + " seats)";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Room)) return false;
        Room room = (Room) o;
        return roomId.equals(room.roomId);
    }

    @Override
    public int hashCode() {
        return roomId.hashCode();
    }
}
