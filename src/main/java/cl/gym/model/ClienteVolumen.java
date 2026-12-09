package cl.gym.model;

/**
 * Cliente que busca volumen: ganar masa muscular.
 * Calorías: mantención +10% a +15%.
 */
public class ClienteVolumen extends Cliente {
    //constructores y variable
    public static final String OBJETIVO = "Volumen";
    private static final double FACTOR_MINIMO = 1.10;
    private static final double FACTOR_MAXIMO = 1.15;

    public ClienteVolumen(String nombre, int edad, String sexo, double altura, double peso, int diasEntrenamiento) {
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
