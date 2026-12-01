package jsbpc1.domparse.hu;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class JSBPC1DomQuery {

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

    // Egy elem megadott gyermeke szoveges ertekenek kiolvasasa.
    private static String getValue(
            Element element,
            String tagName) {

        NodeList nodes =
                element.getElementsByTagName(tagName);

        if (nodes.getLength() == 0) {
            return "";
        }

        return nodes.item(0).getTextContent().trim();
    }

    public static void main(String[] args) {
        try {
            // Az XML-fajl betoltese DOM objektumkent.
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

            // 1. LEKERDEZES: a sportolok neve es e-mail-cime.
            System.out.println(
                    "\n1. LEKERDEZES - Sportolok adatai:");

            NodeList sportolok =
                    document.getElementsByTagName("sportolo");

            for (int i = 0; i < sportolok.getLength(); i++) {

                Element sportolo =
                        (Element) sportolok.item(i);

                System.out.println(
                        getValue(sportolo, "vezeteknev") + " "
                        + getValue(sportolo, "keresztnev")
                        + " | E-mail: "
                        + getValue(sportolo, "email"));
            }

            // 2. LEKERDEZES: az aktiv csapattagsagok megjelenitese.
            System.out.println(
                    "\n2. LEKERDEZES - Aktiv csapattagsagok:");

            NodeList tagsagok =
                    document.getElementsByTagName("csapattagsag");

            int aktivDb = 0;

            for (int i = 0; i < tagsagok.getLength(); i++) {

                Element tagsag =
                        (Element) tagsagok.item(i);

                if ("aktiv".equalsIgnoreCase(
                        getValue(tagsag, "statusz"))) {

                    aktivDb++;

                    System.out.println(
                            "Sportolo ID: "
                            + getValue(tagsag, "sportoloId")
                            + " | Csapat ID: "
                            + getValue(tagsag, "csapatId")
                            + " | Mezszam: "
                            + getValue(tagsag, "mezszam"));
                }
            }

            if (aktivDb == 0) {
                System.out.println("Nincs aktiv csapattagsag.");
            }

            // 3. LEKERDEZES: az edzesek datum, ido es tipus szerinti listazasa.
            System.out.println("\n3. LEKERDEZES - Edzesek:");

            NodeList edzesek =
                    document.getElementsByTagName("edzes");

            for (int i = 0; i < edzesek.getLength(); i++) {

                Element edzes =
                        (Element) edzesek.item(i);

                System.out.println(
                        "Datum: "
                        + getValue(edzes, "edzesDatuma")
                        + " | Kezdes: "
                        + getValue(edzes, "kezdesiIdo")
                        + " | Tipus: "
                        + getValue(edzes, "edzesTipusa"));
            }

            // 4. LEKERDEZES: dobogos helyezest elert versenynevezesek.
            System.out.println(
                    "\n4. LEKERDEZES - Dobogos versenyeredmenyek:");

            NodeList nevezesek =
                    document.getElementsByTagName("nevezes");

            int dobogosDb = 0;

            for (int i = 0; i < nevezesek.getLength(); i++) {

                Element nevezes =
                        (Element) nevezesek.item(i);

                String helyezesSzoveg =
                        getValue(nevezes, "helyezes");

                if (!helyezesSzoveg.isEmpty()) {

                    int helyezes =
                            Integer.parseInt(helyezesSzoveg);

                    if (helyezes >= 1 && helyezes <= 3) {

                        dobogosDb++;

                        System.out.println(
                                "Sportolo ID: "
                                + getValue(nevezes, "sportoloId")
                                + " | Verseny ID: "
                                + getValue(nevezes, "versenyId")
                                + " | Eredmeny: "
                                + getValue(nevezes, "eredmeny")
                                + " | Helyezes: "
                                + helyezes);
                    }
                }
            }

            if (dobogosDb == 0) {
                System.out.println("Nincs dobogos eredmeny.");
            }

            // A lekerdezesek a DOM API getElementsByTagName metodusat hasznaljak,
            // XPath kifejezesek nelkul.

        } catch (Exception e) {
            System.err.println(
                    "Hiba az XML lekerdezese soran: " + e.getMessage());

            e.printStackTrace();
        }
    }
}