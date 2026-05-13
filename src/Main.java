import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import java.io.File;
import java.util.Arrays;
import java.util.List;

/**
 * Hlavní třída pro generování XML souboru objednavky.xml.
 *
 * Program vytvoří XML dokument se strukturou objednávek pomocí DOM API
 * (Document Object Model), které je součástí standardní knihovny Javy —
 * nejsou potřeba žádné externí závislosti.
 *
 * Výstupní soubor objednavky.xml bude uložen do aktuálního pracovního adresáře.
 */
public class Main {

    /** Název výstupního souboru */
    private static final String VYSTUPNI_SOUBOR = "objednavky.xml";

    public static void main(String[] args) throws Exception {

        // --- 1. Inicializace DOM builderu ---
        // DocumentBuilderFactory vytváří instance DocumentBuilderu,
        // který slouží k sestavení prázdného XML dokumentu v paměti.
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.newDocument();

        // --- 2. Kořenový element <objednavky> ---
        // Každý XML dokument musí mít právě jeden kořenový element.
        // Všechny objednávky budou vnořeny do tohoto elementu.
        Element objednavky = doc.createElement("objednavky");
        doc.appendChild(objednavky);

        // --- 3. Sestavení první objednávky ---
        // Produkty jsou nyní reprezentovány jako List objektů třídy Produkt,
        // nikoli jako separátní pole — kód je tak přehlednější a rozšiřitelnější.
        List<Produkt> produktyObjednavky1 = Arrays.asList(
                new Produkt("Notebook", 15000, 1),
                new Produkt("Mys",        500, 2)
        );

        // Vytvoříme element objednávky a připojíme ho ke kořenovému elementu.
        objednavky.appendChild(
                vytvorObjednavku(doc, 1, "Jan", "Novak", produktyObjednavky1)
        );

        // --- 4. Přidání dalších objednávek (volitelné) ---
        // Pro přidání další objednávky stačí sestavit nový List produktů
        // a zavolat vytvorObjednavku() s novými parametry, například:
        //
        List<Produkt> produktyObjednavky2 = Arrays.asList(
        new Produkt("Klavesnice", 800, 3),
        new Produkt("Monitor",   6000, 1)
        );
         objednavky.appendChild(
             vytvorObjednavku(doc, 2, "Eva", "Svobodova", produktyObjednavky2)
         );

        // --- 5. Konfigurace Transformeru pro zápis do souboru ---
        // Transformer převádí DOM strom v paměti na textový XML výstup.
        Transformer transformer = TransformerFactory.newInstance().newTransformer();

        // Zapnout automatické odsazení vnořených elementů
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");

        // Nastavit kódování výstupního souboru
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");

        // Počet mezer pro každou úroveň odsazení (rozšíření pro XSLT procesory)
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");

        // Zachovat XML deklaraci: <?xml version="1.0" encoding="UTF-8"?>
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");

        // --- 6. Zápis DOM stromu do souboru ---
        // DOMSource obaluje náš dokument, StreamResult určuje cílový soubor.
        transformer.transform(
                new DOMSource(doc),
                new StreamResult(new File(VYSTUPNI_SOUBOR))
        );

        System.out.println("Soubor " + VYSTUPNI_SOUBOR + " byl úspěšně vygenerován.");
    }

    /**
     * Sestaví XML element {@code <objednavka>} včetně všech vnořených elementů.
     *
     * Výsledná struktura elementu:
     * <pre>
     * <objednavka>
     *   <id>...</id>
     *   <zakaznik>
     *     <jmeno>...</jmeno>
     *     <prijmeni>...</prijmeni>
     *   </zakaznik>
     *   <produkty>
     *     <produkt>...</produkt>
     *     ...
     *   </produkty>
     * </objednavka>
     * </pre>
     *
     * @param doc       XML dokument, do kterého elementy patří (nutné pro createElement)
     * @param id        jednoznačný identifikátor objednávky
     * @param jmeno     jméno zákazníka
     * @param prijmeni  příjmení zákazníka
     * @param produkty  seznam produktů v objednávce
     * @return          sestavený element {@code <objednavka>}
     */
    private static Element vytvorObjednavku(Document doc, int id,
                                            String jmeno, String prijmeni, List<Produkt> produkty) {

        // Kořenový element objednávky
        Element objednavka = doc.createElement("objednavka");

        // --- Element <id> ---
        Element elemId = doc.createElement("id");
        elemId.setTextContent(String.valueOf(id));
        objednavka.appendChild(elemId);

        // --- Element <zakaznik> s vnořenými elementy <jmeno> a <prijmeni> ---
        Element zakaznik = doc.createElement("zakaznik");

        Element elemJmeno = doc.createElement("jmeno");
        elemJmeno.setTextContent(jmeno);
        zakaznik.appendChild(elemJmeno);

        Element elemPrijmeni = doc.createElement("prijmeni");
        elemPrijmeni.setTextContent(prijmeni);
        zakaznik.appendChild(elemPrijmeni);

        objednavka.appendChild(zakaznik);

        // --- Element <produkty> — iterujeme přes List objektů Produkt ---
        Element elemProdukty = doc.createElement("produkty");

        for (Produkt p : produkty) {
            // Pro každý objekt Produkt vytvoříme vnořený element <produkt>
            Element elemProdukt = doc.createElement("produkt");

            Element nazev = doc.createElement("nazev");
            nazev.setTextContent(p.getNazev());

            Element cena = doc.createElement("cena");
            cena.setTextContent(String.valueOf(p.getCena()));

            Element mnozstvi = doc.createElement("mnozstvi");
            mnozstvi.setTextContent(String.valueOf(p.getMnozstvi()));

            elemProdukt.appendChild(nazev);
            elemProdukt.appendChild(cena);
            elemProdukt.appendChild(mnozstvi);
            elemProdukty.appendChild(elemProdukt);
        }

        objednavka.appendChild(elemProdukty);

        return objednavka;
    }
}