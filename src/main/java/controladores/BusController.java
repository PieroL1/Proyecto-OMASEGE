package controladores;

import static libreriaUdemsi.funciones.libreriaGeneral.doGenerarJNDI;
import jakarta.inject.*;
import jakarta.enterprise.context.*;
import jakarta.faces.context.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;
import javax.naming.*;
import lombok.*;
import net.sf.jasperreports.engine.JasperPrint;
import org.primefaces.event.*;
import org.primefaces.PrimeFaces;
import ejbBuses.ejb.negocio.*;
import ejbBuses.entidades.*;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.component.UIInput;
import jakarta.faces.model.SelectItem;
import java.text.SimpleDateFormat;
import ejbPasaporte.ejb.negocio.ejbPspFxaEstudianteServiceLocal;
import ejbPasaporte.entidades.ejbPspFxaEstudiante;

@Named(value = "busController")
@SessionScoped
@Getter
@Setter
public class BusController implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    GeneralController generalController;

    // 1. Atributos de la pantalla
    // Controla si se muestra la lista o no (ej: panel de filtros vs. tabla)
    // ===== EDICIÓN CONDUCTOR =====
    private boolean blnEditarCond = false;
    private ejbBsMsgConductor conductorEdit;   // el que se está editando

// ===== EDITAR BUS =====
    private boolean blnEditarBus;      // muestra bloque editar bus
    private ejbBsMsgBus busEditar;     // objeto seleccionado para editar

    // ===== FILTRO =====
    private String estadoFiltro = "";   // lo que el usuario elige en el combo

    // ===== PERSONA NATURAL (búsqueda) =====
    private ejbBsDrtPersonanaturalServiceLocal srvPersonaNatural;
    private List<ejbBsDrtPersonanatural> lstPersonasEncontradas = new ArrayList<>();
    private ejbBsDrtPersonanatural personaSeleccionada;

    //NUEVA IMPPLEMENTACION DE GUARDAR
    private ejbBsMsgConductor clsMsgConductor;
    private ejbBsMsgBus clsMsgBus;

    private Integer idDirSeleccionado = null;
    private ejbBsMsgConductor conductorNuevo;

    // ===== Form Registro Conductor (inputs) =====
    private String licencia;
    private Integer experiencia;
    private String estado;

    // ===== NUEVOS CAMPOS LICENCIA =====
    private Date vigenciaLicencia;
    private String estadoLicencia;
    private String categoriaLicencia;

    private Date fechaRegistro;
    private Date fechaActualizacion;
    
    

    // DNI o NOMBRE
    private String tipoBusqueda = "DNI";   // valor por defecto

    // ===== CONDUCTORES =====
    private List<ejbBsMsgConductor> lstConductores = new ArrayList<>();
    private ejbBsMsgConductorServiceLocal srvConductor;

    // ===== BUSES =====
    private List<ejbBsMsgBus> lstBuses = new ArrayList<>();
    private ejbBsMsgBusServiceLocal srvBus;

    // ===== SOLICITUDES =====
    private List<ejbBsMsgSolicitud> lstSolicitudes = new ArrayList<>();
    private ejbBsMsgSolicitudServiceLocal srvSolicitud;

    // campos a mostrar en labels
    private String txtNombres;
    private String txtApellidos;
    private String txtDni;

    //    REGRISTRAR CONDUCTOR
    private boolean blnListaRegistroCond;      // muestra tabla
    private boolean blnBusquedaUsuario;   // muestra formulario "nuevo"
    private boolean blnGuardadoCond;  // Bloque 4

    //    REGISTRAR BUSES
    private boolean blnListaRegistroBus;      // muestra tabla
    private boolean blnBusquedaBus;

    private boolean blnSeleccionBusTodos;
    private boolean blnListaRegistroBusTodos;

    private boolean blnListaSolicitudes;
    
    private boolean blnBusquedaSolicitud;

// 🔥 al inicio NO mostrar registro
private boolean  blnRegistroSolicitud;

// 🔥 al inicio NO mostrar combo
private boolean  blnMostrarComboUsuarios;

    private boolean blnVistaTodosBuses = false;

    private ejbBsMsgSolicitud clsMsgSolicitud;

    // ===== ESCUELAS (combo) =====
    private ejbBsApsEscuelaServiceLocal srvEscuela;
    private List<ejbBsApsEscuela> lstEscuelas = new ArrayList<>();
    private Integer idEscuelaSeleccionada; // 👈 ESTA ES LA QUE TE FALTABA (por eso tu error)
    private ejbBsApsEscuela escuelaSeleccionada;

    private Date fechaSalida;
    private String destino;
    private Integer cantidadPasajeros;

// ===== EDICIÓN SOLICITUD =====
    private boolean blnEditarSolicitud = false;
    private ejbBsMsgSolicitud solicitudEdit;   // la que se está editando

// ===== ASIGNACIONES =====
    private List<ejbBsMsgAsignacion> lstAsignaciones = new ArrayList<>();
    private ejbBsMsgAsignacionServiceLocal srvAsignacion;

// (opcional) banderas de vista si lo manejarás por panelGroup
    private boolean blnListaAsignaciones = false;
    private boolean blnBloqueNuevaAsignacion = false;

// ===== BLOQUE DETALLE SOLICITUD PARA ASIGNAR =====
    private boolean blnDetalleAsignacion = false;
    private ejbBsMsgSolicitud solicitudSeleccionada;

    private String lblSolicitante = "";
    private String lblCantidadPasajeros = "";
    private String lblFechaSalida = "";

// ===== COMBO BUS DISPONIBLE (asignación) =====
    private List<ejbBsMsgBus> lstBusesDisponibles = new ArrayList<>();
    private Integer idBusSeleccionado;

// ===== COMBO CONDUCTOR DISPONIBLE (si luego filtras por estado) =====
    private List<ejbBsMsgConductor> lstConductoresDisponibles = new ArrayList<>();
    private Integer idConductorSeleccionado;

// ===== FECHA FIN (datetime) =====
    private Date fechaFinViaje;

    private ejbBsMsgAsignacion clsMsgAsignacion;

// ===== FILTRO FINALIZADAS POR MES =====
    private Integer anioFiltroAsignacion;
    private Integer mesFiltroAsignacion;

// combo de meses (opcional para tu xhtml)
    private List<SelectItem> lstMesesAsignacion = new ArrayList<>();

// ===== DETALLE ASIGNACIÓN (VER) =====
    private boolean blnDetalleAsignacionVer = false;
    private ejbBsMsgAsignacion asignacionDetalle;  // la asignación seleccionada

// ===== LABELS DETALLE ASIGNACIÓN (VER) =====
    private String lblPasajerosVer = "";
    private String lblCapacidadBusVer = "";
// DEBUG (para ver qué bloque está activo)
    private String strVista = "";

// ===== PARTICIPANTES EXCEL (SOLICITUD) =====
    private ejbPspFxaEstudianteServiceLocal srvEstudiante;
    private List<Map<String, Object>> lstParticipantesTemp = new ArrayList<>(); // Lista temporal antes de guardar
    private int totalEncontrados = 0;
    private int totalNoEncontrados = 0;
    private boolean blnExcelCargado = false;
    private String nombreArchivoCsv = ""; // 
    // Puedes usarlo como campo de búsqueda o código de bus
    private String strValor;

    
    

    //    GUARDAR BUSES
    private ejbBsMsgBus busNuevo;

    private String unidad;
    private String placa;
    private String modelo;
    private Integer anio;
    private Integer capacidad;
    private String estadoBus;
    private String marca;
    private String codigoPoliza;
    private Date vigenciaSoat;
    private String aseguradora;

    // 2. EJB 
    // Aquí va tu servicio de Buses cuando lo tengas creado
    // ejbBsMsgBusServiceLocal srvBus;
    public BusController() {
        try {
            Context context = (Context) new InitialContext();
            srvConductor = (ejbBsMsgConductorServiceLocal) context.lookup(
                    doGenerarJNDI("ejbBuses", "1.0", "ejbBsMsgConductorServiceLocal")
            );

            // ===== BUSES =====
            srvBus = (ejbBsMsgBusServiceLocal) context.lookup(
                    doGenerarJNDI("ejbBuses", "1.0", "ejbBsMsgBusServiceLocal")
            );

            srvPersonaNatural = (ejbBsDrtPersonanaturalServiceLocal) context.lookup(
                    doGenerarJNDI("ejbBuses", "1.0", "ejbBsDrtPersonanaturalServiceLocal")
            );

            srvSolicitud = (ejbBsMsgSolicitudServiceLocal) context.lookup(
                    doGenerarJNDI("ejbBuses", "1.0", "ejbBsMsgSolicitudServiceLocal")
            );

            srvEscuela = (ejbBsApsEscuelaServiceLocal) context.lookup(
                    doGenerarJNDI("ejbBuses", "1.0", "ejbBsApsEscuelaServiceLocal")
            );

            srvAsignacion = (ejbBsMsgAsignacionServiceLocal) context.lookup(
                    doGenerarJNDI("ejbBuses", "1.0", "ejbBsMsgAsignacionServiceLocal")
            );

            // ===== SERVICIO ESTUDIANTES (para buscar por código) =====
            srvEstudiante = (ejbPspFxaEstudianteServiceLocal) context.lookup(
                    doGenerarJNDI("ejbPasaporte", "1.0", "ejbPspFxaEstudianteServiceLocal")
            );

        } catch (NamingException e) {
            System.out.println("error BusController (lookup srvConductor): " + e);
        }
    }

    // 3. Acciones JSF
    
    private boolean validarRangosBus(Integer anio, Integer capacidad) {

    // AÑO: permitir null, pero si viene con valor debe estar en 1960..3000
    if (anio != null) {
        if (anio < 1960 || anio > 3000) {
            generalController.getFramework().doMensajeF("VALIDACIÓN", "El año debe estar entre 1960 y 3000.", 2);
            return false;
        }
    }

    // CAPACIDAD: permitir null, pero si viene con valor debe estar en 0..99
    if (capacidad != null) {
        if (capacidad < 0 || capacidad > 99) {
            generalController.getFramework().doMensajeF("VALIDACIÓN", "La capacidad debe estar entre 0 y 99.", 2);
            return false;
        }
    }

    return true;
}
    



    public void doIniciarRegistroConductores() {

        // ===== RESET SOLO PARA LA VISTA CONDUCTORES =====
        blnEditarCond = false;
        conductorEdit = null;

        blnListaRegistroCond = true;
        blnBusquedaUsuario = false;
        blnGuardadoCond = false;

        // si quieres, limpia labels
        txtNombres = "";
        txtApellidos = "";
        txtDni = "";

        // recarga tabla
        doCargarConductores();

        // ===== DEBUG =====
        strVista = "CONDUCTORES => lista=true, editar=false, nuevo=false";
    }

    public String doVolverDesdeDetalleAsignacion() {

        // apagar detalle
        blnDetalleAsignacionVer = false;
        asignacionDetalle = null;

        // limpiar participantes
        doLimpiarParticipantes();

        // volver a lista principal
        blnListaAsignaciones = true;
        blnBloqueNuevaAsignacion = false;
        blnDetalleAsignacion = false;

        // recargar tabla
        doCargarAsignacionesAsignadas();

        return null;
    }

    public String doVerDetalleAsignacion(ejbBsMsgAsignacion registro) {

        try {
            if (registro == null || registro.getIdAsignacion() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Asignación inválida.", 2);
                return null;
            }

            asignacionDetalle = registro;

            // ✅ Convertir INTEGER -> STRING para labels
            lblPasajerosVer = "";
            lblCapacidadBusVer = "";

            if (asignacionDetalle.getEjbBsMsgSolicitud() != null
                    && asignacionDetalle.getEjbBsMsgSolicitud().getCantidadPasajeros() != null) {
                lblPasajerosVer = asignacionDetalle.getEjbBsMsgSolicitud().getCantidadPasajeros().toString();
            }

            if (asignacionDetalle.getEjbBsMsgBus() != null
                    && asignacionDetalle.getEjbBsMsgBus().getCapacidad() != null) {
                lblCapacidadBusVer = asignacionDetalle.getEjbBsMsgBus().getCapacidad().toString();
            }

            // ✅ Apagar otros bloques
            blnListaAsignaciones = false;
            blnBloqueNuevaAsignacion = false;
            blnDetalleAsignacion = false;

            // ✅ Encender bloque detalle ver
            blnDetalleAsignacionVer = true;
            
            // ✅ Cargar participantes desde JSON de la solicitud
            doLimpiarParticipantes();
            if (asignacionDetalle.getEjbBsMsgSolicitud() != null) {
                doCargarParticipantesDesdeJson(asignacionDetalle.getEjbBsMsgSolicitud().getParticipantesJson());
            }

        } catch (Exception e) {
            System.out.println("Error doVerDetalleAsignacion: " + e);
            generalController.getFramework().doMensajeF("ERROR", "No se pudo cargar el detalle.", 3);
        }

        return null;
    }

    public String doFinalizarAsignacion(ejbBsMsgAsignacion registro) {

        System.out.println("ENTRO A doFinalizarAsignacion");

        try {
            if (registro == null || registro.getIdAsignacion() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Asignación inválida.", 2);
                return null;
            }

            if (srvAsignacion == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Asignación no disponible", 3);
                return null;
            }
            if (srvBus == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Bus no disponible", 3);
                return null;
            }
            if (srvConductor == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Conductor no disponible", 3);
                return null;
            }

            // ✅ Validación de estado actual
            if (registro.getEstadoAsignacion() == null
                    || !"ASIGNADO".equalsIgnoreCase(registro.getEstadoAsignacion())) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Solo se puede finalizar una asignación en estado ASIGNADO.", 2);
                return null;
            }

            // ✅ Tomar relaciones (según TU entidad)
            ejbBsMsgBus busSel = registro.getEjbBsMsgBus();
            ejbBsMsgConductor conductorSel = registro.getEjbBsMsgConductor();

            if (busSel == null || busSel.getIdBus() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "La asignación no tiene bus asociado.", 2);
                return null;
            }
            if (conductorSel == null || conductorSel.getIdConductor() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "La asignación no tiene conductor asociado.", 2);
                return null;
            }

            // ✅ Cambiar estados
            registro.setEstadoAsignacion("FINALIZADO");
            if (registro.getFechaFin() == null) {
                registro.setFechaFin(new Date());
            }

            busSel.setEstado("disponible");
            conductorSel.setEstado("disponible");

            // ✅ Persistir cambios
            srvAsignacion.actualizar(registro);
            srvBus.actualizar(busSel);
            srvConductor.actualizar(conductorSel);

            generalController.getFramework().doMensajeF("OK", "Asignación finalizada correctamente.", 1);

            // ✅ Recargar tabla
            doCargarAsignacionesAsignadas();

        } catch (Exception e) {
            System.out.println("Error doFinalizarAsignacion: " + e);
            generalController.getFramework().doMensajeF("ERROR", "No se pudo finalizar la asignación.", 3);
        }

        return null;
    }

    public String doGuardarAsignacion() {

        System.out.println("ENTRO A doGuardarAsignacion");

        try {
            if (srvAsignacion == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Asignación no disponible", 3);
                return null;
            }
            if (srvBus == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Bus no disponible", 3);
                return null;
            }
            if (srvConductor == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Conductor no disponible", 3);
                return null;
            }
            if (srvSolicitud == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Solicitud no disponible", 3);
                return null;
            }

            if (solicitudSeleccionada == null || solicitudSeleccionada.getIdSolicitud() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Seleccione una solicitud válida.", 2);
                return null;
            }

            if (idBusSeleccionado == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Seleccione un bus.", 2);
                return null;
            }

            if (idConductorSeleccionado == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Seleccione un conductor.", 2);
                return null;
            }

            // ===== BUS SELECCIONADO (de la lista del combo) =====
            ejbBsMsgBus busSel = null;
            if (lstBusesDisponibles != null) {
                for (ejbBsMsgBus b : lstBusesDisponibles) {
                    if (b.getIdBus() != null && b.getIdBus().equals(idBusSeleccionado)) {
                        busSel = b;
                        break;
                    }
                }
            }
            if (busSel == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Bus inválido, seleccione nuevamente.", 2);
                return null;
            }

            // ===== CONDUCTOR SELECCIONADO (de la lista del combo) =====
            ejbBsMsgConductor conductorSel = null;
            if (lstConductoresDisponibles != null) {
                for (ejbBsMsgConductor c : lstConductoresDisponibles) {
                    if (c.getIdConductor() != null && c.getIdConductor().equals(idConductorSeleccionado)) {
                        conductorSel = c;
                        break;
                    }
                }
            }
            if (conductorSel == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Conductor inválido, seleccione nuevamente.", 2);
                return null;
            }

            // ===== ARMAR ASIGNACIÓN (TU ENTIDAD) =====
            if (clsMsgAsignacion == null) {
                clsMsgAsignacion = new ejbBsMsgAsignacion();
            }

            // FKs (NOMBRES REALES)
            clsMsgAsignacion.setEjbBsMsgSolicitud(solicitudSeleccionada);
            clsMsgAsignacion.setEjbBsMsgBus(busSel);
            clsMsgAsignacion.setEjbBsMsgConductor(conductorSel);

            // estado asignación
            clsMsgAsignacion.setEstadoAsignacion("ASIGNADO");

            // fecha_asignacion = fecha salida de solicitud (si existe) sino hoy
            Date fechaAsig = (solicitudSeleccionada.getFechaSalida() != null)
                    ? solicitudSeleccionada.getFechaSalida()
                    : new Date();
            clsMsgAsignacion.setFechaAsignacion(fechaAsig);

            // fecha_fin
            clsMsgAsignacion.setFechaFin(fechaFinViaje);

            ejbBsMsgAsignacion creado = srvAsignacion.crear(clsMsgAsignacion);

            if (creado == null) {
                generalController.getFramework().doMensajeF("ERROR", "No se pudo registrar asignación", 3);
                return null;
            }

            // ===== ACTUALIZAR ESTADOS =====
            // BUS: disponible -> uso
            busSel.setEstado("uso");
            srvBus.actualizar(busSel);

            // CONDUCTOR: disponible -> asignado
            conductorSel.setEstado("asignado");
            srvConductor.actualizar(conductorSel);

            // SOLICITUD: pendiente -> atendido
            solicitudSeleccionada.setEstadoSolicitud("ATENDIDO");
            srvSolicitud.actualizar(solicitudSeleccionada);

            generalController.getFramework().doMensajeF("REGISTRO EXITOSO", "Asignación registrada correctamente", 1);

            // ===== LIMPIAR Y VOLVER A LISTA =====
            clsMsgAsignacion = null;
            idBusSeleccionado = null;
            idConductorSeleccionado = null;
            fechaFinViaje = null;
            lstBusesDisponibles = new ArrayList<>();
            lstConductoresDisponibles = new ArrayList<>();

            blnDetalleAsignacion = false;
            blnBloqueNuevaAsignacion = false;
            blnListaAsignaciones = true;

            doCargarAsignacionesAsignadas();

        } catch (Exception e) {
            System.out.println("Error doGuardarAsignacion: " + e);
            generalController.getFramework().doMensajeF("ERROR", "No se pudo registrar asignación", 3);
        }

        return null;
    }

    public void doCargarConductoresDisponiblesAsignacion() {
        try {
            lstConductoresDisponibles = new ArrayList<>();

            if (srvConductor == null) {
                System.out.println("srvConductor es NULL");
                return;
            }

            if (idBusSeleccionado == null) {
                System.out.println("idBusSeleccionado es NULL");
                return;
            }

            if (lstBusesDisponibles == null || lstBusesDisponibles.isEmpty()) {
                System.out.println("lstBusesDisponibles está vacía");
                return;
            }

            // 1) Buscar el bus seleccionado dentro de la lista del combo
            ejbBsMsgBus busSel = null;
            for (ejbBsMsgBus b : lstBusesDisponibles) {
                if (b.getIdBus() != null && b.getIdBus().equals(idBusSeleccionado)) {
                    busSel = b;
                    break;
                }
            }

            if (busSel == null || busSel.getCapacidad() == null) {
                System.out.println("Bus seleccionado no encontrado o capacidad NULL");
                return;
            }

            // 2) Llamar service: filtra por vigencia + categoría según capacidad
            lstConductoresDisponibles = srvConductor.listarConductoresDisponiblesParaBus(busSel.getCapacidad());

            if (lstConductoresDisponibles == null) {
                lstConductoresDisponibles = new ArrayList<>();
            }

            System.out.println("Conductores disponibles cargados: " + lstConductoresDisponibles.size());

            // 3) limpiar selección anterior del combo conductor
            idConductorSeleccionado = null;

        } catch (Exception e) {
            lstConductoresDisponibles = new ArrayList<>();
            System.out.println("Error doCargarConductoresDisponiblesAsignacion: " + e);
        }
    }

    public void doCargarBusesDisponiblesAsignacion() {
        try {
            lstBusesDisponibles = new ArrayList<>();

            if (srvBus == null) {
                System.out.println("srvBus es NULL");
                return;
            }

            if (solicitudSeleccionada == null || solicitudSeleccionada.getCantidadPasajeros() == null) {
                System.out.println("solicitudSeleccionada o cantidadPasajeros es NULL");
                return;
            }

            Integer cant = solicitudSeleccionada.getCantidadPasajeros();

            // ✅ AQUÍ LLAMAS TU SERVICE NUEVO
            lstBusesDisponibles = srvBus.listarDisponiblesPorCapacidad(cant);

            if (lstBusesDisponibles == null) {
                lstBusesDisponibles = new ArrayList<>();
            }

            System.out.println("Buses disponibles cargados: " + lstBusesDisponibles.size());

            // limpiar selección anterior
            idBusSeleccionado = null;

        } catch (Exception e) {
            lstBusesDisponibles = new ArrayList<>();
            System.out.println("Error doCargarBusesDisponiblesAsignacion: " + e);
        }
    }

    public String doSeleccionarSolicitud(ejbBsMsgSolicitud registro) {
        System.out.println("INGRESE AL METODO ESPECIAL");
        try {
            if (registro == null) {
                return null;
            }

            // Guardar seleccionada
            solicitudSeleccionada = registro;

            // Llenar labels
            lblSolicitante = "";

            System.out.println("VALO9R" + lblCantidadPasajeros);

            if (registro.getEjbBsDrtPersonanatural() != null) {
                lblSolicitante
                        = (registro.getEjbBsDrtPersonanatural().getNombre() == null ? "" : registro.getEjbBsDrtPersonanatural().getNombre())
                        + " "
                        + (registro.getEjbBsDrtPersonanatural().getApPaterno() == null ? "" : registro.getEjbBsDrtPersonanatural().getApPaterno())
                        + " "
                        + (registro.getEjbBsDrtPersonanatural().getApMaterno() == null ? "" : registro.getEjbBsDrtPersonanatural().getApMaterno());
            }

            if (registro.getCantidadPasajeros() != null) {
                lblCantidadPasajeros = String.valueOf(registro.getCantidadPasajeros());

            } else {
                lblCantidadPasajeros = "0";
            }

            if (registro.getFechaSalida() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                lblFechaSalida = sdf.format(registro.getFechaSalida());
            } else {
                lblFechaSalida = "";
            }

            // ✅ cargar combo de buses disponibles según pasajeros
            doCargarBusesDisponiblesAsignacion();
// después de doCargarBusesDisponiblesAsignacion();
            lstConductoresDisponibles = new ArrayList<>();
            idBusSeleccionado = null;
            idConductorSeleccionado = null;

            // Cambiar bloques (mostrar nuevo bloque)
            blnListaAsignaciones = false;
            blnBloqueNuevaAsignacion = false; // el bloque de tabla solicitudes
            blnDetalleAsignacion = true;

            clsMsgAsignacion = new ejbBsMsgAsignacion();
            fechaFinViaje = null;

        } catch (Exception e) {
            System.out.println("Error doSeleccionarSolicitud: " + e);
        }
        return null;
    }

    public void doCargarAsignacionesAsignadas() {
        try {
            if (srvAsignacion == null) {
                lstAsignaciones = new ArrayList<>();
                System.out.println("srvAsignacion es NULL: el lookup falló");
                return;
            }

            // ✅ SOLO ASIGNADAS (lo filtra el DAO/service)
            lstAsignaciones = srvAsignacion.listarAsignacionesAsignadas();

            if (lstAsignaciones == null) {
                lstAsignaciones = new ArrayList<>();
            }

            System.out.println("Asignaciones ASIGNADAS cargadas: " + lstAsignaciones.size());

        } catch (Exception e) {
            lstAsignaciones = new ArrayList<>();
            System.out.println("Error doCargarAsignacionesAsignadas: " + e);
        }
    }

    public void doIniciarAsignaciones() {

        // ✅ reset total de vistas
        blnListaAsignaciones = true;
        blnBloqueNuevaAsignacion = false;
        blnDetalleAsignacion = false;
        blnDetalleAsignacionVer = false;

        // ✅ limpiar detalle para que no quede “pegado”
        asignacionDetalle = null;
        lblPasajerosVer = "";
        lblCapacidadBusVer = "";

        // (opcional) limpiar selección de asignación nueva
        solicitudSeleccionada = null;
        idBusSeleccionado = null;
        idConductorSeleccionado = null;

        // ✅ recargar tabla
        doCargarAsignacionesAsignadas();
    }

    public String doBloqueNuevaAsignacion() {
        blnListaAsignaciones = false;
        blnBloqueNuevaAsignacion = true;
        blnDetalleAsignacion = false;
        doCargarSolicitudesPendientes();
        return null;
    }

    public String doCancelarEdicionSolicitud() {
        blnEditarSolicitud = false;
        blnListaSolicitudes = true;
        blnBusquedaSolicitud = false;
        blnRegistroSolicitud = false;

        solicitudEdit = null;
        idEscuelaSeleccionada = null;

        // limpiar participantes cargados
        doLimpiarParticipantes();

        // limpiar labels
        txtNombres = "";
        txtApellidos = "";
        txtDni = "";

        doCargarSolicitudesPendientes();
        return null;
    }

    public String doCancelarAsignacion() {

        // limpiar selección y combos
        solicitudSeleccionada = null;
        idBusSeleccionado = null;
        idConductorSeleccionado = null;
        fechaFinViaje = null;

        lstBusesDisponibles = new ArrayList<>();
        lstConductoresDisponibles = new ArrayList<>();

        // volver a lista asignaciones
        blnDetalleAsignacion = false;
        blnBloqueNuevaAsignacion = true;
        blnListaAsignaciones = false;
        doCargarSolicitudesPendientes();

        return null;
    }

    public String doVolverAAsignaciones() {

        // 🔁 Mostrar lista principal de asignaciones
        blnListaAsignaciones = true;

        // ❌ Ocultar otros bloques
        blnBloqueNuevaAsignacion = false;
        blnDetalleAsignacion = false;
        blnListaSolicitudes = false;

        // 🔄 Recargar asignaciones
        doCargarAsignacionesAsignadas();

        return null;
    }

    public String doGuardarSolicitud() {

        System.out.println("ENTRO A doGuardarSolicitud");

        try {
            if (srvSolicitud == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Solicitud no disponible", 3);
                return null;
            }

            // objeto del form
            if (clsMsgSolicitud == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Inicie el registro nuevamente.", 2);
                return null;
            }

            // solicitante (persona natural)
            if (personaSeleccionada == null || personaSeleccionada.getIdDir() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Seleccione un solicitante (id_dir)", 2);
                return null;
            }

            // escuela seleccionada (combo)
            if (idEscuelaSeleccionada == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Seleccione una escuela.", 2);
                return null;
            }

            // buscar escuela en tu lista (igual que con persona)
            ejbBsApsEscuela escuelaSeleccionada = null;

            if (lstEscuelas != null && !lstEscuelas.isEmpty()) {
                for (ejbBsApsEscuela e : lstEscuelas) {
                    if (e.getIdEscuela() != null && e.getIdEscuela().equals(idEscuelaSeleccionada)) {
                        escuelaSeleccionada = e;
                        break;
                    }
                }
            }

            if (escuelaSeleccionada == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Escuela inválida, seleccione nuevamente.", 2);
                return null;
            }

            // ✅ guardar FKs en el OBJETO (igual que conductor)
            clsMsgSolicitud.setEjbBsDrtPersonanatural(personaSeleccionada);
            clsMsgSolicitud.setApsEscuela(escuelaSeleccionada);

            // estado fijo al registrar
            clsMsgSolicitud.setEstadoSolicitud("PENDIENTE");

            // validaciones mínimas (ajusta si quieres)
            if (clsMsgSolicitud.getFechaSalida() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Ingrese la fecha de salida.", 2);
                return null;
            }

            if (clsMsgSolicitud.getDestino() == null || clsMsgSolicitud.getDestino().isBlank()) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Ingrese el destino.", 2);
                return null;
            }

            Integer cant = clsMsgSolicitud.getCantidadPasajeros();

if (cant == null) {
    generalController.getFramework().doMensajeF("VALIDACIÓN", "Ingrese cantidad de pasajeros.", 2);
    return null;
}

if (cant < 0 || cant > 99) {
    generalController.getFramework().doMensajeF("VALIDACIÓN", "La cantidad de pasajeros debe estar entre 0 y 99.", 2);
    return null;
}


            System.out.println("Guardando solicitud: fechaSalida=" + clsMsgSolicitud.getFechaSalida()
                    + ", destino=" + clsMsgSolicitud.getDestino()
                    + ", pasajeros=" + clsMsgSolicitud.getCantidadPasajeros()
                    + ", estado=" + clsMsgSolicitud.getEstadoSolicitud());

            // Guardar JSON de participantes si se cargó Excel
            if (lstParticipantesTemp != null && !lstParticipantesTemp.isEmpty()) {
                String jsonParticipantes = convertirParticipantesAJson();
                clsMsgSolicitud.setParticipantesJson(jsonParticipantes);
                System.out.println("Participantes JSON guardados: " + lstParticipantesTemp.size() + " participantes");
            }

            ejbBsMsgSolicitud creado = srvSolicitud.crear(clsMsgSolicitud);

            if (creado == null) {
                generalController.getFramework().doMensajeF("ERROR", "No se pudo registrar solicitud", 3);
                return null;
            }

            generalController.getFramework().doMensajeF("REGISTRO EXITOSO", "Solicitud registrada correctamente", 1);

            // refrescar tabla (pendientes)
            doCargarSolicitudesPendientes();

            // volver a lista (tus banderas)
            blnListaSolicitudes = true;

            blnRegistroSolicitud = false;

            blnBusquedaSolicitud = false;

            // limpiar
            clsMsgSolicitud = null;
            idEscuelaSeleccionada = null;
            fechaSalida = null;
            destino = null;
            cantidadPasajeros = null;

            // Limpiar participantes cargados
            doLimpiarParticipantes();

            limpiarBusquedaYRegistro(); // si lo reutilizas para persona/inputs

        } catch (Exception e) {
            System.out.println("Error doGuardarSolicitud: " + e);
            generalController.getFramework().doMensajeF("ERROR", "No se pudo registrar solicitud", 3);
        }

        return null;
    }

    public String doCancelarSolicitud() {
        blnListaSolicitudes = true;
        blnBusquedaSolicitud = false;
        blnRegistroSolicitud = false;

        clsMsgSolicitud = null;
        idEscuelaSeleccionada = null;
        limpiarBusquedaYRegistro();

        doCargarSolicitudesPendientes();
        return null;
    }

    public void doIniciarRegistroSolicitudes() {

        // ✅ APAGAR TODO LO QUE NO ES TABLA
        blnBusquedaSolicitud = false;
        blnRegistroSolicitud = false;
        blnEditarSolicitud = false;

        // ✅ MOSTRAR SOLO LA TABLA
        blnListaSolicitudes = true;

        // ✅ LIMPIAR OBJETOS / SELECCIONES
        clsMsgSolicitud = null;
        solicitudEdit = null;
        idEscuelaSeleccionada = null;
        escuelaSeleccionada = null;

        // ✅ LIMPIAR BUSQUEDA PERSONA + LABELS (porque el formulario usa eso)
        limpiarBusquedaYRegistro();

        // ✅ RECARGAR LISTA
        doCargarSolicitudesPendientes();

        // DEBUG opcional
        strVista = "SOLICITUDES => lista=true, registro=false, editar=false";
    }

    public void doCargarEscuelas() {
        try {
            if (srvEscuela == null) {
                lstEscuelas = new ArrayList<>();
                System.out.println("srvEscuela es NULL");
                return;
            }

            lstEscuelas = srvEscuela.listarEscuelas();
            if (lstEscuelas == null) {
                lstEscuelas = new ArrayList<>();
            }

            System.out.println("Escuelas cargadas: " + lstEscuelas.size());

        } catch (Exception e) {
            lstEscuelas = new ArrayList<>();
            System.out.println("Error doCargarEscuelas: " + e);
        }
    }

    public void doSeleccionarEscuela() {
        escuelaSeleccionada = null;

        if (idEscuelaSeleccionada == null || lstEscuelas == null) {
            return;
        }

        for (ejbBsApsEscuela e : lstEscuelas) {
            if (e.getIdEscuela() != null && e.getIdEscuela().equals(idEscuelaSeleccionada)) {
                escuelaSeleccionada = e;
                break;
            }
        }
    }

    public String doBloqueRegistroSolicitud() {

        // limpiar búsqueda
        limpiarBusquedaYRegistro();

        // limpiar participantes de edición anterior
        doLimpiarParticipantes();

        // limpiar solicitud de edición anterior
        solicitudEdit = null;

        // defaults
        idEscuelaSeleccionada = null;
        escuelaSeleccionada = null;

        fechaSalida = null;
        destino = null;
        cantidadPasajeros = null;
        // ✅ CARGAR ESCUELAS PARA EL COMBO (ESTO TE FALTABA)
        doCargarEscuelas();

        // crear objeto
        clsMsgSolicitud = new ejbBsMsgSolicitud();

        // estado fijo
        clsMsgSolicitud.setEstadoSolicitud("PENDIENTE");

        // banderas
        blnListaSolicitudes = false;
blnBusquedaSolicitud = true;

// 🔥 al inicio NO mostrar registro
blnRegistroSolicitud = false;

// 🔥 al inicio NO mostrar combo
blnMostrarComboUsuarios = false;


        return null;
    }

    public void doCargarSolicitudesPendientes() {
        try {
            if (srvSolicitud == null) {
                lstSolicitudes = new ArrayList<>();
                System.out.println("srvSolicitud es NULL: el lookup falló");
                return;
            }

            // ✅ lista solo PENDIENTE (lo filtra el DAO/service)
            lstSolicitudes = srvSolicitud.listarSolicitudesPendientes();

            System.out.println("Solicitudes pendientes cargadas: " + lstSolicitudes.size());

        } catch (Exception e) {
            lstSolicitudes = new ArrayList<>();
            System.out.println("Error doCargarSolicitudesPendientes: " + e);
        }
    }

    private String calcularEstadoLicencia(Date vigenciaLicencia) {

        if (vigenciaLicencia == null) {
            return "INACTIVO";
        }

        Date hoy = new Date();
        return hoy.after(vigenciaLicencia) ? "INACTIVO" : "ACTIVO";
    }

    private String calcularEstadoSoat(Date vigenciaSoat) {

        if (vigenciaSoat == null) {
            // regla clara
            return "INACTIVO";
        }

        Date hoy = new Date();
        return hoy.after(vigenciaSoat) ? "INACTIVO" : "ACTIVO";
    }

    public String doCancelarEditarBus() {

        System.out.println("bandera activada = [" + blnVistaTodosBuses + "]");
        blnEditarBus = false;
        // ✅ Si venías de LISTA DE TODOS
        if (blnVistaTodosBuses) {

            // mostrar filtro + tabla de todos
            blnSeleccionBusTodos = true;
            blnListaRegistroBusTodos = true;

            // opcional: recargar lista
            doCargarTodosLosBuses();

        } else {
            // ✅ Si venías de REGISTRO (lista normal)
            blnListaRegistroBus = true;
            blnBusquedaBus = false;

            // opcional: recargar lista normal
            doCargarBuses();
        }

        busEditar = null;
        limpiarFormBus(); // si lo tienes
        return null;
    }

    public String doActualizarBus() {

        System.out.println("ENTRO A doActualizarBus");

        System.out.println("bandera activada = [" + blnVistaTodosBuses + "]");

        try {
            if (srvBus == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Bus no disponible", 3);
                return null;
            }

            if (busEditar == null || busEditar.getIdBus() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Seleccione un bus para editar.", 2);
                return null;
            }
            
            if (!validarRangosBus(busEditar.getAnio(), busEditar.getCapacidad())) {
    return null;
}


            ejbBsMsgBus actualizado = srvBus.actualizar(busEditar);

            if (actualizado == null) {
                generalController.getFramework().doMensajeF("ERROR", "No se pudo actualizar el bus", 3);
                return null;
            }

            generalController.getFramework().doMensajeF("ACTUALIZACION EXITOSA", "Bus actualizado.", 1);

            // ✅ SI ESTOY EN LISTA DE TODOS
            if (blnVistaTodosBuses) {

                doCargarTodosLosBuses(); // carga TODOS

                // volver a lista de todos
                blnEditarBus = false;
                blnSeleccionBusTodos = true;
                blnListaRegistroBusTodos = true;
            } else {
                // Refrescar tabla
                doCargarBuses(); // o doCargarTodosLosBuses() si en esta pantalla usas todos

                // Volver a lista
                blnEditarBus = false;
                blnListaRegistroBus = true;
                blnBusquedaBus = false;
            }

            // Limpiar
            busEditar = null;
            // si no lo tienes, abajo te dejo uno

        } catch (Exception e) {
            System.out.println("Error doActualizarBus: " + e);
            generalController.getFramework().doMensajeF("ERROR", "No se pudo actualizar el bus", 3);
        }

        return null;
    }

    public String doEditarBus(ejbBsMsgBus registro) {
        try {
            if (registro == null || registro.getIdBus() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Seleccione un bus válido", 2);
                return null;
            }

            if (srvBus == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Bus no disponible", 3);
                return null;
            }

            busEditar = new ejbBsMsgBus();

            // Traer fresco desde BD (recomendado)
            busEditar = srvBus.buscarPorId(registro.getIdBus());
            if (busEditar == null) {
                generalController.getFramework().doMensajeF("ERROR", "No se encontró el bus en BD", 3);
                return null;
            }

            blnSeleccionBusTodos = false;
            blnListaRegistroBusTodos = false;
            // Mostrar bloque editar
            blnListaRegistroBus = false;
            blnBusquedaBus = false;   // registro nuevo OFF

            blnEditarBus = true;

        } catch (Exception e) {
            System.out.println("Error doEditarBus: " + e);
            generalController.getFramework().doMensajeF("ERROR", "No se pudo cargar edición", 3);
        }
        return null;
    }

    public String doEditarConductor(ejbBsMsgConductor registro) {
        try {
            if (registro == null) {
                return null;
            }

            conductorEdit = new ejbBsMsgConductor();

            // Guardar el registro seleccionado
            conductorEdit = registro;

            // Cargar labels (solo lectura)
            txtNombres = "";
            txtApellidos = "";
            txtDni = "";

            if (registro.getDrtPersonanatural() != null) {
                txtNombres = registro.getDrtPersonanatural().getNombre();

                txtApellidos
                        = (registro.getDrtPersonanatural().getApPaterno() == null ? "" : registro.getDrtPersonanatural().getApPaterno())
                        + " "
                        + (registro.getDrtPersonanatural().getApMaterno() == null ? "" : registro.getDrtPersonanatural().getApMaterno());

                txtDni = registro.getDrtPersonanatural().getNumeroPndid();
            }

            // Mostrar bloque editar
            blnListaRegistroCond = false;
            blnBusquedaUsuario = false;
            blnGuardadoCond = false;
            blnEditarCond = true;

            System.out.println("Entró a editar conductor id=" + registro.getIdConductor());

        } catch (Exception e) {
            System.out.println("Error doEditarConductor: " + e);
        }
        return null;
    }

    public String doEditarSolicitud(ejbBsMsgSolicitud registro) {
        try {
            if (registro == null) {
                return null;
            }

            solicitudEdit = new ejbBsMsgSolicitud();

            // Guardar el registro seleccionado (igual que conductor)
            solicitudEdit = registro;

            // ===== CARGAR LABELS (persona natural) =====
            txtNombres = "";
            txtApellidos = "";
            txtDni = "";

            // OJO: tu getter puede ser getEjbBsDrtPersonanatural() o getDrtPersonanatural()
            // En tu entidad solicitud tú usabas setEjbBsDrtPersonanatural(...)
            // entonces aquí uso el mismo estilo:
            if (registro.getEjbBsDrtPersonanatural() != null) {

                txtNombres = registro.getEjbBsDrtPersonanatural().getNombre();

                txtApellidos
                        = (registro.getEjbBsDrtPersonanatural().getApPaterno() == null ? "" : registro.getEjbBsDrtPersonanatural().getApPaterno())
                        + " "
                        + (registro.getEjbBsDrtPersonanatural().getApMaterno() == null ? "" : registro.getEjbBsDrtPersonanatural().getApMaterno());

                txtDni = registro.getEjbBsDrtPersonanatural().getNumeroPndid();
            }

            // ===== CARGAR ESCUELAS PARA EL COMBO =====
            doCargarEscuelas();

            // Seleccionar la escuela actual en el combo
            idEscuelaSeleccionada = null;
            if (registro.getApsEscuela() != null && registro.getApsEscuela().getIdEscuela() != null) {
                idEscuelaSeleccionada = registro.getApsEscuela().getIdEscuela();
            }

            // ===== CARGAR PARTICIPANTES DESDE JSON (si existen) =====
            doLimpiarParticipantes();
            if (registro.getParticipantesJson() != null && !registro.getParticipantesJson().isEmpty()) {
                doCargarParticipantesDesdeJson(registro.getParticipantesJson());
                System.out.println("Participantes cargados desde JSON: " + lstParticipantesTemp.size());
            }

            // ===== MOSTRAR BLOQUE EDITAR (igual que conductor) =====
            blnListaSolicitudes = false;
            blnBusquedaSolicitud = false;
            blnRegistroSolicitud = false;
            blnEditarSolicitud = true;

            System.out.println("Entró a editar solicitud id=" + registro.getIdSolicitud());

        } catch (Exception e) {
            System.out.println("Error doEditarSolicitud: " + e);
        }
        return null;
    }

    public String doActualizarConductor() {
        System.out.println("ENTRO A doActualizarConductor");

        try {
            if (srvConductor == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Conductor no disponible", 3);
                return null;
            }

            if (conductorEdit == null || conductorEdit.getIdConductor() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "No hay conductor seleccionado para editar.", 2);
                return null;
            }

            ejbBsMsgConductor actualizado = srvConductor.actualizar(conductorEdit);

            if (actualizado == null) {
                generalController.getFramework().doMensajeF("ERROR", "No se pudo actualizar el conductor.", 3);
                return null;
            }

            generalController.getFramework().doMensajeF("ACTUALIZACION EXITOSA", "Conductor actualizado.", 1);

            // Refrescar tabla
            doCargarConductores();

            // Volver a lista
            blnEditarCond = false;
            blnListaRegistroCond = true;
            blnBusquedaUsuario = false;
            blnGuardadoCond = false;

            // Limpiar
            conductorEdit = null;
            limpiarFormConductor();

        } catch (Exception e) {
            System.out.println("Error doActualizarConductor: " + e);
            generalController.getFramework().doMensajeF("ERROR", "No se pudo actualizar el conductor.", 3);
        }

        return null;
    }

    public String doActualizarSolicitud() {
        System.out.println("ENTRO A doActualizarSolicitud");

        try {
            if (srvSolicitud == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Solicitud no disponible", 3);
                return null;
            }

            if (solicitudEdit == null || solicitudEdit.getIdSolicitud() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "No hay solicitud seleccionada para editar.", 2);
                return null;
            }

            // ✅ Si estás usando combo de escuela al editar, aplica el cambio al objeto antes de actualizar
            // (si no vas a editar escuela, puedes borrar este bloque)
            if (idEscuelaSeleccionada != null) {
                ejbBsApsEscuela escuelaSel = null;

                if (lstEscuelas != null && !lstEscuelas.isEmpty()) {
                    for (ejbBsApsEscuela e : lstEscuelas) {
                        if (e.getIdEscuela() != null && e.getIdEscuela().equals(idEscuelaSeleccionada)) {
                            escuelaSel = e;
                            break;
                        }
                    }
                }

                if (escuelaSel != null) {
                    solicitudEdit.setApsEscuela(escuelaSel);
                }
            }

            // Guardar JSON de participantes si se cargó Excel (reemplaza el anterior)
            if (lstParticipantesTemp != null && !lstParticipantesTemp.isEmpty()) {
                String jsonParticipantes = convertirParticipantesAJson();
                solicitudEdit.setParticipantesJson(jsonParticipantes);
                System.out.println("Participantes JSON actualizados: " + lstParticipantesTemp.size() + " participantes");
            }

            ejbBsMsgSolicitud actualizado = srvSolicitud.actualizar(solicitudEdit);

            if (actualizado == null) {
                generalController.getFramework().doMensajeF("ERROR", "No se pudo actualizar la solicitud.", 3);
                return null;
            }

            generalController.getFramework().doMensajeF("ACTUALIZACION EXITOSA", "Solicitud actualizada.", 1);

            // Refrescar tabla
            doCargarSolicitudesPendientes();

            // Volver a lista
            blnEditarSolicitud = false;
            blnListaSolicitudes = true;
            blnBusquedaSolicitud = false;
            blnRegistroSolicitud = false;

            // Limpiar
            solicitudEdit = null;
            idEscuelaSeleccionada = null;

            // Limpiar participantes cargados
            doLimpiarParticipantes();

            // limpiar labels (si los muestras en edición)
            txtNombres = "";
            txtApellidos = "";
            txtDni = "";

        } catch (Exception e) {
            System.out.println("Error doActualizarSolicitud: " + e);
            generalController.getFramework().doMensajeF("ERROR", "No se pudo actualizar la solicitud.", 3);
        }

        return null;
    }

    public String doCancelarEdicionConductor() {
        blnEditarCond = false;
        blnListaRegistroCond = true;
        blnBusquedaUsuario = false;
        blnGuardadoCond = false;

        conductorEdit = null;
        return null;
    }

    public void doCargarConductores() {
        try {
            if (srvConductor == null) {
                lstConductores = new ArrayList<>();
                System.out.println("srvConductor es NULL: el lookup falló");
                return;
            }

            // ✅ Nunca null
            lstConductores = srvConductor.listarConductores();

            // 🔥 RECALCULAR ESTADO DE LICENCIA
            for (ejbBsMsgConductor conductor : lstConductores) {

                String estadoCalculado
                        = calcularEstadoLicencia(conductor.getVigenciaLicencia());

                if (!estadoCalculado.equals(conductor.getEstadoLicencia())) {
                    conductor.setEstadoLicencia(estadoCalculado);
                    srvConductor.actualizar(conductor); // persiste cambio
                }
            }

            System.out.println("Conductores cargados: " + lstConductores.size());

        } catch (Exception e) {
            lstConductores = new ArrayList<>();
            System.out.println("Error doCargarConductores: " + e);
        }
    }

    private void limpiarFormConductor() {
        licencia = null;
        experiencia = null;
        estado = "disponible";
        fechaRegistro = null;
        fechaActualizacion = null;

        // ✅ nuevas variables
        vigenciaLicencia = null;
        estadoLicencia = null;
        categoriaLicencia = null;

        // labels
        txtNombres = "";
        txtApellidos = "";
        txtDni = "";

        personaSeleccionada = null;
        idDirSeleccionado = null;
    }

    public String doGuardarConductor() {

        System.out.println("ENTRO A doGuardarConductor");

        try {
            if (srvConductor == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Conductor no disponible", 3);
                return null;
            }

            if (conductorNuevo == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Inicie el registro nuevamente.", 2);
                return null;
            }

            if (personaSeleccionada == null || personaSeleccionada.getIdDir() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Seleccione una persona (id_dir)", 2);
                return null;
            }

            // ✅ CAMINO 1: setear FK correctamente (elige UNA forma)
            // A) Si tu entidad tiene ManyToOne:
            clsMsgConductor.setDrtPersonanatural(personaSeleccionada);

            System.out.println("Guardando: licencia=" + licencia + ", experiencia=" + experiencia + ", estado=" + estado);

            ejbBsMsgConductor creado = srvConductor.crear(clsMsgConductor);

            if (creado == null) {
                generalController.getFramework().doMensajeF("ERROR", "No se pudo registrar conductor", 3);
                return null;
            }

            generalController.getFramework().doMensajeF("REGISTRO EXITOSO", "Conductor agregado correctamente", 1);

            doCargarConductores();
            volverABloqueLista();

            limpiarFormConductor();
            limpiarBusquedaYRegistro();
            conductorNuevo = null;

        } catch (Exception e) {
            System.out.println("Error doGuardarConductor: " + e);
            generalController.getFramework().doMensajeF("ERROR", "No se pudo registrar conductor", 3);
        }

        return null;
    }

    private void limpiarBusquedaYRegistro() {
        // input de búsqueda
        strValor = "";

        // resultados + selección
        lstPersonasEncontradas = new ArrayList<>();
        idDirSeleccionado = null;
        personaSeleccionada = null;

        // labels del registro
        txtNombres = "";
        txtApellidos = "";
        txtDni = "";
    }

    private void limpiarInputUsuario() {
        FacesContext context = FacesContext.getCurrentInstance();
        UIComponent comp = context.getViewRoot()
                .findComponent("frmPrincipal:inpBusqueda:txtUsuarioBusqueda");

        if (comp instanceof UIInput input) {
            input.resetValue();   // 🔥 CLAVE
        }

        strValor = ""; // modelo limpio también
    }

    public void doBuscarPorDni() {
        System.out.println("CLICK MENU: doBuscarPorDni()");
        tipoBusqueda = "DNI";
        limpiarInputUsuario();
        limpiarBusquedaYRegistro();
    }

    public void doBuscarPorNombre() {
        System.out.println("CLICK MENU: doBuscarPorNombre()");
        tipoBusqueda = "NOMBRE";
        limpiarInputUsuario();
        limpiarBusquedaYRegistro();
    }

    public void doSeleccionarPersona() {
        System.out.println("doSeleccionarPersona() idDirSeleccionado=" + idDirSeleccionado);

        personaSeleccionada = null;

        // limpiar labels siempre
        txtNombres = "";
        txtApellidos = "";
        txtDni = "";

        if (idDirSeleccionado == null || lstPersonasEncontradas == null || lstPersonasEncontradas.isEmpty()) {

            return;
        }

        for (ejbBsDrtPersonanatural p : lstPersonasEncontradas) {
            if (p.getIdDir() != null && p.getIdDir().equals(idDirSeleccionado)) {
                personaSeleccionada = p;
                break;
            }
        }

        // ✅ llenar labels
        if (personaSeleccionada != null) {
            txtNombres = personaSeleccionada.getNombre(); // o getNombreCompleto si prefieres
            txtApellidos = (personaSeleccionada.getApPaterno() == null ? "" : personaSeleccionada.getApPaterno())
                    + " "
                    + (personaSeleccionada.getApMaterno() == null ? "" : personaSeleccionada.getApMaterno());

            txtDni = personaSeleccionada.getNumeroPndid(); // tu DNI está aquí

            // preparar objeto a guardar
            if (conductorNuevo == null) {
                conductorNuevo = new ejbBsMsgConductor();
            }

            // ✅ CAMINO 1: FK (elige UNA forma)
            conductorNuevo.setDrtPersonanatural(personaSeleccionada);
            // o si no es ManyToOne:
            // conductorNuevo.setIdDir(personaSeleccionada.getIdDir());

            if (estado == null || estado.isBlank()) {
                estado = "disponible";
            }
            conductorNuevo.setEstado(estado);

        }
        
        blnGuardadoCond = (personaSeleccionada != null);
        // 🔥 Para solicitudes
        blnRegistroSolicitud = (personaSeleccionada != null);

    }

    public void doEjecutarBusquedaPersona() {

        try {
            // ✅ 1) Tomar el valor del input desde el request
            Map<String, String> params = FacesContext.getCurrentInstance()
                    .getExternalContext()
                    .getRequestParameterMap();

            // OJO: este debe coincidir con tu conId del input
            String valor = params.get("frmPrincipal:inpBusqueda:txtUsuarioBusqueda");

            if (valor != null) {
                strValor = valor.trim();
            }

            System.out.println("ENTRO A doEjecutarBusquedaPersona con strValor=" + strValor);

            // ✅ 2) Tu lógica normal
            if (srvPersonaNatural == null) {
                lstPersonasEncontradas = new ArrayList<>();
                System.out.println("srvPersonaNatural es NULL: lookup falló");
                return;
            }

            if (strValor == null || strValor.isEmpty()) {
                lstPersonasEncontradas = new ArrayList<>();
                return;
            }

            if ("DNI".equals(tipoBusqueda)) {
                lstPersonasEncontradas = srvPersonaNatural.buscarPorDni(strValor);
            } else {
                lstPersonasEncontradas = srvPersonaNatural.buscarPorNombre(strValor);
            }

            if (lstPersonasEncontradas == null) {
                lstPersonasEncontradas = new ArrayList<>();
            }

            System.out.println("Personas encontradas: " + lstPersonasEncontradas.size());

        } catch (Exception e) {
            lstPersonasEncontradas = new ArrayList<>();
            System.out.println("Error doEjecutarBusquedaPersona: " + e);
        }
        
        finally {
        // 🔥 ESTO SIEMPRE SE EJECUTA (aunque haya return)
        blnMostrarComboUsuarios = (lstPersonasEncontradas != null && !lstPersonasEncontradas.isEmpty());
        blnGuardadoCond = false;
        blnRegistroSolicitud = false;
        idDirSeleccionado = null; // recomendable para evitar selección “pegada”
    }

    }

    /**
     * Método de acceso genérico al módulo de Buses. Ajusta el outcome
     * ("buses.ok") según tu navegación (faces-config o implícita).
     */
    public String doAccederBus() {
        HttpServletRequest request = (HttpServletRequest) FacesContext
                .getCurrentInstance()
                .getExternalContext()
                .getRequest();
        HttpSession sessionGral = request.getSession();
        sessionGral.setAttribute("blnAutorizado", "TRUE");
        this.generalController.doCargarMenu();
        // Ajusta este outcome según tu regla de navegación
        return "buses.ok";
    }

    /**
     * Método que se ejecutará al abrir la página de Buses. Lo puedes llamar
     * desde la vista con:
     * <f:viewAction action="#{busController.doIniciarPagina()}"/>
     */
    public void doIniciarPagina() {
        // Valor inicial por defecto (puedes cambiarlo o dejarlo vacío)
        strValor = "";
        // Por ejemplo, al inicio mostramos la lista:
        blnListaRegistroCond = true;   // se ve al inicio
        blnBusquedaUsuario = false; // no se ve al inicio 
        blnGuardadoCond = false; // no se ve al inicio 

        blnListaRegistroBus = true; // muestra tabla
        blnBusquedaBus = false;

        // 🔥 AQUÍ SE CARGAN LOS DATOS AUTOMÁTICAMENTE
        doCargarConductores();
        doCargarBuses();
        System.out.println("BusController -> doIniciarPagina()");

        estadoFiltro = "";
        doCargarTodosLosBuses();

    }

    public void doCancelarRegistroBus() {

        // volver a lista
        blnListaRegistroBus = true;
        blnBusquedaBus = false;
        blnEditarBus = false;

        // ✅ cargar SOLO buses normales (sin mantenimiento)
        doCargarBuses();

    }

    public String doBloqueRegistroUsu() {
        limpiarFormConductor();
        limpiarBusquedaYRegistro();

        // Inicializar variables del formulario
        conductorNuevo = null;  // Se creará en doSeleccionarPersona
        licencia = null;
        experiencia = null;
        estado = "disponible";
        // ✅ nuevos campos
        vigenciaLicencia = null;
        estadoLicencia = "ACTIVO";
        categoriaLicencia = null;

        //-------------
        clsMsgConductor = new ejbBsMsgConductor();
        clsMsgConductor.setEstado("disponible");
        clsMsgConductor.setEstadoLicencia("ACTIVO");

        blnListaRegistroCond = false;
        
        blnBusquedaUsuario = true;
        
        blnGuardadoCond = false;          // 🔥 NO debe mostrarse al inicio
blnMostrarComboUsuarios = false;  // 🔥 el combo tampoco al inicio
        return null;
    }

    public String doBloqueRegistroBus() {

        // 🔥 CREAR OBJETO A GUARDAR (ESTO FALTABA)
        busNuevo = new ejbBsMsgBus();

        clsMsgBus = new ejbBsMsgBus();
        clsMsgBus.setEstado("disponible");

        // limpiar campos del formulario
        unidad = null;
        placa = null;
        modelo = null;
        anio = null;
        capacidad = null;
        estadoBus = "disponible";

        // 🔥 NUEVOS
        marca = null;
        codigoPoliza = null;
        vigenciaSoat = null;
        aseguradora = null;

        // banderas de vista
        blnListaRegistroBus = false;
        blnBusquedaBus = true;

        return null;
    }

    private void volverABloqueLista() {
        blnListaRegistroCond = true;   // BLOQUE 2
        blnBusquedaUsuario = false;    // BLOQUE 3
        blnGuardadoCond = false;       // BLOQUE 4
    }

    /**
     * Carga de archivos asociada al módulo de Buses. Se puede usar en una vista
     * con el componente de carga:
     * <an:button cmdType="carga" cmdListener="#{busController.doUpload}" ... />
     */
    public void doUpload(FileUploadEvent event) {
        try {
            // Ajusta la ruta y nombre del archivo a tu necesidad
            this.generalController.getArchivo().setRutaFile("E:/UDEMSI-SIIGAA/Buses/");
            this.generalController.getArchivo().setNombreFile("archivo_buses.pdf");
            this.generalController.getArchivo().setInputFile(event.getFile().getInputStream());

            this.generalController.getFramework().doCargarFile(this.generalController.getArchivo());
            this.generalController.getFramework().doMensajeF("CARGA", "Archivo de buses cargado correctamente", 1);
        } catch (IOException ex) {
            System.out.println("[doUpload] Error al cargar archivo de buses " + "(error: " + ex + ")");
        }
    }

    /**
     * Descarga de reportes (PDF / XLS) para el módulo de Buses. intTipo = 1 ->
     * PDF intTipo = 2 -> XLSX
     *
     * En la vista se usa con el botón mdescarga:
     * <an:button cmdType="mdescarga"
     *            smListenerPdf="#{busController.doDescargar(1)}"
     *            smListenerXls="#{busController.doDescargar(2)}"
     *            ... />
     */
    public void doDescargar(Integer intTipo) {
        // OJO: aquí por ahora uso generalController.getLstMenu() como ejemplo,
        // igual que en NuevoController. Cuando tengas tu lista de buses,
        // reemplaza por algo como: if (lstBuses == null) ...
        if (generalController.getLstMenu() == null) {
            this.generalController.getFramework().doMensajeF("REPORTE", "No existe reporte de buses por descargar", 2);
        } else {
            try {
                //-----------------------
                Calendar calendar = Calendar.getInstance();
                String txtFecha = String.format("%02d", calendar.get(Calendar.DAY_OF_MONTH))
                        + String.format("%02d", calendar.get(Calendar.MONTH) + 1)
                        + String.format("%04d", calendar.get(Calendar.YEAR));
                //-----------------------
                Map<String, Object> Parametros = new HashMap<>();
                Parametros.put("REPORT_LOCALE", new Locale.Builder().setLanguage("es").setRegion("PE").build());
                Parametros.put("strTitulo", "LISTA GENERAL DE BUSES");
                Parametros.put("strCodigoBarra", this.generalController.getFramework().doCodigoBarra13(2, 13, 123));

                String bs_nombreDescarga = "lst_buses_" + txtFecha;
                JasperPrint jasperPrint;
                switch (intTipo) {
                    case 1 -> {
                        // Aquí también deberás cambiar la colección de datos al reporte de buses
                        // cuando lo tengas (por ahora usa lstMenu como ejemplo genérico)
                        jasperPrint = generalController.getFramework().doGenerarJasper(
                                this.generalController.getLstMenu(), // TODO: reemplazar con lista de buses
                                Parametros,
                                "reporteBuses" // nombre del jasper para buses
                        );
                        generalController.getArchivo().setStreamedFile(
                                this.generalController.getFramework().doReportePdfStream(jasperPrint, bs_nombreDescarga)
                        );
                    }
                    case 2 -> {
                        generalController.getArchivo().setNombreFile(bs_nombreDescarga);
                    }
                }
                this.generalController.getFramework().doMensajeF("REPORTE", "Archivo de buses descargado con éxito", 1);
            } catch (Exception ex) {
                this.generalController.getFramework().setBs_mensaje("Error en el procesamiento del servidor (buses)");
                this.generalController.getFramework().doMensajeF("ERROR INTERNO", this.generalController.getFramework().getBs_mensaje(), 3);
                System.out.println("doDescargar (Buses): " + ex);
            }
        }
    }

    public void doCargarBuses() {
        try {
            if (srvBus == null) {
                lstBuses = new ArrayList<>();
                System.out.println("srvBus es NULL: el lookup falló");
                return;
            }

            // ✅ Tu regla: devuelve lista con datos o vacía (nunca null)
            lstBuses = srvBus.listarBuses();
            // 2️⃣ Recalcular estado SOAT
            Date hoy = new Date();

            for (ejbBsMsgBus bus : lstBuses) {

                String estadoCalculado = calcularEstadoSoat(bus.getVigenciaSoat());

                if (!estadoCalculado.equals(bus.getEstadoSoat())) {
                    bus.setEstadoSoat(estadoCalculado);
                    srvBus.actualizar(bus); // persiste cambio
                }
            }

            System.out.println("Buses cargados: " + lstBuses.size());

        } catch (Exception e) {
            lstBuses = new ArrayList<>();
            System.out.println("Error doCargarBuses: " + e);
        }
    }

    public String doGuardarBus() {

        System.out.println("ENTRO A doGuardarBus");

        try {
            if (srvBus == null) {
                generalController.getFramework().doMensajeF("ERROR", "Servicio Bus no disponible", 3);
                return null;
            }

            clsMsgBus.setEstado("disponible");
            
            if (!validarRangosBus(clsMsgBus.getAnio(), clsMsgBus.getCapacidad())) {
    return null;
}


            ejbBsMsgBus creado = srvBus.crear(clsMsgBus);

            if (creado == null) {
                generalController.getFramework().doMensajeF("ERROR", "No se pudo registrar bus", 3);
                return null;
            }

            generalController.getFramework().doMensajeF("REGISTRO", "Bus agregado correctamente", 1);

            doCargarBuses();
            volverABloqueListaBus();

            limpiarFormBus();
            limpiarBusquedaYRegistro();
            busNuevo = null;

        } catch (Exception e) {
            System.out.println("Error doGuardarBus: " + e);
            generalController.getFramework().doMensajeF("ERROR", "No se pudo registrar bus", 3);
        }

        return null;
    }

    private void limpiarFormBus() {
        unidad = null;
        placa = null;
        modelo = null;
        anio = null;
        capacidad = null;
        estadoBus = "disponible";
    }

    private void volverABloqueListaBus() {
        blnListaRegistroBus = true;
        blnBusquedaBus = false;
    }

    public void doCargarTodosLosBuses() {

        lstBuses = (srvBus == null) ? new ArrayList<>() : srvBus.listarTodos();
        for (ejbBsMsgBus bus : lstBuses) {
            String estadoCalculado = calcularEstadoSoat(bus.getVigenciaSoat());
            if (!estadoCalculado.equals(bus.getEstadoSoat())) {
                bus.setEstadoSoat(estadoCalculado);
                srvBus.actualizar(bus);
            }
        }
    }

    public void doFiltrarBusesPorEstado() {

        System.out.println("Filtro estadoFiltro = [" + estadoFiltro + "]");

        if (srvBus == null) {
            lstBuses = new ArrayList<>();
            return;
        }

        // 1️⃣ -- SELECCIONE -- → NO HACE NADA
        if (estadoFiltro == null || estadoFiltro.isBlank()) {
            return; // 👈 importante, no recarga nada
        }

        // 2️⃣ TODOS → muestra todos los buses
        if ("TODOS".equalsIgnoreCase(estadoFiltro)) {
            lstBuses = srvBus.listarTodos();
            return;
        }

        lstBuses = srvBus.listarPorEstado(estadoFiltro);

    }

    public void doIniciarRegistroBuses() {

        // ✅ reset de edición (ESTO ES LO QUE TE FALTA)
        blnEditarBus = false;
        busEditar = null;

        // ✅ si tienes vista "todos" también resetea esos bloques
        blnVistaTodosBuses = false;
        blnSeleccionBusTodos = false;
        blnListaRegistroBusTodos = false;

        // ✅ mostrar SOLO tabla normal
        blnListaRegistroBus = true;
        blnBusquedaBus = false;

        // (opcional) limpiar filtro
        estadoFiltro = "";

        // recargar lista normal
        doCargarBuses();

        // DEBUG
        strVista = "BUSES => lista=true, editar=false, nuevo=false, todos=false";
    }

    public void doIniciarBusesTodos() {

        blnVistaTodosBuses = true;

        // Mostrar filtro + tabla
        blnSeleccionBusTodos = true;
        blnListaRegistroBusTodos = true;

        // Ocultar editar
        blnEditarBus = false;

        // Reset filtro opcional
        // estadoFiltro = "";
        doCargarTodosLosBuses();
        System.out.println("bandera activada = [" + blnVistaTodosBuses + "]");
    }

// ===================================================================
// ===== MÉTODOS PARA LISTA DE ASIGNACIONES FINALIZADAS =============
// ===================================================================
    /**
     * Método que se ejecuta al entrar a la página ListaAsignaciones.xhtml Carga
     * todas las asignaciones finalizadas y resetea los filtros
     */
    public void doIniciarVistaFinalizadas() {
        System.out.println("ENTRO A doIniciarVistaFinalizadas");

        // Resetear filtros
        mesFiltroAsignacion = null;
        anioFiltroAsignacion = null;

        // Resetear detalle
        blnDetalleAsignacionVer = false;
        asignacionDetalle = null;
        doLimpiarParticipantes();
        
        // Cargar todas las asignaciones finalizadas
        doCargarAsignacionesFinalizadas();
    }

    
    
    /**
     * Ver detalle de asignación finalizada (desde ListaAsignaciones)
     */
    public String doVerDetalleAsignacionFinalizada(ejbBsMsgAsignacion registro) {
        try {
            if (registro == null || registro.getIdAsignacion() == null) {
                generalController.getFramework().doMensajeF("VALIDACIÓN", "Asignación inválida.", 2);
                return null;
            }

            asignacionDetalle = registro;

            // Convertir INTEGER -> STRING para labels
            lblPasajerosVer = "";
            lblCapacidadBusVer = "";

            if (asignacionDetalle.getEjbBsMsgSolicitud() != null
                    && asignacionDetalle.getEjbBsMsgSolicitud().getCantidadPasajeros() != null) {
                lblPasajerosVer = asignacionDetalle.getEjbBsMsgSolicitud().getCantidadPasajeros().toString();
            }

            if (asignacionDetalle.getEjbBsMsgBus() != null
                    && asignacionDetalle.getEjbBsMsgBus().getCapacidad() != null) {
                lblCapacidadBusVer = asignacionDetalle.getEjbBsMsgBus().getCapacidad().toString();
            }

            // Encender bloque detalle
            blnDetalleAsignacionVer = true;

            // Cargar participantes desde JSON de la solicitud
            doLimpiarParticipantes();
            if (asignacionDetalle.getEjbBsMsgSolicitud() != null) {
                doCargarParticipantesDesdeJson(asignacionDetalle.getEjbBsMsgSolicitud().getParticipantesJson());
            }

        } catch (Exception e) {
            System.out.println("Error doVerDetalleAsignacionFinalizada: " + e);
            generalController.getFramework().doMensajeF("ERROR", "No se pudo cargar el detalle.", 3);
        }

        return null;
    }

    /**
     * Volver desde detalle a lista de finalizadas
     */
    public String doVolverDesdeDetalleFinalizadas() {
        // Apagar detalle
        blnDetalleAsignacionVer = false;
        asignacionDetalle = null;

        // Limpiar participantes
        doLimpiarParticipantes();

        // NO recargar, mantener el filtro actual
        // (la lista ya está en lstAsignaciones)

        return null;
    }


    
    
    /**
     * Carga todas las asignaciones con estado FINALIZADO
     */
    private void doCargarAsignacionesFinalizadas() {
        try {
            if (srvAsignacion == null) {
                lstAsignaciones = new ArrayList<>();
                System.out.println("srvAsignacion es NULL");
                return;
            }

            lstAsignaciones = srvAsignacion.listarAsignacionesFinalizadas();
            System.out.println("Asignaciones finalizadas cargadas: " + lstAsignaciones.size());

        } catch (Exception e) {
            lstAsignaciones = new ArrayList<>();
            System.out.println("Error doCargarAsignacionesFinalizadas: " + e);
        }
    }

    /**
     * Filtra las asignaciones finalizadas por mes y año Se ejecuta cuando el
     * usuario cambia cualquiera de los combos
     */
    public void doFiltrarFinalizadasPorMesAnio() {
        System.out.println("ENTRO A doFiltrarFinalizadasPorMesAnio");
        System.out.println("Mes seleccionado: " + mesFiltroAsignacion);
        System.out.println("Año seleccionado: " + anioFiltroAsignacion);

        try {
            if (srvAsignacion == null) {
                lstAsignaciones = new ArrayList<>();
                generalController.getFramework().doMensajeF("ERROR", "Servicio de asignaciones no disponible", 3);
                return;
            }

            // Si ambos filtros son null, cargar todas las finalizadas
            if (mesFiltroAsignacion == null && anioFiltroAsignacion == null) {
                lstAsignaciones = srvAsignacion.listarAsignacionesFinalizadas();
            } else {
                // Filtrar por mes y/o año
                lstAsignaciones = srvAsignacion.listarAsignacionesFinalizadasPorMesAnio(
                        mesFiltroAsignacion,
                        anioFiltroAsignacion
                );
            }

            System.out.println("Asignaciones filtradas: " + lstAsignaciones.size());

            if (lstAsignaciones.isEmpty()) {
                generalController.getFramework().doMensajeF("INFORMACIÓN",
                        "No se encontraron asignaciones finalizadas con los filtros seleccionados", 2);
            }

        } catch (Exception e) {
            lstAsignaciones = new ArrayList<>();
            System.out.println("Error doFiltrarFinalizadasPorMesAnio: " + e);
            generalController.getFramework().doMensajeF("ERROR", "Error al filtrar asignaciones", 3);
        }
    }

    /**
     * Genera la lista de años disponibles para el combo (últimos 5 años + año
     * actual)
     */
    public List<SelectItem> getListaAniosAsignacion() {
        List<SelectItem> lstAnios = new ArrayList<>();

        // Obtener año actual
        Calendar cal = Calendar.getInstance();
        int anioActual = cal.get(Calendar.YEAR);

        // Agregar años desde hace 5 años hasta el actual
        for (int i = anioActual; i >= anioActual - 5; i--) {
            lstAnios.add(new SelectItem(i, String.valueOf(i)));
        }

        return lstAnios;
    }

// ===================================================================
// ===== MÉTODOS PARA CARGA DE CSV DE PARTICIPANTES =================
// ===================================================================
    /**
     * Procesa el archivo CSV cargado con códigos de estudiantes. Busca la
     * columna "CODIGO" (case insensitive) y procesa cada fila. Soporta CSV
     * delimitado por comas o punto y coma.
     */
    public void doCargarCsvParticipantes(FileUploadEvent event) {
        System.out.println("ENTRO A doCargarCsvParticipantes");

        lstParticipantesTemp = new ArrayList<>();
        totalEncontrados = 0;
        totalNoEncontrados = 0;
        blnExcelCargado = false;
        nombreArchivoCsv = "";

        try {
            if (event == null || event.getFile() == null) {
                generalController.getFramework().doMensajeF("ERROR", "No se recibió archivo", 3);
                return;
            }

                String fileName = event.getFile().getFileName();
                nombreArchivoCsv = fileName;

            if (!fileName.toLowerCase().endsWith(".csv")) {
                generalController.getFramework().doMensajeF("ERROR", "Formato no soportado. Use archivo .csv", 3);
                return;
            }

            // Leer CSV con UTF-8
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(event.getFile().getInputStream(), "UTF-8")
            );

            String linea;
            int numLinea = 0;
            int colCodigo = -1;
            String separador = ","; // Por defecto coma
            boolean primeraLinea = true;

            while ((linea = reader.readLine()) != null) {

                // Eliminar BOM de UTF-8 (caracteres invisibles al inicio)
                if (primeraLinea) {
                    // Eliminar BOM y cualquier caracter no imprimible al inicio
                    linea = linea.replaceAll("^[\\uFEFF\\u00EF\\u00BB\\u00BF]+", "");
                    // También eliminar caracteres no ASCII al inicio
                    if (linea.length() > 0 && linea.charAt(0) > 127) {
                        linea = linea.substring(1);
                    }
                    primeraLinea = false;
                }

                // Saltar líneas vacías
                if (linea.trim().isEmpty()) {
                    continue;
                }

                // Primera línea: buscar encabezado "CODIGO"
                if (numLinea == 0) {
                    // Detectar separador (coma o punto y coma)
                    if (linea.contains(";")) {
                        separador = ";";
                    }

                    String[] columnas = linea.split(separador);

                    System.out.println("DEBUG CSV - Columnas encontradas: " + columnas.length);

                    for (int i = 0; i < columnas.length; i++) {
                        String col = columnas[i].trim().toUpperCase()
                                .replace("\"", "") // Quitar comillas
                                .replaceAll("[^A-Z0-9ÁÉÍÓÚ]", ""); // Solo letras y números

                        System.out.println("DEBUG CSV - Columna " + i + ": '" + col + "'");

                        if (col.equals("CODIGO") || col.equals("CÓDIGO")) {
                            colCodigo = i;
                            System.out.println("DEBUG CSV - Columna CODIGO encontrada en posicion: " + i);
                            break;
                        }
                    }

                    if (colCodigo == -1) {
                        System.out.println("DEBUG CSV - No se encontró columna CODIGO. Linea original: '" + linea + "'");
                        generalController.getFramework().doMensajeF("ERROR",
                                "No se encontró la columna 'CODIGO' en la primera fila del CSV", 3);
                        reader.close();
                        return;
                    }

                    numLinea++;
                    continue;
                }

                // Procesar filas de datos
                String[] valores = linea.split(separador);

                if (valores.length <= colCodigo) {
                    numLinea++;
                    continue;
                }

                String codigo = valores[colCodigo].trim().replace("\"", ""); // Quitar comillas
                if (codigo.isEmpty()) {
                    numLinea++;
                    continue;
                }

                // Verificar si el código necesita un 0 al inicio
                // Los códigos de estudiante tienen 10 dígitos, si tiene 9 le falta el 0
                if (codigo.matches("\\d+") && codigo.length() == 9) {
                    codigo = "0" + codigo;
                    System.out.println("DEBUG CSV - Código corregido agregando 0: " + codigo);
                }

                // Buscar estudiante por código
                Map<String, Object> participante = new HashMap<>();
                participante.put("codigo", codigo);

                try {
                    if (srvEstudiante != null) {
                        ejbPspFxaEstudiante estudiante = srvEstudiante.buscarCodigo(codigo);

                        if (estudiante != null) {
                            Object persona = estudiante.getDrtPersonanatural();
                            if (persona != null) {
                                try {
                                    Object idDir = persona.getClass().getMethod("getIdDir").invoke(persona);
                                    Object nombre = persona.getClass().getMethod("getNombre").invoke(persona);
                                    Object apPaterno = persona.getClass().getMethod("getApPaterno").invoke(persona);
                                    Object apMaterno = persona.getClass().getMethod("getApMaterno").invoke(persona);

                                    participante.put("idDir", idDir);
                                    participante.put("nombre", nombre);
                                    participante.put("apPaterno", apPaterno);
                                    participante.put("apMaterno", apMaterno);
                                    participante.put("encontrado", true);
                                    totalEncontrados++;
                                } catch (Exception reflectEx) {
                                    System.out.println("Error reflection: " + reflectEx);
                                    participante.put("idDir", null);
                                    participante.put("nombre", "Estudiante encontrado");
                                    participante.put("apPaterno", "");
                                    participante.put("apMaterno", "");
                                    participante.put("encontrado", true);
                                    totalEncontrados++;
                                }
                            } else {
                                participante.put("idDir", null);
                                participante.put("nombre", null);
                                participante.put("apPaterno", null);
                                participante.put("apMaterno", null);
                                participante.put("encontrado", false);
                                totalNoEncontrados++;
                            }
                        } else {
                            participante.put("idDir", null);
                            participante.put("nombre", null);
                            participante.put("apPaterno", null);
                            participante.put("apMaterno", null);
                            participante.put("encontrado", false);
                            totalNoEncontrados++;
                        }
                    } else {
                        participante.put("encontrado", false);
                        participante.put("nombre", null);
                        participante.put("apPaterno", null);
                        participante.put("apMaterno", null);
                        totalNoEncontrados++;
                    }
                } catch (Exception e) {
                    System.out.println("Error buscando código " + codigo + ": " + e);
                    participante.put("encontrado", false);
                    participante.put("nombre", null);
                    participante.put("apPaterno", null);
                    participante.put("apMaterno", null);
                    totalNoEncontrados++;
                }

                lstParticipantesTemp.add(participante);
                numLinea++;
            }

            reader.close();
            blnExcelCargado = true;

            String mensaje = "CSV procesado: " + totalEncontrados + " encontrados, " + totalNoEncontrados + " no encontrados";
            System.out.println(mensaje);
            generalController.getFramework().doMensajeF("CARGA EXITOSA", mensaje, 1);
                    
            // Forzar actualización solo de la sección de participantes (no borrar datos del formulario)
            PrimeFaces.current().ajax().update("frmPrincipal:pngParticipantesNuevo", "frmPrincipal:pngParticipantesEdit");
        

        } catch (Exception e) {
            System.out.println("Error doCargarCsvParticipantes: " + e);
            generalController.getFramework().doMensajeF("ERROR", "Error al procesar el archivo CSV: " + e.getMessage(), 3);
        }
    }

    /**
     * Convierte la lista de participantes a JSON para guardar en BD
     */
    private String convertirParticipantesAJson() {
        if (lstParticipantesTemp == null || lstParticipantesTemp.isEmpty()) {
            return null;
        }

        StringBuilder json = new StringBuilder();
        json.append("{\"participantes\":[");

        for (int i = 0; i < lstParticipantesTemp.size(); i++) {
            Map<String, Object> p = lstParticipantesTemp.get(i);

            json.append("{");
            json.append("\"codigo\":\"").append(p.get("codigo")).append("\",");
            json.append("\"idDir\":").append(p.get("idDir") != null ? p.get("idDir") : "null").append(",");
            json.append("\"nombre\":").append(p.get("nombre") != null ? "\"" + p.get("nombre") + "\"" : "null").append(",");
            json.append("\"apPaterno\":").append(p.get("apPaterno") != null ? "\"" + p.get("apPaterno") + "\"" : "null").append(",");
            json.append("\"apMaterno\":").append(p.get("apMaterno") != null ? "\"" + p.get("apMaterno") + "\"" : "null").append(",");
            json.append("\"encontrado\":").append(p.get("encontrado"));
            json.append("}");

            if (i < lstParticipantesTemp.size() - 1) {
                json.append(",");
            }
        }

        json.append("],");
        json.append("\"totalEncontrados\":").append(totalEncontrados).append(",");
        json.append("\"totalNoEncontrados\":").append(totalNoEncontrados).append(",");
        json.append("\"fechaCarga\":\"").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())).append("\"");
        json.append("}");

        return json.toString();
    }

    /**
     * Parsea el JSON de participantes para mostrar en la vista de edición
     */
    public void doCargarParticipantesDesdeJson(String json) {
        lstParticipantesTemp = new ArrayList<>();
        totalEncontrados = 0;
        totalNoEncontrados = 0;
        blnExcelCargado = false;

        if (json == null || json.isEmpty()) {
            return;
        }

        try {
            // Parseo simple del JSON (sin librerías externas)
            // Buscar el array de participantes
            int startArray = json.indexOf("[");
            int endArray = json.lastIndexOf("]");

            if (startArray == -1 || endArray == -1) {
                return;
            }

            String arrayContent = json.substring(startArray + 1, endArray);

            // Separar por objetos
            String[] objetos = arrayContent.split("\\},\\{");

            for (String obj : objetos) {
                obj = obj.replace("{", "").replace("}", "");
                Map<String, Object> participante = new HashMap<>();

                String[] campos = obj.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");

                for (String campo : campos) {
                    String[] keyValue = campo.split(":", 2);
                    if (keyValue.length == 2) {
                        String key = keyValue[0].replace("\"", "").trim();
                        String value = keyValue[1].trim();

                        if (value.equals("null")) {
                            participante.put(key, null);
                        } else if (value.equals("true")) {
                            participante.put(key, true);
                            if (key.equals("encontrado")) {
                                totalEncontrados++;
                            }
                        } else if (value.equals("false")) {
                            participante.put(key, false);
                            if (key.equals("encontrado")) {
                                totalNoEncontrados++;
                            }
                        } else {
                            participante.put(key, value.replace("\"", ""));
                        }
                    }
                }

                if (!participante.isEmpty()) {
                    lstParticipantesTemp.add(participante);
                }
            }

            blnExcelCargado = !lstParticipantesTemp.isEmpty();

        } catch (Exception e) {
            System.out.println("Error parseando JSON de participantes: " + e);
        }
    }

    /**
     * Limpia la lista de participantes temporal
     */
    public void doLimpiarParticipantes() {
        lstParticipantesTemp = new ArrayList<>();
        totalEncontrados = 0;
        totalNoEncontrados = 0;
        blnExcelCargado = false;
        nombreArchivoCsv = "";
    }

// ===================================================================
// ===== GETTERS Y SETTERS PARA PARTICIPANTES =======================
// ===================================================================
    public List<Map<String, Object>> getLstParticipantesTemp() {
        return lstParticipantesTemp;
    }

    public void setLstParticipantesTemp(List<Map<String, Object>> lstParticipantesTemp) {
        this.lstParticipantesTemp = lstParticipantesTemp;
    }

    public int getTotalEncontrados() {
        return totalEncontrados;
    }

    public String getTotalEncontradosStr() {
        return String.valueOf(totalEncontrados);
    }

    public void setTotalEncontrados(int totalEncontrados) {
        this.totalEncontrados = totalEncontrados;
    }

    public int getTotalNoEncontrados() {
        return totalNoEncontrados;
    }

    public String getTotalNoEncontradosStr() {
        return String.valueOf(totalNoEncontrados);
    }

    public void setTotalNoEncontrados(int totalNoEncontrados) {
        this.totalNoEncontrados = totalNoEncontrados;
    }

    public boolean isBlnExcelCargado() {
        return blnExcelCargado;
    }

    public void setBlnExcelCargado(boolean blnExcelCargado) {
        this.blnExcelCargado = blnExcelCargado;
    }

    // 4. Métodos privados adicionales (si los necesitas)
    // private void cargarListaBuses() { ... }
}
