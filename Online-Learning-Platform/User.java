package lab7;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.io.FileWriter;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;
import java.lang.reflect.Type;
public class User {
    
    private ArrayList<Student> students;
    private ArrayList<Instructor> instructors;
    private ArrayList<admin> admins ;
    private String filename;
    
    public User(String filename) {
        this.filename=filename;
    }

    public ArrayList<Student> getStudents() {
        if (students == null) students = new ArrayList<>();
        return students;
    }

    public ArrayList<Instructor> getInstructors() {
        if (instructors == null) instructors = new ArrayList<>();
        return instructors;
    }

    public ArrayList<admin> getAdmins() {
        if (admins == null) admins = new ArrayList<>();
        return admins;
    }
    
    
    public void load() {
        try (FileReader reader = new FileReader(filename)) {
            Gson gson = new Gson();
            Type studentType = new TypeToken<ArrayList<Student>>() {}.getType();
            Type instructorType = new TypeToken<ArrayList<Instructor>>() {}.getType();
            Type adminType = new TypeToken<ArrayList<admin>>() {}.getType();

            com.google.gson.JsonObject data = gson.fromJson(reader, com.google.gson.JsonObject.class);

            students = data != null && data.has("students") && data.get("students").isJsonArray()
                    ? gson.fromJson(data.get("students"), studentType)
                    : new ArrayList<>();

            instructors = data != null && data.has("instructors") && data.get("instructors").isJsonArray()
                    ? gson.fromJson(data.get("instructors"), instructorType)
                    : new ArrayList<>();

            admins = data != null && data.has("admins") && data.get("admins").isJsonArray()
                    ? gson.fromJson(data.get("admins"), adminType)
                    : new ArrayList<>();

            if (students == null) students = new ArrayList<>();
            if (instructors == null) instructors = new ArrayList<>();
            if (admins == null) admins = new ArrayList<>();

            // Keep one initial administrator available for first-time setup.
            if (admins.isEmpty()) {
                admins.add(new admin(1, "admin", "System Administrator",
                        "admin@skillforge.local",
                        SignUp.hashPassword("ChangeMe@123")));
                save();
            }

        } catch (Exception e) {
            System.out.println("Error Loading File OR file doesn't exist: " + e.getMessage());
            students = new ArrayList<>();
            instructors = new ArrayList<>();
            admins = new ArrayList<>();
        }
    }


   public void save() {
    try (FileWriter writer = new FileWriter(filename)) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        Map<String, Object> data = new HashMap<>();
        data.put("students", students == null ? new ArrayList<>() : students);
        data.put("instructors", instructors == null ? new ArrayList<>() : instructors);
        data.put("admins", admins == null ? new ArrayList<>() : admins);
        gson.toJson(data, writer);
    } catch (Exception e) {
        System.out.println("Error Saving File: " + e.getMessage());
    }
}

    public Student searchStudentById(String email)
    {
        if (students == null) load();
        
            for ( Student student : students )
            {
                if ( student.getEmail().equals(email) )
                {
                    return student ;
                }
            }    
       
        return null;
    }
    public Instructor searchInstructorById(String email)
    {
        if (instructors == null) load();
        
            for ( Instructor instructor : instructors )
            {
                if ( instructor.getEmail().equals(email) )
                {
                    return instructor ;
                }
            }    
       
        return null;
    }

    public admin searchAdminById(String email)
    {
        if (admins == null) load();

        for ( admin admin : admins )
        {
            if ( admin.getEmail().equals(email) )
            {
                return admin ;
            }
        }

        return null;
    }
}