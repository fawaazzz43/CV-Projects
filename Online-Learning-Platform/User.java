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
    
    private static ArrayList<Student> students;
    private static ArrayList<Instructor> instructors;
    private static ArrayList<admin> admins ;
    private String filename;
    
    public User(String filename) {
        this.filename=filename;
    }

    public ArrayList<Student> getStudents() {
        return students;
    }

    public ArrayList<Instructor> getInstructors() {
        return instructors;
    }

    public ArrayList<admin> getAdmins() {
        return admins;
    }
    
    
    public void load() {
    
        try (FileReader reader = new FileReader(filename)) {
    
            Gson gson = new Gson();
    
            JsonObject data = gson.fromJson(
                reader,
                JsonObject.class
            );
    
            Type studentType =
                new TypeToken<ArrayList<Student>>() {}.getType();
    
            Type instructorType =
                new TypeToken<ArrayList<Instructor>>() {}.getType();
    
            Type adminType =
                new TypeToken<ArrayList<admin>>() {}.getType();
    
            students = data.has("students")
                    && data.get("students").isJsonArray()
                    ? gson.fromJson(data.get("students"), studentType)
                    : new ArrayList<>();
    
            instructors = data.has("instructors")
                    && data.get("instructors").isJsonArray()
                    ? gson.fromJson(data.get("instructors"), instructorType)
                    : new ArrayList<>();
    
            admins = data.has("admins")
                    && data.get("admins").isJsonArray()
                    ? gson.fromJson(data.get("admins"), adminType)
                    : new ArrayList<>();
    
        } catch (Exception e) {
    
            System.out.println(
                "Error loading users: " + e.getMessage()
            );
    
            students = new ArrayList<>();
            instructors = new ArrayList<>();
            admins = new ArrayList<>();
        }
    }


   public void save() {
    try (FileWriter writer = new FileWriter(filename)) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();

        Map<String, Object> data = new HashMap<>();
        data.put("students", students);
        data.put("instructors", instructors);
        data.put("admins", admins);
        gson.toJson(data, writer);
    } catch (Exception e) {
        System.out.println("Error Saving File: " + e.getMessage());
    }
}

    public Student searchStudentById(String email)
    {
        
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
