package cl.gym.model;

/**
 * Cliente que busca mantener su condición física actual.
 * Calorías: mantención sin ajuste.
 */
public class ClienteMantencion extends Cliente {
    //constructores y variable
    public static final String OBJETIVO = "Mantención";
    private static final double FACTOR_MINIMO = 1.00;
    private static final double FACTOR_MAXIMO = 1.00;

    public ClienteMantencion(String nombre, int edad, String sexo, double altura, double peso, int diasEntrenamiento) {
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
