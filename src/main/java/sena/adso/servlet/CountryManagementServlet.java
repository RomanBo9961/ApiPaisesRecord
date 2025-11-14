package sena.adso.servlet;

import com.google.gson.Gson;
import sena.adso.dao.CountryRecordDAO;
import sena.adso.model.CountryRecord;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "CountryManagementServlet", urlPatterns = {"/pais"})
public class CountryManagementServlet extends HttpServlet {

    private CountryRecordDAO countryDAO;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        super.init();
        countryDAO = new CountryRecordDAO();
        gson = new Gson();
        System.out.println("✅ CountryManagementServlet iniciado correctamente");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String action = request.getParameter("action");

        try {
            if ("getAll".equals(action)) {
                List<CountryRecord> countries = countryDAO.findAll();
                Map<String, Object> result = new HashMap<>();
                result.put("success", true);
                result.put("data", countries);
                out.print(gson.toJson(result));

            } else if ("getById".equals(action)) {
                String idStr = request.getParameter("id");
                if (idStr != null && !idStr.isEmpty()) {
                    int id = Integer.parseInt(idStr);
                    CountryRecord pais = countryDAO.findById(id);

                    Map<String, Object> result = new HashMap<>();
                    if (pais != null) {
                        result.put("success", true);
                        result.put("data", pais);
                    } else {
                        result.put("success", false);
                        result.put("message", "Registro de país no encontrado");
                    }
                    out.print(gson.toJson(result));
                } else {
                    sendErrorResponse(out, "ID no proporcionado");
                }

            } else {
                sendErrorResponse(out, "Acción no válida");
            }

        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, "Error al procesar la solicitud: " + e.getMessage());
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
            if ("create".equals(action)) {
                CountryRecord pais = extractCountryFromRequest(request);

                if (countryDAO.existsByCode(pais.getCodigoRegistro(), null)) {
                    sendErrorResponse(out, "Ya existe un registro con ese código de registro");
                    return;
                }

                boolean success = countryDAO.create(pais);

                Map<String, Object> result = new HashMap<>();
                result.put("success", success);
                if (success) {
                    result.put("message", "Registro de país creado exitosamente");
                    result.put("data", pais);
                } else {
                    result.put("message", "Error al crear el registro");
                }
                out.print(gson.toJson(result));

            } else if ("update".equals(action)) {
                String idStr = request.getParameter("id");
                if (idStr != null && !idStr.isEmpty()) {
                    int id = Integer.parseInt(idStr);
                    CountryRecord pais = extractCountryFromRequest(request);
                    pais.setId(id);

                    if (countryDAO.existsByCode(pais.getCodigoRegistro(), id)) {
                        sendErrorResponse(out, "Ya existe otro registro con ese código de registro");
                        return;
                    }

                    boolean success = countryDAO.update(pais);

                    Map<String, Object> result = new HashMap<>();
                    result.put("success", success);
                    if (success) {
                        result.put("message", "Registro actualizado exitosamente");
                        result.put("data", pais);
                    } else {
                        result.put("message", "Error al actualizar el registro");
                    }
                    out.print(gson.toJson(result));
                } else {
                    sendErrorResponse(out, "ID no proporcionado");
                }

            } else {
                sendErrorResponse(out, "Acción no válida");
            }

        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, "Error al procesar la solicitud: " + e.getMessage());
        } finally {
            out.close();
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            String idStr = request.getParameter("id");
            if (idStr != null && !idStr.isEmpty()) {
                int id = Integer.parseInt(idStr);
                boolean success = countryDAO.delete(id);

                Map<String, Object> result = new HashMap<>();
                result.put("success", success);
                if (success) {
                    result.put("message", "Registro eliminado exitosamente");
                } else {
                    result.put("message", "Error al eliminar el registro");
                }
                out.print(gson.toJson(result));
            } else {
                sendErrorResponse(out, "ID no proporcionado");
            }

        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, "Error al procesar la solicitud: " + e.getMessage());
        } finally {
            out.close();
        }
    }

    private CountryRecord extractCountryFromRequest(HttpServletRequest request) {
        CountryRecord country = new CountryRecord();

        country.setCodigoRegistro(request.getParameter("codigoRegistro"));
        country.setNombrePais(request.getParameter("nombrePais"));
        country.setCodigoPais(request.getParameter("codigoPais"));
        country.setCapital(request.getParameter("capital"));
        country.setRegion(request.getParameter("region"));

        String poblacion = request.getParameter("poblacion");
        if (poblacion != null && !poblacion.isEmpty()) {
            country.setPoblacion(Long.parseLong(poblacion));
        }

        country.setArea(request.getParameter("area"));
        country.setIdiomas(request.getParameter("idiomas"));
        country.setMoneda(request.getParameter("moneda"));
        country.setBanderaUrl(request.getParameter("banderaUrl"));

        String latitud = request.getParameter("latitud");
        if (latitud != null && !latitud.isEmpty()) {
            country.setLatitud(Double.parseDouble(latitud));
        }

        country.setNombreViajero(request.getParameter("nombreViajero"));
        country.setEmailViajero(request.getParameter("emailViajero"));

        String fechaVisita = request.getParameter("fechaVisita");
        if (fechaVisita != null && !fechaVisita.isEmpty()) {
            country.setFechaVisita(Date.valueOf(fechaVisita));
        }

        String duracionEstadia = request.getParameter("duracionEstadia");
        if (duracionEstadia != null && !duracionEstadia.isEmpty()) {
            country.setDuracionEstadia(Integer.parseInt(duracionEstadia));
        }

        country.setProposito(request.getParameter("proposito"));

        String calificacion = request.getParameter("calificacion");
        if (calificacion != null && !calificacion.isEmpty()) {
            country.setCalificacion(Integer.parseInt(calificacion));
        }

        country.setExperiencia(request.getParameter("experiencia"));

        String recomendado = request.getParameter("recomendado");
        if (recomendado != null && !recomendado.isEmpty()) {
            country.setRecomendado(Boolean.parseBoolean(recomendado));
        }

        String fechaRegistro = request.getParameter("fechaRegistro");
        if (fechaRegistro != null && !fechaRegistro.isEmpty()) {
            country.setFechaRegistro(Date.valueOf(fechaRegistro));
        }

        return country;
    }

    private void sendErrorResponse(PrintWriter out, String message) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", false);
        result.put("message", message);
        out.print(gson.toJson(result));
    }
}
