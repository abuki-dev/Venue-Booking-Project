public class RoomFacility {
    private int roomId;
    private String roomType;

    public RoomFacility() {}

    public RoomFacility(int roomId, String roomType) {
        this.roomId = roomId;
        this.roomType = roomType;
    }

    public int getRoomId() { return roomId; }
    public void setRoomId(int roomId) { this.roomId = roomId; }

    public String getRoomType() { return roomType; }
    public void setRoomType(String roomType) { this.roomType = roomType; }
}
