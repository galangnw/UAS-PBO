package smartpark.model;

import smartpark.enums.JenisKendaraan;

/**
 * Subclass Kendaraan untuk mobil.
 */
public class Mobil extends Kendaraan {
    public Mobil(String platNomor) {
        super(platNomor);
    }

    @Override
    public JenisKendaraan getJenis() {
        return JenisKendaraan.MOBIL;
    }
}
