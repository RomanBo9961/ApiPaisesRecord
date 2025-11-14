package sena.adso.registropaisesapi;

import sena.adso.dao.CountryRecordDAO;
import sena.adso.model.CountryRecord;
import java.util.List;

public class CountryApiService {

    private CountryApiConsumer apiConsumer;
    private CountryRecordDAO countryDAO;

    public CountryApiService() {
        this.apiConsumer = new CountryApiConsumer();
        this.countryDAO = new CountryRecordDAO();
    }

    /**
     * Importa un país desde la API y lo guarda en la BD
     */
    public CountryRecord importCountryFromApi(String countryName) {
        try {
            System.out.println("🌍 Buscando país en API: " + countryName);

            // Buscar el país en la API
            CountryRecord countryFromApi = apiConsumer.getCountryByName(countryName);

            if (countryFromApi != null) {
                System.out.println("✅ País encontrado en API: " + countryFromApi.getNombrePais());

                // Verificar si ya existe en la BD
                if (!countryDAO.existsByCode(countryFromApi.getCodigoRegistro(), null)) {
                    System.out.println("💾 Guardando país en BD...");

                    // Guardar en la BD
                    boolean saved = countryDAO.create(countryFromApi);
                    if (saved) {
                        System.out.println("✅ País importado exitosamente: " + countryFromApi.getNombrePais());
                        return countryFromApi;
                    } else {
                        System.out.println("❌ Error al guardar en BD");
                    }
                } else {
                    System.out.println("⚠️ El país ya existe en la BD: " + countryName);
                }
            } else {
                System.out.println("❌ País no encontrado en API: " + countryName);
            }

        } catch (Exception e) {
            System.err.println("❌ Error importando país: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Importa todos los países de una región
     */
    public int importCountriesByRegion(String region) {
        int importedCount = 0;

        try {
            System.out.println("🌍 Importando países de región: " + region);

            List<CountryRecord> countriesFromApi = apiConsumer.getCountriesByRegion(region);
            System.out.println("📊 Países encontrados en API: " + countriesFromApi.size());

            for (CountryRecord country : countriesFromApi) {
                if (!countryDAO.existsByCode(country.getCodigoRegistro(), null)) {
                    boolean saved = countryDAO.create(country);
                    if (saved) {
                        importedCount++;
                        System.out.println("✅ Importado: " + country.getNombrePais());
                    }
                } else {
                    System.out.println("⏭️ Ya existe: " + country.getNombrePais());
                }
            }

            System.out.println("🎯 Total países importados: " + importedCount);

        } catch (Exception e) {
            System.err.println("❌ Error importando países de la región: " + e.getMessage());
            e.printStackTrace();
        }

        return importedCount;
    }

    /**
     * Busca países en la API y los muestra
     */
    public List<CountryRecord> searchCountriesInApi(String searchTerm) {
        try {
            List<CountryRecord> allCountries = apiConsumer.getAllCountries();
            return allCountries.stream()
                    .filter(country -> country.getNombrePais().toLowerCase().contains(searchTerm.toLowerCase()))
                    .toList();
        } catch (Exception e) {
            System.err.println("❌ Error buscando países: " + e.getMessage());
            return List.of();
        }
    }
}
