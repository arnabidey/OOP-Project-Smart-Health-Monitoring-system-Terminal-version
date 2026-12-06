import java.io.Serializable;

public class HealthProfile implements Serializable {
    private static final long serialVersionUID = 1L;
    public int userId, age;
    public String gender, bloodGroup, allergies, conditions;
    public double heightCm, weightKg;

    public double bmi() {
        if (heightCm <= 0) return 0;
        double m = heightCm / 100.0;
        return weightKg / (m * m);
    }

    public String bmiCategory() {
        double b = bmi();
        if (b == 0) return "N/A";
        if (b < 18.5) return "Underweight";
        if (b < 25) return "Normal";
        if (b < 30) return "Overweight";
        return "Obese";
    }
}
