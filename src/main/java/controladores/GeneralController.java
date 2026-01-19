package controladores;

import jakarta.inject.*;
import jakarta.enterprise.context.*;
import jakarta.faces.context.*;
import jakarta.faces.application.ViewExpiredException;
import jakarta.servlet.http.*;
import jakarta.servlet.ServletContext;
import java.util.*;
import java.text.*;
import libreriaUdemsi.clases.*;
import libreriaUdemsi.controlador.*;
import lombok.*;
import ejbPasaporte.entidades.*;
import ejbPasaporte.ejb.negocio.*;
import javax.naming.*;
import static libreriaUdemsi.funciones.libreriaGeneral.doGenerarJNDI;

import jakarta.annotation.PostConstruct;

@Named(value = "generalController")
@SessionScoped
@Getter
@Setter
public class GeneralController extends BaseController {

    //1. Atributos
    /////////////////////////////////////////////////////////////////////////////
    //---Variables globales propias de la aplicación-----------------------------
    private ejbPspFxaEstudiante usuarioAlumno;
    private ejbPspPspUsuario usuarioTrabajador;
    //2. EJB
    ejbPspFxaEstudianteServiceLocal srvFxaEstudiante;
    ejbPspPspUsuarioServiceLocal srvPspUsuario;
    ejbPspPspGroupUserServiceLocal srvPspGroupUser;

    public GeneralController() {
        try {
            Context context = (Context) new InitialContext();
            srvFxaEstudiante = (ejbPspFxaEstudianteServiceLocal) context.lookup(doGenerarJNDI("ejbPasaporte", "1.0", "ejbPspFxaEstudianteServiceLocal"));
            srvPspUsuario = (ejbPspPspUsuarioServiceLocal) context.lookup(doGenerarJNDI("ejbPasaporte", "1.0", "ejbPspPspUsuarioServiceLocal"));
            srvPspGroupUser = (ejbPspPspGroupUserServiceLocal) context.lookup(doGenerarJNDI("ejbPasaporte", "1.0", "ejbPspPspGroupUserServiceLocal"));
        } catch (NamingException e) {
            System.out.println("error generalController: " + e);
        }
    }

    //3. Acciones JSF Generales
    /////////////////////////////////////////////////////////////////////////////////////////
    // Funcion para configurar la aplicación o módulo
    public void doIniciarAplicacion() {
        //----Iniciando para valores de autentificacion 
        System.out.println("llego a doIniciarAplicacion");
        this.setUsuario(new gralUsuarioSistema());
        this.getUsuario().setBlnLogueado(Boolean.FALSE);
        this.setModulo(new gralModuloWeb());
        this.setArchivo(new gralArchivoServidor());
        this.setClsBusqueda(new gralBusqueda());
        //----Inciando el Servidor
        this.getModulo().setIntServidor(Integer.parseInt(this.getFramework().doLeerVariableXml(this.getRutaXml(), "Servidor")));
        //----Iniciando valores de la aplicacion
        this.getModulo().setNombre("OMASEGE");  //Titulo en la ventana de logueo
        this.getModulo().setTitulo("OmasegeUNS");        //Titulo en el navegador 
        this.getModulo().setCabecera("DEPARTAMENTO DE OMASEGE"); //Titulo general en la aplicación en la plantilla  
        this.getModulo().setIntTipo(2);                       //1: Alumno 2:Trabajador 3:Externo
        this.getModulo().setVersion("1.0.0");
        this.getModulo().setIntUsuarioAdm(139);           //Código Gid de la aplicación en modo administrador
        this.getModulo().setIntUsuarioMan(2);            //Código Gid de la aplicación en modo mantenimiento
        this.getModulo().setIntUsuarioCon(3);            //Código Gid de la aplicación en modo consultor
        this.getModulo().setBlnModoAdm(Boolean.FALSE);
        this.getModulo().setBlnModoMan(Boolean.FALSE);
        this.getModulo().setBlnModoCon(Boolean.FALSE);
        this.getModulo().setBlnDescarga(Boolean.FALSE);
        //Texto de presentacion en la ventana de bienvenida
        this.getModulo().setPresentacion("El presente módulo le permite a alumnos (pre y posgrado), tener acceso a su información academica, ");
        this.getModulo().setPresentacion(this.getModulo().getPresentacion() + " <br/>");
        //-------------------------------------------------------------------------
        this.setModulo(this.doCargarColor(this.getModulo()));
        //Solo para pruebas en desarrollo
        if (this.getModulo().getIntServidor() == 0) {
            this.getUsuario().setStrUsuario("HNINAQUISPE");
            this.getUsuario().setStrSeguridad("042899315404");
            this.getUsuario().setStrClave("12345");
        }
    }

    // Código para establecer el menú de la aplicación
    public void doCargarMenu() {
        //---Variables-----------
        List<gralMenuSub> lstSubMenu;
        gralMenuGeneral menu;
        this.getLstMenu().clear();
        
        //---Menu 01: SOLICITUDES----------------//
        lstSubMenu = new ArrayList<>();
        menu = new gralMenuGeneral(1, "SOLICITUD", "fa fa-clipboard", null, "d-block");
        lstSubMenu.add(new gralMenuSub(41, "Registrar solicitud", null, null, null, true));
        this.getLstMenu().add(doAgregarMenu(menu, lstSubMenu));
        
        //---Menu 02: ASIGNACIONES----------------//
        lstSubMenu = new ArrayList<>();
        menu = new gralMenuGeneral(2, "ASIGNACION", "fa fa-edit", null, "d-block");
        lstSubMenu.add(new gralMenuSub(31, "Asignar", null, null, null, true));
        lstSubMenu.add(new gralMenuSub(32, "Lista de asignaciones", null, null, null, true));
        this.getLstMenu().add(doAgregarMenu(menu, lstSubMenu));
        
        //---Menu 03: CONDUCTOR----------------//
        lstSubMenu = new ArrayList<>();
        menu = new gralMenuGeneral(3, "CONDUCTOR", "fa fa-id-badge", null, "d-block");
        lstSubMenu.add(new gralMenuSub(11, "Registrar conductor", null, null, null, true));
        this.getLstMenu().add(doAgregarMenu(menu, lstSubMenu));
        
        //---Menu 04: BUS----------------//
        lstSubMenu = new ArrayList<>();
        menu = new gralMenuGeneral(4, "BUS", "fa fa-bus", null, "d-block");
        lstSubMenu.add(new gralMenuSub(21, "Registrar bus", null, null, null, true));
        lstSubMenu.add(new gralMenuSub(22, "Listar buses", null, null, null, true));
        this.getLstMenu().add(doAgregarMenu(menu, lstSubMenu));

        ////////////////////////////////////////////////////////////////////////
    }

    // Código para la navegacion de cada menú
    public String doNavegacion(int idMenu, int idSubMenu) {
        String ruta = "";
        System.out.println("menu y submenu: " + idMenu + " - " + idSubMenu);
        this.getModulo().setBlnPrimerAcceso(Boolean.TRUE);
        this.setStrIcono(this.getLstMenu().get(idMenu - 1).getIcono());
        ruta = switch (idSubMenu) {
            case 0 ->
                "acceso.ok";
            // CONDUCTORES
            case 11 ->
                "conductores.registrar";
            // BUSES
            case 21 ->
                "buses.registrar";          // <-- outcome para registrar buses
            case 22 ->
                "buses.listar";

            // ASIGNACIONES
            case 31 ->
                "asignaciones.registrar";          // <-- outcome para registrar buses
            case 32 ->
                "asignaciones.listar";
            // SOLICITUDES
            case 41 ->
                "solicitudes.registrar";          // <-- outcome para registrar buses

            default ->
                "construccion.ok";
        };
        return ruta;
    }

    // Funcion para el logueo o acceso a la aplicación 
    public String doLogueo() {
        try {
            //1. revisando si existe el usuario
            getSessionGral().setAttribute("blnAutorizado", "FALSE");
            this.getUsuario().setStrUsuario(this.getUsuario().getStrUsuario().trim().toUpperCase());
            System.out.println("clave: " + this.getUsuario().getStrClave());
            //----------------------------------------------------------------------------------------
            if (this.getModulo().getIntTipo() == 1) {
                this.usuarioAlumno = this.srvFxaEstudiante.buscarCodigo(this.getUsuario().getStrUsuario().toUpperCase());
            } else if (this.getModulo().getIntTipo() == 2) {
                this.usuarioTrabajador = this.srvPspUsuario.buscarUsuario(this.getUsuario().getStrUsuario().toUpperCase());
            }
            if (this.usuarioAlumno == null && this.usuarioTrabajador == null) {
                this.getFramework().doMensajeF("ERROR EN USUARIO", "El nombre de usuario es invalido, por favor verifique!", 3);
            } else {
                int idRpta = 3;
                if (this.getModulo().getIntTipo() == 1) {
                    idRpta = this.srvFxaEstudiante.autentificarEstudiante(this.usuarioAlumno, this.getUsuario().getStrSeguridad(), this.getFramework().doEncriptar(this.getUsuario().getStrClave(), "SHA-1"));
                } else if (this.getModulo().getIntTipo() == 2) {
                    idRpta = this.srvPspUsuario.autentificarUsuario(this.usuarioTrabajador, this.getUsuario().getStrSeguridad(), this.getFramework().doEncriptar2(this.getUsuario().getStrClave()));
                }
                switch (idRpta) {
                    case 0 -> {
                        Boolean blnPermiso = Boolean.TRUE;
                        //----------------------------------------
                        if (this.getModulo().getIntTipo() == 2) {
                            //Verificar tipo de usuario [Administrador ADM | Mantenimiento MAN | Consultor CON]
                            this.setRol(this.doBuscarRol());
                            switch (this.getRol()) {
                                case ADM ->
                                    this.getModulo().setBlnModoAdm(true);
                                case MAN ->
                                    this.getModulo().setBlnModoMan(true);
                                case CON ->
                                    this.getModulo().setBlnModoCon(true);
                                default ->
                                    blnPermiso = false;
                            }
                        }
                        //----------------------------------------
                        if (blnPermiso) {
                            getSessionGral().setAttribute("blnAutorizado", "TRUE");
                            this.getUsuario().setBlnLogueado(Boolean.TRUE);
                            if (this.getModulo().getIntTipo() == 1) {
                                this.getUsuario().setStrNombreCompleto(this.usuarioAlumno.getDrtPersonanatural().getNombreCompleto());
                            }
                            if (this.getModulo().getIntTipo() == 2) {
                                this.getUsuario().setStrNombreCompleto(this.usuarioTrabajador.getDrtDirectorio().getDrtPersonanatural().getNombreCompleto());
                            }
                            this.doCargarMenu();
                            //Estableciendo manualmente el rol del usuario ya logueado
                            this.setSessionGral((HttpSession) FacesContext.getCurrentInstance().getExternalContext().getSession(true));
                            this.getSessionGral().setAttribute("userRole", "USER");
                            //-------------------------------------------
                            return "acceso.ok";
                        } else {
                            this.getFramework().doMensajeF("El usuario no tiene permisos para acceder a la aplicación.", "", 3);
                        }
                    }
                    case 1 -> {
                        //---- Error en DNI o idCard [dato de seguridad]
                        if (this.getModulo().getIntTipo() == 1) {
                            this.getFramework().doMensajeF("Error en número de DNI", "El número de DNI es incorrecto, verifique!.", 3);
                        } else if (this.getModulo().getIntTipo() == 2) {
                            this.getFramework().doMensajeF("Error en número de IDCARD", "El número de tarjeta es incorrecto, verifique!.", 3);
                        }
                    }
                    case 2 -> //Error en clave       
                        this.getFramework().doMensajeF("Error en contraseña", "La contraseña es incorrecta, verifique!", 3);
                    case 3 -> //Error general
                        this.getFramework().doMensajeF("Error de autentificación", "Error en el procesamiento del servidor.", 3);
                }
            }
        } catch (Exception e) {
            this.getFramework().doMensajeF("Error general en el servidor", "Error en el servidor.", 3);
            System.out.println("Exception: " + e);
        }
        return "";
    }

    //4. Acciones JSF de la Aplicacion
    // Función para descargar un documento alojado en el servidor de aplicaciones 
    public void doDescargarReglamento() {
        try {
            this.getArchivo().setStreamedFile(this.getFramework().doDescargarFile("E:/UDEMSI-SIIGAA/Reglamentos", "ReglamentoCargaLectiva.pdf"));
            if (this.getArchivo().getStreamedFile() == null) {
                this.getFramework().setBs_mensaje("El archivo no existe en el servidor");
                this.getFramework().doMensajeF("DESCARGA", this.getFramework().getBs_mensaje(), 3);
            }
        } catch (Exception ex) {
            System.out.println("DescargaReglamento: Se salto al error");
            this.getFramework().setBs_mensaje("Error en el procesamiento del servidor");
            this.getFramework().doMensajeF("ERROR INTERNO", this.getFramework().getBs_mensaje(), 3);
        }
    }

    // Funcion privada para validar tipo de rol de usuario
    private Rol doBuscarRol() {
        if (this.srvPspGroupUser.buscarGrupoUsuario(this.usuarioTrabajador, this.getModulo().getIntUsuarioAdm()) != null) {
            return Rol.ADM;
        }
        if (this.srvPspGroupUser.buscarGrupoUsuario(this.usuarioTrabajador, this.getModulo().getIntUsuarioMan()) != null) {
            return Rol.MAN;
        }
        if (this.srvPspGroupUser.buscarGrupoUsuario(this.usuarioTrabajador, this.getModulo().getIntUsuarioCon()) != null) {
            return Rol.CON;
        }
        return Rol.NONE;
    }
}
