package Oltotoi_Project;

public class ChildGuest extends Guest {

    private int age;
    private String adultId;

    public ChildGuest(String names, String id, String contact, String email,
                      int age, String adultId) {
        super(names, id, contact, email);
        this.age = age;
        this.adultId = adultId;
    }

    public int getAge()
    {
        return age;
    }

    public void setAge(int age)
    {
        this.age = age;
    }

    public String getAdultId()
    {
        return adultId;
    }

    public void setAdultId(String adultId)
    {
        this.adultId = adultId;
    }

    @Override
    public String toString()
    {
        return super.toString() + " | Child Age: " + age + " | Adult ID: " + adultId;
    }
}

