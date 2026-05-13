/**
 * Entita reprezentující jeden produkt v objednávce.
 * Uchovává název, cenu a množství daného produktu.
 */
public class Produkt {

    /** Název produktu (např. "Notebook") */
    private String nazev;

    /** Cena produktu v Kč */
    private int cena;

    /** Počet kusů produktu v objednávce */
    private int mnozstvi;

    /**
     * Konstruktor pro vytvoření produktu se všemi povinnými údaji.
     *
     * @param nazev     název produktu
     * @param cena      cena produktu v Kč
     * @param mnozstvi  počet kusů
     */
    public Produkt(String nazev, int cena, int mnozstvi) {
        this.nazev = nazev;
        this.cena = cena;
        this.mnozstvi = mnozstvi;
    }

    // --- Gettery ---

    /** @return název produktu */
    public String getNazev() {
        return nazev;
    }

    /** @return cena produktu v Kč */
    public int getCena() {
        return cena;
    }

    /** @return počet kusů produktu */
    public int getMnozstvi() {
        return mnozstvi;
    }
}