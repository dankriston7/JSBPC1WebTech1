package jsbpc1.domparse.hu;

import java.io.File;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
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

public class JSBPC1DomRead {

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

    public static void main(String[] args) {
        try {
            // Az XML-dokumentum megkeresese es beolvasasa.
            File xmlFile = locateXmlFile();

            System.out.println("Beolvasott fajl: "
                    + xmlFile.getAbsolutePath());

            // Biztonsagos DOM parser letrehozasa.
            DocumentBuilderFactory factory =
                    DocumentBuilderFactory.newInstance();

            factory.setFeature(
                    XMLConstants.FEATURE_SECURE_PROCESSING, true);

            factory.setFeature(
                    "http://apache.org/xml/features/disallow-doctype-decl",
                    true);

            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);

            DocumentBuilder builder = factory.newDocumentBuilder();

            Document document = builder.parse(xmlFile);

            document.getDocumentElement().normalize();

            System.out.println("\nAz XML dokumentum sikeresen beolvasva.");

            System.out.println("Gyoker elem: "
                    + document.getDocumentElement().getNodeName());

            // A DOM-fa teljes tartalmanak atalakitasa olvashato XML-szovegge.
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

            StringWriter writer = new StringWriter();

            transformer.transform(
                    new DOMSource(document),
                    new StreamResult(writer));

            String xmlContent = writer.toString();

            // A teljes feldolgozott XML kiirasa a konzolra.
            System.out.println("\nA teljes XML dokumentum:");
            System.out.println(xmlContent);

            // A feldolgozott dokumentum mentese kulon fajlba.
            Path outputPath = Path.of("JSBPC1DOMRead_output.xml");

            Files.writeString(
                    outputPath,
                    xmlContent,
                    StandardCharsets.UTF_8);

            System.out.println(
                    "A feldolgozott dokumentum mentese sikeres: "
                    + outputPath.toAbsolutePath());

        } catch (Exception e) {
            System.err.println(
                    "Hiba az XML beolvasasakor: " + e.getMessage());

            e.printStackTrace();
        }
    }
}