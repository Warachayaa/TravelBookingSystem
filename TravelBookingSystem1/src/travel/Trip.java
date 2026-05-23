package travel;

public class Trip {
    private String id;
    private String name;
    private String location;
    private String description;

    public Trip(String id, String name, String location, String description) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.description = description;
    }

    // Getter & Setter
    public String getId() { return id; }
    public String getName() { return name; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
   
    public void setName(String name) { this.name = name; }
    public void setLocation(String location) { this.location = location; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "Trip: " + name + " (" + location + ")";
    }
}
