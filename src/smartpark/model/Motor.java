package smartpark.model;

import smartpark.enums.JenisKendaraan;

/**
 * Subclass Kendaraan untuk sepeda motor.
 */
public class Motor extends Kendaraan {
    public Motor(String platNomor) {
        super(platNomor);
    }

    @Override
    public JenisKendaraan getJenis() {
        return JenisKendaraan.MOTOR;
    }
}
