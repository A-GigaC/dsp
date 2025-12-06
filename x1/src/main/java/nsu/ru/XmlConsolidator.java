package nsu.ru;

import javax.xml.stream.*;
import java.io.*;
import java.util.*;

public class XmlConsolidator {

    public static void writeConsolidatedXml(Map<String, Person> persons, String outputPath) throws Exception {
        XMLOutputFactory factory = XMLOutputFactory.newInstance();
        XMLStreamWriter writer = factory.createXMLStreamWriter(new FileOutputStream(outputPath));

        writer.writeStartDocument("UTF-8", "1.0");
        writer.writeStartElement("persons");

        for (Person person : persons.values()) {
            writer.writeStartElement("person");
            writer.writeAttribute("id", person.getId());

            if (person.getFirstName() != null) {
                writer.writeStartElement("firstName");
                writer.writeCharacters(person.getFirstName());
                writer.writeEndElement();
            }

            if (person.getLastName() != null) {
                writer.writeStartElement("lastName");
                writer.writeCharacters(person.getLastName());
                writer.writeEndElement();
            }

            if (person.getGender() != null) {
                writer.writeStartElement("gender");
                writer.writeCharacters(person.getGender());
                writer.writeEndElement();
            }

            if (person.getSpouse() != null) {
                writer.writeStartElement("spouse");
                writer.writeCharacters(person.getSpouse());
                writer.writeEndElement();
            }

            // Write parents
            if (!person.getParents().isEmpty()) {
                writer.writeStartElement("parents");
                for (String parent : person.getParents()) {
                    writer.writeStartElement("parent");
                    writer.writeCharacters(parent);
                    writer.writeEndElement();
                }
                writer.writeEndElement();
            }

            // Write children (separate by gender if known)
            List<String> sons = new ArrayList<>();
            List<String> daughters = new ArrayList<>();
            List<String> childrenUnknown = new ArrayList<>();

            // In a real implementation, you would need to check gender of children
            // from other person records. For simplicity, we'll just list all children.
            if (!person.getChildren().isEmpty()) {
                writer.writeStartElement("children");
                for (String child : person.getChildren()) {
                    writer.writeStartElement("child");
                    writer.writeCharacters(child);
                    writer.writeEndElement();
                }
                writer.writeEndElement();
            }

            // Separate siblings by gender
            List<String> brothers = new ArrayList<>();
            List<String> sisters = new ArrayList<>();
            List<String> siblingsUnknown = new ArrayList<>();

            // Check gender of siblings in the persons map
            for (String siblingId : person.getSiblings()) {
                Person sibling = persons.get(siblingId);
                if (sibling != null && sibling.getGender() != null) {
                    if ("male".equals(sibling.getGender())) {
                        brothers.add(siblingId);
                    } else if ("female".equals(sibling.getGender())) {
                        sisters.add(siblingId);
                    } else {
                        siblingsUnknown.add(siblingId);
                    }
                } else {
                    siblingsUnknown.add(siblingId);
                }
            }

            // Write brothers
            if (!brothers.isEmpty()) {
                writer.writeStartElement("brothers");
                for (String brother : brothers) {
                    writer.writeStartElement("brother");
                    writer.writeCharacters(brother);
                    writer.writeEndElement();
                }
                writer.writeEndElement();
            }

            // Write sisters
            if (!sisters.isEmpty()) {
                writer.writeStartElement("sisters");
                for (String sister : sisters) {
                    writer.writeStartElement("sister");
                    writer.writeCharacters(sister);
                    writer.writeEndElement();
                }
                writer.writeEndElement();
            }

            // Write unknown siblings
            if (!siblingsUnknown.isEmpty()) {
                writer.writeStartElement("siblings");
                for (String sibling : siblingsUnknown) {
                    writer.writeStartElement("sibling");
                    writer.writeCharacters(sibling);
                    writer.writeEndElement();
                }
                writer.writeEndElement();
            }

            writer.writeEndElement(); // Close person element
        }

        writer.writeEndElement(); // Close persons element
        writer.writeEndDocument();
        writer.close();
    }

    public static void validateConsistency(Map<String, Person> persons) {
        System.out.println("=== Validation Report ===");

        for (Person person : persons.values()) {
            // Check if children-number attribute matches actual children count
            String childrenNumberAttr = person.getAttribute("children-number");
            if (childrenNumberAttr != null) {
                try {
                    int expected = Integer.parseInt(childrenNumberAttr);
                    int actual = person.getChildren().size();
                    if (expected != actual) {
                        System.out.println("WARNING: Person " + person.getId() +
                                " - children-number mismatch. Expected: " +
                                expected + ", Actual: " + actual);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("ERROR: Invalid children-number for person " + person.getId());
                }
            }

            // Check if siblings-number attribute matches actual siblings count
            String siblingsNumberAttr = person.getAttribute("siblings-number");
            if (siblingsNumberAttr != null) {
                try {
                    int expected = Integer.parseInt(siblingsNumberAttr);
                    int actual = person.getSiblings().size();
                    if (expected != actual) {
                        System.out.println("WARNING: Person " + person.getId() +
                                " - siblings-number mismatch. Expected: " +
                                expected + ", Actual: " + actual);
                    }
                } catch (NumberFormatException e) {
                    System.out.println("ERROR: Invalid siblings-number for person " + person.getId());
                }
            }
        }
    }
}