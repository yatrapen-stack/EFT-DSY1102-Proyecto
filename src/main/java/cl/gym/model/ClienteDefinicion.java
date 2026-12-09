package cl.gym.model;

/**
 * Cliente que busca definir: bajar grasa conservando masa muscular.
 * Calorías: mantención -20% a -15%.
 */
public class ClienteDefinicion extends Cliente {
    //constructores y variable
    public static final String OBJETIVO = "Definición";
    private static final double FACTOR_MINIMO = 0.80;
    private static final double FACTOR_MAXIMO = 0.85;

    public ClienteDefinicion(String nombre, int edad, String sexo, double altura, double peso, int diasEntrenamiento) {
        super(nombre, edad, sexo, altura, peso, diasEntrenamiento);
    }
    //gets
    @Override
    public String getObjetivo() {
        return OBJETIVO;
    }

    @Override
    protected double getFactorMinimo() {
        return FACTOR_MINIMO;
    }

    @Override
    protected double getFactorMaximo() {
        return FACTOR_MAXIMO;
    }



}
