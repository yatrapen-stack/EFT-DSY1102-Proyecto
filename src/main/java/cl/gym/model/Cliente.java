package cl.gym.model;

/**
 * Datos comunes de todos los clientes del gimnasio.
 * El identificador (id) vale 0 mientras el cliente no ha sido almacenado.
 */
public abstract class Cliente {

    public static final String MASCULINO = "Masculino";
    public static final String FEMENINO = "Femenino";

    public static final int EDAD_MINIMA = 14;
    public static final int EDAD_MAXIMA = 90;
    public static final double ALTURA_MINIMA = 100;   // cm
    public static final double ALTURA_MAXIMA = 250;   // cm
    public static final double PESO_MINIMO = 30;      // kg
    public static final double PESO_MAXIMO = 300;     // kg
    public static final int DIAS_MINIMO = 1;
    public static final int DIAS_MAXIMO = 7;

    /** Cantidad máxima de clientes del gimnasio en total, sin importar su objetivo. */
    public static final int CAPACIDAD_MAXIMA_GIMNASIO = 50;

    private int id;
    private String nombre;
    private int edad;
    private String sexo;
    private double altura;
    private double peso;
    private int diasEntrenamiento;

    protected Cliente(String nombre, int edad, String sexo, double altura, double peso, int diasEntrenamiento) {
        setNombre(nombre);
        setEdad(edad);
        setSexo(sexo);
        setAltura(altura);
        setPeso(peso);
        setDiasEntrenamiento(diasEntrenamiento);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < EDAD_MINIMA || edad > EDAD_MAXIMA) {
            throw new IllegalArgumentException("La edad debe estar entre " + EDAD_MINIMA + " y " + EDAD_MAXIMA + " años.");
        }
        this.edad = edad;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        if (!MASCULINO.equals(sexo) && !FEMENINO.equals(sexo)) {
            throw new IllegalArgumentException("El sexo debe ser Masculino o Femenino.");
        }
        this.sexo = sexo;
    }

    /** @return altura en centímetros. */
    public double getAltura() {
        return altura;
    }

    public void setAltura(double altura) {
        if (altura < ALTURA_MINIMA || altura > ALTURA_MAXIMA) {
            throw new IllegalArgumentException("La altura debe estar entre 100 y 250 cm.");
        }
        this.altura = altura;
    }

    /** @return peso en kilogramos. */
    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso < PESO_MINIMO || peso > PESO_MAXIMO) {
            throw new IllegalArgumentException("El peso debe estar entre 30 y 300 kg.");
        }
        this.peso = peso;
    }

    /** @return días de entrenamiento por semana (1 a 7). */
    public int getDiasEntrenamiento() {
        return diasEntrenamiento;
    }

    public void setDiasEntrenamiento(int diasEntrenamiento) {
        if (diasEntrenamiento < DIAS_MINIMO || diasEntrenamiento > DIAS_MAXIMO) {
            throw new IllegalArgumentException("Los días de entrenamiento deben estar entre 1 y 7.");
        }
        this.diasEntrenamiento = diasEntrenamiento;
    }

    /** @return índice de masa corporal (kg / m²). */
    public double calcularIMC() {
        double metros = altura / 100.0;
        return peso / (metros * metros);
    }

    /** @return categoría según el valor del IMC. */
    public String getCategoriaIMC() {
        double imc = calcularIMC();
        if (imc < 18.5) {
            return "Bajo peso";
        } else if (imc < 25) {
            return "Normal";
        } else if (imc < 30) {
            return "Sobrepeso";
        }
        return "Obesidad";
    }

    /** @return tasa metabólica basal (Mifflin-St Jeor): 10*peso + 6,25*altura - 5*edad + 5 (hombre) / -161 (mujer). */
    public double calcularTMB() {
        return 10 * peso + 6.25 * altura - 5 * edad + (MASCULINO.equals(sexo) ? 5 : -161);
    }

    /** @return factor de actividad según los días de entrenamiento: 1-2 días 1,375; 3-5 días 1,55; 6-7 días 1,725. */
    public double getFactorActividad() {
        if (diasEntrenamiento <= 2) {
            return 1.375;
        } else if (diasEntrenamiento <= 5) {
            return 1.55;
        }
        return 1.725;
    }

    /** @return calorías de mantención: TMB x factor de actividad. */
    public double calcularGastoDiario() {
        return calcularTMB() * getFactorActividad();
    }

    /** @return multiplicador mínimo de la mantención según el objetivo (ej.: 1,10 en volumen). */
    protected abstract double getFactorMinimo();

    /** @return multiplicador máximo de la mantención según el objetivo (ej.: 1,15 en volumen). */
    protected abstract double getFactorMaximo();

    /** @return calorías diarias mínimas que necesita consumir, redondeadas de 50 en 50. */
    public int calcularCaloriasMinimas() {
        return redondear(calcularGastoDiario() * getFactorMinimo());
    }

    /** @return calorías diarias máximas que necesita consumir, redondeadas de 50 en 50. */
    public int calcularCaloriasMaximas() {
        return redondear(calcularGastoDiario() * getFactorMaximo());
    }

    private static int redondear(double calorias) {
        return (int) (Math.round(calorias / 50.0) * 50);
    }

    /** @return objetivo del cliente: "Definición", "Mantención" o "Volumen". */
    public abstract String getObjetivo();


}
