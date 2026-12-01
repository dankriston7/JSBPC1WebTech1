package jsbpc1.domparse.hu;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class JSBPC1DomModify {

    // Megkeresi az XML-fajlt az aktualis vagy valamelyik szulo mappaban.
    private static File locateXmlFile() throws Exception {
        Path current = Path.of("").toAbsolutePath().normalize();

        for (int i = 0; i < 5 && current != null; i++) {
            Path candidate = current.resolve("JSBPC1_XML.xml");

            if (Files.isRegularFile(candidate)) {
                return candidate.toFile();
            }

            current = current.getParent();
        }

        throw new Exception("Nem talalhato a JSBPC1_XML.xml. "
                + "Az XML-fajl legyen a projekt mappajaban vagy annak egyik szulo mappajaban.");
    }

    // Egy rekord elso megtalalt mezojenek modositasa.
    private static void modifyFirst(
            Document document,
            String recordName,
            String fieldName,
            String newValue) {

        NodeList records =
                document.getElementsByTagName(recordName);

        if (records.getLength() == 0) {
            throw new IllegalArgumentException(
                    "Nem talalhato ilyen rekord: " + recordName);
        }

        Element record =
                (Element) records.item(0);

        NodeList fields =
                record.getElementsByTagName(fieldName);

        if (fields.getLength() == 0) {
            throw new IllegalArgumentException(
                    "Nem talalhato ilyen mezo: " + fieldName);
        }

        String oldValue =
                fields.item(0).getTextContent().trim();

        fields.item(0).setTextContent(newValue);

        System.out.println(
                recordName + " / " + fieldName + ": "
                + oldValue + " -> " + newValue);
    }

    public static void main(String[] args) {
        try {
            // Az eredeti XML dokumentum megkeresese es beolvasasa.
            File xmlFile = locateXmlFile();

            System.out.println("Beolvasott fajl: "
                    + xmlFile.getAbsolutePath());

            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

            factory.setFeature(
                    XMLConstants.FEATURE_SECURE_PROCESSING, true);

            factory.setFeature(
                    "http://apache.org/xml/features/disallow-doctype-decl",
                    true);

            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);

            DocumentBuilder builder =
                    factory.newDocumentBuilder();

            Document document = builder.parse(xmlFile);

            document.getDocumentElement().normalize();

            System.out.println("\nXML ADATMODOSITASOK:\n");

            // 1. MODOSITAS: az elso sportolo e-mail-cimenek frissitese.
            modifyFirst(
                    document,
                    "sportolo",
                    "email",
                    "anna.modositott@example.com");

            // 2. MODOSITAS: az elso edzo vegzettsegenek frissitese.
            modifyFirst(
                    document,
                    "edzo",
                    "vegzettseg",
                    "Vezeto sportedzo");

            // 3. MODOSITAS: az elso edzes tipusanak frissitese.
            modifyFirst(
                    document,
                    "edzes",
                    "edzesTipusa",
                    "Technikai es taktikai edzes");

            // 4. MODOSITAS: az elso verseny helyszinenek frissitese.
            modifyFirst(
                    document,
                    "verseny",
                    "helyszin",
                    "Miskolc Sportcsarnok");

            // A modositott DOM-fa kiirasa a konzolra es mentese uj fajlba.
            TransformerFactory transformerFactory =
                    TransformerFactory.newInstance();

            Transformer transformer =
                    transformerFactory.newTransformer();

            transformer.setOutputProperty(
                    OutputKeys.INDENT, "yes");

            transformer.setOutputProperty(
                    OutputKeys.ENCODING, "UTF-8");

            transformer.setOutputProperty(
                    "{http://xml.apache.org/xslt}indent-amount", "4");

            System.out.println("\nA modositott XML dokumentum:");

            transformer.transform(
                    new DOMSource(document),
                    new StreamResult(System.out));

            // Az eredeti XML fajlt nem irjuk felul.
            // A modositott valtozat kulon fajlba kerul.
            File outputFile =
                    new File("JSBPC1XML_modified.xml");

            transformer.transform(
                    new DOMSource(document),
                    new StreamResult(outputFile));

            System.out.println(
                    "\nA modositott dokumentum mentese sikeres: "
                    + outputFile.getAbsolutePath());

        } catch (Exception e) {
            System.err.println(
                    "Hiba az XML modositasakor: " + e.getMessage());

            e.printStackTrace();
        }
    }
}