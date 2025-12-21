package nsu.ru;

import javax.xml.stream.*;
import java.io.*;
import java.util.*;

public class XmlParser {

    public static Map<String, Person> parseXml(String filePath) throws Exception {
        Map<String, Person> persons = new HashMap<>();
        Map<String, String> idByName = new HashMap<>();

        XMLInputFactory factory = XMLInputFactory.newInstance();
        XMLStreamReader reader = factory.createXMLStreamReader(new FileInputStream(filePath));

        Person currentPerson = null;
        String currentElement = null;
        String currentId = null;

        while (reader.hasNext()) {
            int event = reader.next();

            switch (event) {
                case XMLStreamConstants.START_ELEMENT:
                    currentElement = reader.getLocalName();

                    if ("person".equals(currentElement)) {
                        currentPerson = new Person();

                        // Get ID from attribute
                        for (int i = 0; i < reader.getAttributeCount(); i++) {
                            String attrName = reader.getAttributeLocalName(i);
                            String attrValue = reader.getAttributeValue(i);

                            if ("id".equals(attrName)) {
                                currentId = attrValue;
                                currentPerson.setId(attrValue);
                            } else if ("name".equals(attrName)) {
                                String[] nameParts = attrValue.split(" ");
                                if (nameParts.length >= 2) {
                                    currentPerson.setFirstName(nameParts[0]);
                                    currentPerson.setLastName(nameParts[1]);
                                }
                                idByName.put(attrValue, currentId);
                            }
                        }
                    } else {
                        // Handle attributes on elements
                        for (int i = 0; i < reader.getAttributeCount(); i++) {
                            String attrName = reader.getAttributeLocalName(i);
                            String attrValue = reader.getAttributeValue(i);

                            processAttribute(currentPerson, currentElement, attrName, attrValue);
                        }
                    }
                    break;

                case XMLStreamConstants.CHARACTERS:
                    String text = reader.getText().trim();
                    if (!text.isEmpty() && currentPerson != null) {
                        processText(currentPerson, currentElement, text);
                    }
                    break;

                case XMLStreamConstants.END_ELEMENT:
                    if ("person".equals(reader.getLocalName())) {
                        if (currentPerson.getId() != null) {
                            String id = currentPerson.getId();
                            if (persons.containsKey(id)) {
                                persons.get(id).merge(currentPerson);
                            } else {
                                persons.put(id, currentPerson);
                            }
                        }
                        currentPerson = null;
                        currentId = null;
                    }
                    break;
            }
        }

        reader.close();
        return persons;
    }

    private static void processAttribute(Person person, String element, String attrName, String attrValue) {
        if ("value".equals(attrName)) {
            switch (element) {
                case "firstname": person.setFirstName(attrValue); break;
                case "surname": person.setLastName(attrValue); break;
                case "gender": person.setGender(attrValue); break;
                case "spouce": person.setSpouse(attrValue); break;
                case "spouse": person.setSpouse(attrValue); break;
                case "husband": person.setSpouse(attrValue); break;
                case "wife": person.setSpouse(attrValue); break;
                case "parent": person.addParent(attrValue); break;
                case "id":
                    if (person.getId() == null) person.setId(attrValue);
                    break;
            }
        } else if ("val".equals(attrName) && "siblings".equals(element)) {
            person.addSibling(attrValue);
        }
    }

    private static void processText(Person person, String element, String text) {
        switch (element) {
            case "firstname": person.setFirstName(text); break;
            case "family-name": person.setLastName(text); break;
            case "surname": person.setLastName(text); break;
            case "gender": person.setGender(text); break;
            case "spouce": person.setSpouse(text); break;
            case "spouse": person.setSpouse(text); break;
            case "parent": person.addParent(text); break;
            case "child": person.addChild(text); break;
            case "id":
                if (person.getId() == null) person.setId(text);
                break;
        }
    }
}