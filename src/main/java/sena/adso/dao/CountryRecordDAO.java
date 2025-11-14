package sena.adso.dao;

import sena.adso.model.CountryRecord;
import sena.adso.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CountryRecordDAO {

    public List<CountryRecord> findAll() {
        List<CountryRecord> countries = new ArrayList<>();
        String sql = "SELECT * FROM country_records ORDER BY id";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                countries.add(mapResultSetToCountry(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return countries;
    }

    public CountryRecord findById(int id) {
        String sql = "SELECT * FROM country_records WHERE id = ?";
        CountryRecord country = null;

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    country = mapResultSetToCountry(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return country;
    }

    public boolean create(CountryRecord country) {
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.err.println("❌ No hay conexión a BD");
                return false;
            }

            String sql = "INSERT INTO country_records (codigo_registro, nombre_pais, capital, region) VALUES (?, ?, ?, ?)";
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            stmt.setString(1, country.getCodigoRegistro());
            stmt.setString(2, country.getNombrePais());
            stmt.setString(3, country.getCapital());
            stmt.setString(4, country.getRegion());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        country.setId(generatedKeys.getInt(1));
                    }
                }
                System.out.println("✅ País creado: " + country.getNombrePais());
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Error creando país: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(null, stmt, conn);
        }
        return false;
    }

    public boolean update(CountryRecord country) {
        String sql = "UPDATE country_records SET codigo_registro = ?, nombre_pais = ?, codigo_pais = ?, "
                + "capital = ?, region = ?, poblacion = ?, area = ?, idiomas = ?, moneda = ?, "
                + "bandera_url = ?, latitud = ?, nombre_viajero = ?, email_viajero = ?, fecha_visita = ?, "
                + "duracion_estadia = ?, proposito = ?, calificacion = ?, experiencia = ?, recomendado = ?, "
                + "fecha_registro = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            setCountryParameters(stmt, country);
            stmt.setInt(21, country.getId());

            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM country_records WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public boolean existsByCode(String codigoRegistro, Integer excludeId) {
        String sql = "SELECT COUNT(*) FROM country_records WHERE codigo_registro = ?";
        if (excludeId != null) {
            sql += " AND id != ?";
        }

        try (Connection conn = DatabaseConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, codigoRegistro);
            if (excludeId != null) {
                stmt.setInt(2, excludeId);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private CountryRecord mapResultSetToCountry(ResultSet rs) throws SQLException {
        CountryRecord country = new CountryRecord();
        country.setId(rs.getInt("id"));
        country.setCodigoRegistro(rs.getString("codigo_registro"));
        country.setNombrePais(rs.getString("nombre_pais"));
        country.setCodigoPais(rs.getString("codigo_pais"));
        country.setCapital(rs.getString("capital"));
        country.setRegion(rs.getString("region"));
        country.setPoblacion(rs.getLong("poblacion"));
        country.setArea(rs.getString("area"));
        country.setIdiomas(rs.getString("idiomas"));
        country.setMoneda(rs.getString("moneda"));
        country.setBanderaUrl(rs.getString("bandera_url"));

        Double latitud = rs.getDouble("latitud");
        if (!rs.wasNull()) {
            country.setLatitud(latitud);
        }

        country.setNombreViajero(rs.getString("nombre_viajero"));
        country.setEmailViajero(rs.getString("email_viajero"));
        country.setFechaVisita(rs.getDate("fecha_visita"));

        Integer duracionEstadia = rs.getInt("duracion_estadia");
        if (!rs.wasNull()) {
            country.setDuracionEstadia(duracionEstadia);
        }

        country.setProposito(rs.getString("proposito"));

        Integer calificacion = rs.getInt("calificacion");
        if (!rs.wasNull()) {
            country.setCalificacion(calificacion);
        }

        country.setExperiencia(rs.getString("experiencia"));
        country.setRecomendado(rs.getBoolean("recomendado"));
        country.setFechaRegistro(rs.getDate("fecha_registro"));

        return country;
    }

    private void closeResources(ResultSet rs, PreparedStatement stmt, Connection conn) {
        try {
            if (rs != null) {
                rs.close();
            }
            if (stmt != null) {
                stmt.close();
            }
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException e) {
            System.err.println("❌ Error cerrando recursos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setCountryParameters(PreparedStatement stmt, CountryRecord country) throws SQLException {
        stmt.setString(1, country.getCodigoRegistro());
        stmt.setString(2, country.getNombrePais());
        stmt.setString(3, country.getCodigoPais());
        stmt.setString(4, country.getCapital());
        stmt.setString(5, country.getRegion());

        if (country.getPoblacion() != null) {
            stmt.setLong(6, country.getPoblacion());
        } else {
            stmt.setNull(6, Types.BIGINT);
        }

        stmt.setString(7, country.getArea());
        stmt.setString(8, country.getIdiomas());
        stmt.setString(9, country.getMoneda());
        stmt.setString(10, country.getBanderaUrl());

        if (country.getLatitud() != null) {
            stmt.setDouble(11, country.getLatitud());
        } else {
            stmt.setNull(11, Types.DOUBLE);
        }

        stmt.setString(12, country.getNombreViajero());
        stmt.setString(13, country.getEmailViajero());

        if (country.getFechaVisita() != null) {
            stmt.setDate(14, country.getFechaVisita());
        } else {
            stmt.setNull(14, Types.DATE);
        }

        if (country.getDuracionEstadia() != null) {
            stmt.setInt(15, country.getDuracionEstadia());
        } else {
            stmt.setNull(15, Types.INTEGER);
        }

        stmt.setString(16, country.getProposito());

        if (country.getCalificacion() != null) {
            stmt.setInt(17, country.getCalificacion());
        } else {
            stmt.setNull(17, Types.INTEGER);
        }

        stmt.setString(18, country.getExperiencia());
        stmt.setBoolean(19, country.getRecomendado() != null ? country.getRecomendado() : false);

        if (country.getFechaRegistro() != null) {
            stmt.setDate(20, country.getFechaRegistro());
        } else {
            stmt.setNull(20, Types.DATE);
        }
    }
}
