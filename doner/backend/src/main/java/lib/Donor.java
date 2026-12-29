package lib;

import jakarta.persistence.*;

@Entity
public class Donor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String bloodGroup;
    private String city;
    private String phone;
    private boolean available = true;

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String x) { name = x; }
    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String x) { bloodGroup = x; }
    public String getCity() { return city; }
    public void setCity(String x) { city = x; }
    public String getPhone() { return phone; }
    public void setPhone(String x) { phone = x; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean a) { available = a; }
}