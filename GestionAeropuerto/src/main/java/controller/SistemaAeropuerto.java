/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package controller;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.Pasajero;
import model.Vuelo;

public class SistemaAeropuerto {
    
    // Listas en memoria
    private List<Vuelo> vuelos;
    private List<Pasajero> pasajeros;
    private Map<String, Pasajero> mapaPorDNI;
    
    // Conexión SQLite
    private Connection conexion;
    private static final String URL_BD = "jdbc:sqlite:aeropuerto.db";
    
    public SistemaAeropuerto() {
        vuelos = new ArrayList<>();
        pasajeros = new ArrayList<>();
        mapaPorDNI = new HashMap<>();
        
        conectarBaseDatos();
        inicializarDatos();
        cargarDatosDesdeBD();
    }
    
    // Conecta a SQLite y asegura que existan las tablas
    private void conectarBaseDatos() {
        try {
            conexion = DriverManager.getConnection(URL_BD);
            crearTablas();
        } catch (SQLException e) {
            System.err.println("Error conexión: " + e.getMessage());
        }
    }

    // Crea tablas necesarias para el sistema
    private void crearTablas() {
        try (Statement stmt = conexion.createStatement()) {
            
            stmt.execute("CREATE TABLE IF NOT EXISTS vuelos ("
                        + "codigo TEXT PRIMARY KEY, destino TEXT, hora_salida TEXT, "
                        + "puerta TEXT, precio REAL DEFAULT 0)");

            stmt.execute("CREATE TABLE IF NOT EXISTS pasajeros ("
                        + "documento TEXT PRIMARY KEY, nombre TEXT, equipaje REAL, "
                        + "codigo_vuelo TEXT, estado TEXT, es_vip BOOLEAN, asiento TEXT,"
                        + "FOREIGN KEY (codigo_vuelo) REFERENCES vuelos(codigo))");

            stmt.execute("CREATE TABLE IF NOT EXISTS usuarios (usuario TEXT PRIMARY KEY, password TEXT, rol TEXT)");
            stmt.execute("INSERT OR IGNORE INTO usuarios VALUES ('admin', '123', 'ADMINISTRADOR')");

            stmt.execute("CREATE TABLE IF NOT EXISTS destinos (codigo TEXT PRIMARY KEY, ciudad TEXT, pais TEXT, estado TEXT)");
            stmt.execute("INSERT OR IGNORE INTO destinos VALUES ('TRU','TRUJILLO','PERU','ACTIVO')");
            stmt.execute("INSERT OR IGNORE INTO destinos VALUES ('LIM','LIMA','PERU','ACTIVO')");
            stmt.execute("INSERT OR IGNORE INTO destinos VALUES ('CJM','CAJAMARCA','PERU','ACTIVO')");

            stmt.execute("CREATE TABLE IF NOT EXISTS aerolineas (codigo TEXT PRIMARY KEY, nombre TEXT, pais TEXT)");
            stmt.execute("INSERT OR IGNORE INTO aerolineas VALUES ('LA','LATAM Airlines','Chile/Perú')");

            stmt.execute("CREATE TABLE IF NOT EXISTS incidencias ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, descripcion TEXT, fecha TEXT, estado TEXT)");

        } catch (SQLException e) {}
    }

    // Carga vuelos por defecto si la BD está vacía
    private void inicializarDatos() {
        if (getVuelos().isEmpty()) {
            registrarVuelo(new Vuelo("LA2025", "Trujillo", "14:00", "G01", 120.00));
            registrarVuelo(new Vuelo("AA500", "Lima", "18:30", "G04", 85.50));
            registrarVuelo(new Vuelo("LC300", "Cajamarca", "09:15", "G02", 95.00));
        }
    }

    // --- GESTIÓN VUELOS ---

    // Registra vuelo en BD y lista interna
    public boolean registrarVuelo(Vuelo v) {
        try (PreparedStatement ps = conexion.prepareStatement("INSERT OR IGNORE INTO vuelos VALUES(?,?,?,?,?)")) {
            ps.setString(1, v.getCodigo());
            ps.setString(2, v.getDestino());
            ps.setString(3, v.getHoraSalida());
            ps.setString(4, v.getPuerta());
            ps.setDouble(5, v.getPrecio());
            if (ps.executeUpdate() > 0) { vuelos.add(v); return true; }
        } catch (SQLException e) {}
        return false;
    }
    
    // Actualiza vuelo en BD y en memoria
    public void actualizarVuelo(Vuelo v) {
        try (PreparedStatement ps = conexion.prepareStatement(
                "UPDATE vuelos SET destino=?, hora_salida=?, puerta=?, precio=? WHERE codigo=?")) {

            ps.setString(1, v.getDestino());
            ps.setString(2, v.getHoraSalida());
            ps.setString(3, v.getPuerta());
            ps.setDouble(4, v.getPrecio());
            ps.setString(5, v.getCodigo());
            ps.executeUpdate();

            for (Vuelo ex : vuelos)
                if (ex.getCodigo().equals(v.getCodigo())) {
                    ex.setDestino(v.getDestino());
                    ex.setHoraSalida(v.getHoraSalida());
                    ex.setPuerta(v.getPuerta());
                    ex.setPrecio(v.getPrecio());
                    break;
                }

        } catch (SQLException e) {}
    }
    
    // Elimina vuelo de BD y memoria
    public void eliminarVuelo(String cod) {
        try (PreparedStatement ps = conexion.prepareStatement("DELETE FROM vuelos WHERE codigo=?")) {
            ps.setString(1, cod);
            ps.executeUpdate();
            vuelos.removeIf(v -> v.getCodigo().equals(cod));
        } catch (SQLException e) {}
    }

    // --- GESTIÓN PASAJEROS ---

    // Registra pasajero nuevo
    public boolean registrarPasajero(String nombre, String doc, double peso, Vuelo vuelo, boolean esVip) {
        if (mapaPorDNI.containsKey(doc)) return false;
        
        try (PreparedStatement ps = conexion.prepareStatement("INSERT INTO pasajeros VALUES(?,?,?,?,?,?,?)")) {
            ps.setString(1, doc);
            ps.setString(2, nombre);
            ps.setDouble(3, peso);
            ps.setString(4, vuelo.getCodigo());
            ps.setString(5, "CHECK_IN");
            ps.setBoolean(6, esVip);
            ps.setString(7, "SIN_ASIGNAR");
            ps.executeUpdate();
            
            Pasajero p = new Pasajero(nombre, doc, peso, vuelo);
            p.setEsVip(esVip);
            
            pasajeros.add(p);
            mapaPorDNI.put(doc, p);
            return true;
        } catch (SQLException e) { return false; }
    }

    // Carga pasajeros desde BD
    private void cargarDatosDesdeBD() {
        getVuelos();
        try (Statement s = conexion.createStatement(); ResultSet rs = s.executeQuery("SELECT * FROM pasajeros")) {
            while (rs.next()) {
                Vuelo v = buscarVueloPorCodigo(rs.getString("codigo_vuelo"));
                if (v != null) {
                    Pasajero p = new Pasajero(
                            rs.getString("nombre"),
                            rs.getString("documento"),
                            rs.getDouble("equipaje"),
                            v
                    );

                    p.setEsVip(rs.getBoolean("es_vip"));
                    p.setAsiento(rs.getString("asiento"));
                    
                    pasajeros.add(p);
                    mapaPorDNI.put(rs.getString("documento"), p);
                }
            }
        } catch (SQLException e) {}
    }

    // Busca vuelo en lista interna
    private Vuelo buscarVueloPorCodigo(String cod) {
        for (Vuelo v : vuelos)
            if (v.getCodigo().equals(cod))
                return v;
        return null;
    }
    
    // Retorna lista de vuelos desde BD
    public List<Vuelo> getVuelos() {
        List<Vuelo> lista = new ArrayList<>();
        try (Statement s = conexion.createStatement(); 
             ResultSet rs = s.executeQuery("SELECT * FROM vuelos")) {
            while (rs.next())
                lista.add(new Vuelo(rs.getString(1), rs.getString(2), rs.getString(3),
                                    rs.getString(4), rs.getDouble(5)));
        } catch (SQLException e) {}

        this.vuelos = lista;
        return lista;
    }
    
    public List<Pasajero> getPasajeros() { return pasajeros; }
    
    // Elimina pasajero de BD y memoria
    public void eliminarPasajero(String doc) {
         try (PreparedStatement ps = conexion.prepareStatement("DELETE FROM pasajeros WHERE documento=?")) {
            ps.setString(1, doc);
            ps.executeUpdate();
            Pasajero p = mapaPorDNI.get(doc);
            if (p != null) {
                pasajeros.remove(p);
                mapaPorDNI.remove(doc);
            }
        } catch (SQLException e) {}
    }
    
    // Actualiza datos del pasajero (permite cambiar DNI)
    public void actualizarPasajeroEnBD(Pasajero p, String dniOriginal) {
         try (PreparedStatement ps = conexion.prepareStatement(
                 "UPDATE pasajeros SET documento=?, nombre=?, equipaje=?, codigo_vuelo=?, es_vip=? WHERE documento=?")) {

            ps.setString(1, p.getDocumento());
            ps.setString(2, p.getNombre());
            ps.setDouble(3, p.getEquipaje());
            ps.setString(4, p.getVuelo().getCodigo());
            ps.setBoolean(5, p.isEsVip());
            ps.setString(6, dniOriginal);
            ps.executeUpdate();

            mapaPorDNI.remove(dniOriginal);
            mapaPorDNI.put(p.getDocumento(), p);

        } catch (SQLException e) {
            System.err.println("Error al actualizar: " + e.getMessage());
        }
    }
    
    // Cambia estado del pasajero (check-in, embarcado, etc.)
    public void actualizarEstadoPasajero(String doc, String estado) {
        try (PreparedStatement ps = conexion.prepareStatement(
                "UPDATE pasajeros SET estado=? WHERE documento=?")) {
            ps.setString(1, estado);
            ps.setString(2, doc);
            ps.executeUpdate();
        } catch (SQLException e) {}
    }
    
    // --- USUARIOS ---

    public boolean validarLogin(String u, String p) {
        try (PreparedStatement ps = conexion.prepareStatement(
                "SELECT * FROM usuarios WHERE usuario=? AND password=?")) {
            ps.setString(1, u);
            ps.setString(2, p);
            return ps.executeQuery().next();
        } catch (SQLException e) { return false; }
    }
    
    public String obtenerRol(String u, String p) {
        try (PreparedStatement ps = conexion.prepareStatement(
                "SELECT rol FROM usuarios WHERE usuario=? AND password=?")) {
            ps.setString(1, u);
            ps.setString(2, p);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("rol");
        } catch (SQLException e) {}
        return null;
    }
    
    public boolean actualizarUsuario(String usuario, String password, String rol) {
        try (PreparedStatement ps = conexion.prepareStatement(
                "UPDATE usuarios SET password=?, rol=? WHERE usuario=?")) {
            ps.setString(1, password);
            ps.setString(2, rol);
            ps.setString(3, usuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
    
    // --- DESTINOS ---

    public boolean registrarDestino(String cod, String ciudad, String pais, String estado) {
        try (PreparedStatement ps = conexion.prepareStatement(
                "INSERT INTO destinos VALUES(?,?,?,?)")) {
            ps.setString(1, cod);
            ps.setString(2, ciudad);
            ps.setString(3, pais);
            ps.setString(4, estado);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { return false; }
    }

    public void eliminarDestino(String cod) {
        try (PreparedStatement ps = conexion.prepareStatement(
                "DELETE FROM destinos WHERE codigo=?")) {
            ps.setString(1, cod);
            ps.executeUpdate();
        } catch (SQLException e) {}
    }
    
    public void cambiarEstadoDestino(String cod, String nuevoEstado) {
        try (PreparedStatement ps = conexion.prepareStatement(
                "UPDATE destinos SET estado=? WHERE codigo=?")) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, cod);
            ps.executeUpdate();
        } catch (SQLException e) {}
    }
    
    // Cierra conexión segura
    public void cerrarConexion() {
        try { if (conexion != null) conexion.close(); } catch (SQLException e) {}
    }
    
    // --- AEROLÍNEAS ---

    public boolean registrarAerolinea(String cod, String nombre, String pais) {
        try (PreparedStatement ps = conexion.prepareStatement(
                "INSERT INTO aerolineas VALUES(?,?,?)")) {
            ps.setString(1, cod);
            ps.setString(2, nombre);
            ps.setString(3, pais);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { return false; }
    }

    public void actualizarAerolinea(String cod, String nombre, String pais) {
        try (PreparedStatement ps = conexion.prepareStatement(
                "UPDATE aerolineas SET nombre=?, pais=? WHERE codigo=?")) {
            ps.setString(1, nombre);
            ps.setString(2, pais);
            ps.setString(3, cod);
            ps.executeUpdate();
        } catch (SQLException e) {}
    }

    public void eliminarAerolinea(String cod) {
        try (PreparedStatement ps = conexion.prepareStatement(
                "DELETE FROM aerolineas WHERE codigo=?")) {
            ps.setString(1, cod);
            ps.executeUpdate();
        } catch (SQLException e) {}
    }
    
    // Registra incidencia con fecha automática
    public boolean registrarIncidencia(String descripcion) {
        String sql = "INSERT INTO incidencias(descripcion, fecha, estado) "
                   + "VALUES(?, datetime('now','localtime'), 'PENDIENTE')";
        
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, descripcion);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error incidencia: " + e.getMessage());
            return false;
        }
    }
}
