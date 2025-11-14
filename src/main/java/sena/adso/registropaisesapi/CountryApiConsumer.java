package sena.adso.registropaisesapi;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import sena.adso.model.CountryRecord;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CountryApiConsumer {

    private static final String API_BASE_URL = "https://restcountries.com/v3.1";
    private Gson gson;

    public CountryApiConsumer() {
        this.gson = new Gson();
    }

    /**
     * Obtiene todos los países de la API
     */
    public List<CountryRecord> getAllCountries() {
        List<CountryRecord> countries = new ArrayList<>();

        try {
            URL url = new URL(API_BASE_URL + "/all");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                throw new RuntimeException("Error HTTP: " + conn.getResponseCode());
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );

            JsonArray jsonArray = JsonParser.parseReader(reader).getAsJsonArray();

            for (int i = 0; i < jsonArray.size(); i++) {
                JsonObject countryJson = jsonArray.get(i).getAsJsonObject();
                CountryRecord country = convertJsonToCountryRecord(countryJson);
                if (country != null) {
                    countries.add(country);
                }
            }

            conn.disconnect();

        } catch (Exception e) {
            System.err.println("Error al consumir API: " + e.getMessage());
            e.printStackTrace();
        }

        return countries;
    }

    /**
     * Busca un país por nombre
     */
    public CountryRecord getCountryByName(String countryName) {
        try {
            URL url = new URL(API_BASE_URL + "/name/" + countryName);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                return null;
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );

            JsonArray jsonArray = JsonParser.parseReader(reader).getAsJsonArray();
            if (jsonArray.size() > 0) {
                JsonObject countryJson = jsonArray.get(0).getAsJsonObject();
                return convertJsonToCountryRecord(countryJson);
            }

            conn.disconnect();

        } catch (Exception e) {
            System.err.println("Error al buscar país: " + e.getMessage());
        }

        return null;
    }

    /**
     * Busca un país por código alpha3
     */
    public CountryRecord getCountryByCode(String countryCode) {
        try {
            URL url = new URL(API_BASE_URL + "/alpha/" + countryCode);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                return null;
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );

            JsonObject countryJson = JsonParser.parseReader(reader).getAsJsonObject();
            return convertJsonToCountryRecord(countryJson);

        } catch (Exception e) {
            System.err.println("Error al buscar país por código: " + e.getMessage());
        }

        return null;
    }

    /**
     * Convierte JSON de la API a CountryRecord
     */
    private CountryRecord convertJsonToCountryRecord(JsonObject countryJson) {
        try {
            CountryRecord country = new CountryRecord();

            // Información básica del país
            JsonObject nameObj = countryJson.getAsJsonObject("name");
            if (nameObj != null) {
                country.setNombrePais(nameObj.get("common").getAsString());
            }

            // Códigos del país
            if (countryJson.has("cca2")) {
                country.setCodigoPais(countryJson.get("cca2").getAsString());
            }

            if (countryJson.has("cca3")) {
                country.setCodigoRegistro(countryJson.get("cca3").getAsString());
            }

            // Capital
            if (countryJson.has("capital") && countryJson.get("capital").isJsonArray()) {
                JsonArray capitalArray = countryJson.getAsJsonArray("capital");
                if (capitalArray.size() > 0) {
                    country.setCapital(capitalArray.get(0).getAsString());
                }
            }

            // Región
            if (countryJson.has("region")) {
                country.setRegion(countryJson.get("region").getAsString());
            }

            // Población
            if (countryJson.has("population")) {
                country.setPoblacion(countryJson.get("population").getAsLong());
            }

            // Área
            if (countryJson.has("area")) {
                country.setArea(countryJson.get("area").getAsString() + " km²");
            }

            // Idiomas
            if (countryJson.has("languages")) {
                JsonObject languagesObj = countryJson.getAsJsonObject("languages");
                StringBuilder languages = new StringBuilder();
                languagesObj.entrySet().forEach(entry -> {
                    if (languages.length() > 0) {
                        languages.append(", ");
                    }
                    languages.append(entry.getValue().getAsString());
                });
                country.setIdiomas(languages.toString());
            }

            // Moneda
            if (countryJson.has("currencies")) {
                JsonObject currenciesObj = countryJson.getAsJsonObject("currencies");
                StringBuilder currencies = new StringBuilder();
                currenciesObj.entrySet().forEach(entry -> {
                    if (currencies.length() > 0) {
                        currencies.append(", ");
                    }
                    JsonObject currency = entry.getValue().getAsJsonObject();
                    currencies.append(currency.get("name").getAsString());
                });
                country.setMoneda(currencies.toString());
            }

            // Bandera
            if (countryJson.has("flags")) {
                JsonObject flagsObj = countryJson.getAsJsonObject("flags");
                if (flagsObj.has("png")) {
                    country.setBanderaUrl(flagsObj.get("png").getAsString());
                }
            }

            // Latitud y longitud (primer elemento de latlng)
            if (countryJson.has("latlng") && countryJson.get("latlng").isJsonArray()) {
                JsonArray latlngArray = countryJson.getAsJsonArray("latlng");
                if (latlngArray.size() > 0) {
                    country.setLatitud(latlngArray.get(0).getAsDouble());
                }
            }

            // Fecha de registro actual
            country.setFechaRegistro(Date.valueOf(LocalDate.now()));

            return country;

        } catch (Exception e) {
            System.err.println("Error convirtiendo JSON a CountryRecord: " + e.getMessage());
            return null;
        }
    }

    /**
     * Busca países por región
     */
    public List<CountryRecord> getCountriesByRegion(String region) {
        List<CountryRecord> countries = new ArrayList<>();

        try {
            URL url = new URL(API_BASE_URL + "/region/" + region);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Accept", "application/json");

            if (conn.getResponseCode() != 200) {
                return countries;
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );

            JsonArray jsonArray = JsonParser.parseReader(reader).getAsJsonArray();

            for (int i = 0; i < jsonArray.size(); i++) {
                JsonObject countryJson = jsonArray.get(i).getAsJsonObject();
                CountryRecord country = convertJsonToCountryRecord(countryJson);
                if (country != null) {
                    countries.add(country);
                }
            }

            conn.disconnect();

        } catch (Exception e) {
            System.err.println("Error al buscar países por región: " + e.getMessage());
        }

        return countries;
    }
}
