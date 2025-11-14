package sena.adso.servlet;

import com.google.gson.Gson;
import sena.adso.registropaisesapi.CountryApiService;
import sena.adso.registropaisesapi.CountryApiConsumer;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "CountryExternalApiServlet", urlPatterns = {"/api/paises"})
public class CountryExternalApiServlet extends HttpServlet {

    private CountryApiService apiService;
    private CountryApiConsumer apiConsumer;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        super.init();
        this.apiService = new CountryApiService();
        this.apiConsumer = new CountryApiConsumer();
        this.gson = new Gson();
        System.out.println("✅ CountryExternalApiServlet iniciado correctamente");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");
        System.out.println("🌍 Acción API solicitada: " + action);

        try {
            if ("searchApi".equals(action)) {
                String searchTerm = request.getParameter("q");
                if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                    var countries = apiConsumer.getAllCountries().stream()
                            .filter(c -> c.getNombrePais().toLowerCase().contains(searchTerm.toLowerCase()))
                            .toList();

                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("data", countries);
                    out.print(gson.toJson(result));
                } else {
                    sendErrorResponse(out, "Término de búsqueda no proporcionado");
                }

            } else if ("getFromApi".equals(action)) {
                String countryName = request.getParameter("country");
                if (countryName != null && !countryName.trim().isEmpty()) {
                    var country = apiConsumer.getCountryByName(countryName);

                    Map<String, Object> result = new HashMap<>();
                    if (country != null) {
                        result.put("success", true);
                        result.put("data", country);
                    } else {
                        result.put("success", false);
                        result.put("message", "País no encontrado en la API: " + countryName);
                    }
                    out.print(gson.toJson(result));
                } else {
                    sendErrorResponse(out, "Nombre de país no proporcionado");
                }

            } else if ("getRegions".equals(action)) {
                String[] regions = {"Africa", "Americas", "Asia", "Europe", "Oceania"};

                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("data", regions);
                out.print(gson.toJson(result));

            } else {
                sendErrorResponse(out, "Acción no válida. Usa: searchApi, getFromApi, getRegions");
            }

        } catch (Exception e) {
            System.err.println("❌ Error en CountryExternalApiServlet: " + e.getMessage());
            e.printStackTrace();
            sendErrorResponse(out, "Error al consumir API: " + e.getMessage());
        } finally {
            out.close();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");

        try {
            if ("importCountry".equals(action)) {
                String countryName = request.getParameter("countryName");
                if (countryName != null && !countryName.trim().isEmpty()) {
                    var importedCountry = apiService.importCountryFromApi(countryName);

                    Map<String, Object> result = new HashMap<>();
                    if (importedCountry != null) {
                        result.put("success", true);
                        result.put("message", "País importado exitosamente");
                        result.put("data", importedCountry);
                    } else {
                        result.put("success", false);
                        result.put("message", "No se pudo importar el país: " + countryName);
                    }
                    out.print(gson.toJson(result));
                } else {
                    sendErrorResponse(out, "Nombre de país no proporcionado");
                }

            } else if ("importRegion".equals(action)) {
                String region = request.getParameter("region");
                if (region != null && !region.trim().isEmpty()) {
                    int importedCount = apiService.importCountriesByRegion(region);

                    Map<String, Object> result = new HashMap<>();
                    result.put("success", true);
                    result.put("message", "Se importaron " + importedCount + " países de la región " + region);
                    result.put("importedCount", importedCount);
                    out.print(gson.toJson(result));
                } else {
                    sendErrorResponse(out, "Región no proporcionada");
                }

            } else {
                sendErrorResponse(out, "Acción POST no válida. Usa: importCountry, importRegion");
            }

        } catch (Exception e) {
            System.err.println("❌ Error en POST CountryExternalApiServlet: " + e.getMessage());
            e.printStackTrace();
            sendErrorResponse(out, "Error al procesar solicitud: " + e.getMessage());
        } finally {
            out.close();
        }
    }

    private void sendErrorResponse(PrintWriter out, String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", message);
        out.print(gson.toJson(result));
    }
}
