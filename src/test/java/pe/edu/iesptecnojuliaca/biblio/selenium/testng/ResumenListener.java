package pe.edu.iesptecnojuliaca.biblio.selenium.testng;

import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Semana 15 — Listener de TestNG que resume el resultado de la suite.
 * Permite comprobar desde JUnit que TestNG ejecutó todas las invocaciones.
 */
public class ResumenListener implements ITestListener {

    private int pasadas;
    private int fallidas;
    private int omitidas;

    @Override
    public void onTestSuccess(ITestResult resultado) {
        pasadas++;
    }

    @Override
    public void onTestFailure(ITestResult resultado) {
        fallidas++;
    }

    @Override
    public void onTestSkipped(ITestResult resultado) {
        omitidas++;
    }

    public int pasadas() {
        return pasadas;
    }

    public int fallidas() {
        return fallidas;
    }

    public int omitidas() {
        return omitidas;
    }
}
