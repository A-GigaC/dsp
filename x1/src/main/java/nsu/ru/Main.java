package nsu.ru;

import java.util.Map;
import nsu.ru.Person;

public class Main {
    public static void main(String[] args) {
        try {
            // Parse XML file
            Map<String, Person> persons = XmlParser.parseXml("input.xml");

            System.out.println("Parsed " + persons.size() + " unique persons");

            // Validate consistency
            XmlConsolidator.validateConsistency(persons);

            // Write consolidated XML
            XmlConsolidator.writeConsolidatedXml(persons, "output.xml");

            System.out.println("Consolidated XML written to output.xml");

            // Print some sample data
            int count = 0;
            for (Person person : persons.values()) {
                if (count++ < 5) {
                    System.out.println(person);
                    System.out.println("  Gender: " + person.getGender());
                    System.out.println("  Siblings: " + person.getSiblings().size());
                    System.out.println("  Children: " + person.getChildren().size());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}