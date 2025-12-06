package nsu.ru;

import java.util.*;

public class Person {
    private String id;
    private String firstName;
    private String lastName;
    private String gender;
    private String spouse;
    private List<String> parents = new ArrayList<>();
    private List<String> children = new ArrayList<>();
    private List<String> siblings = new ArrayList<>();
    private Map<String, String> attributes = new HashMap<>();

    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getGender() { return gender; }
    public void setGender(String gender) {
        if (gender != null) {
            if (gender.equalsIgnoreCase("M") || gender.equalsIgnoreCase("male")) {
                this.gender = "male";
            } else if (gender.equalsIgnoreCase("F") || gender.equalsIgnoreCase("female")) {
                this.gender = "female";
            } else {
                this.gender = gender;
            }
        }
    }

    public String getSpouse() { return spouse; }
    public void setSpouse(String spouse) {
        if (spouse != null && !spouse.equalsIgnoreCase("NONE")) {
            this.spouse = spouse;
        }
    }

    public List<String> getParents() { return parents; }
    public void addParent(String parent) {
        if (parent != null && !parent.equalsIgnoreCase("UNKNOWN")) {
            parents.add(parent);
        }
    }

    public List<String> getChildren() { return children; }
    public void addChild(String child) {
        if (child != null) children.add(child);
    }

    public List<String> getSiblings() { return siblings; }
    public void addSibling(String sibling) {
        if (sibling != null) siblings.add(sibling);
    }

    public void setAttribute(String key, String value) {
        attributes.put(key, value);
    }

    public String getAttribute(String key) {
        return attributes.get(key);
    }

    public void merge(Person other) {
        if (other.firstName != null) this.firstName = other.firstName;
        if (other.lastName != null) this.lastName = other.lastName;
        if (other.gender != null) this.gender = other.gender;
        if (other.spouse != null) this.spouse = other.spouse;

        for (String parent : other.parents) {
            if (!this.parents.contains(parent)) this.parents.add(parent);
        }
        for (String child : other.children) {
            if (!this.children.contains(child)) this.children.add(child);
        }
        for (String sibling : other.siblings) {
            if (!this.siblings.contains(sibling)) this.siblings.add(sibling);
        }
    }

    @Override
    public String toString() {
        return "Person{id='" + id + "', name='" + firstName + " " + lastName + "'}";
    }
}