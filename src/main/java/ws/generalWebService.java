package ws;

import ejbPasaporte.ejb.negocio.*;
import ejbPasaporte.entidades.*;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import javax.naming.*;
import libreriaUdemsi.clases.*;
import libreriaUdemsi.funciones.*;
import static libreriaUdemsi.funciones.libreriaGeneral.doGenerarJNDI;
import libreriaUdemsi.ws.*;
import lombok.*;

@Path("/general") // Ruta base del servicio
@Getter
@Setter
public class generalWebService {

    private libreriaGeneral framework = new libreriaGeneral();
    //EJB's
    ejbPspFxaEstudianteServiceLocal srvFxaEstudiante;
    ejbPspPspUsuarioWsServiceLocal srvPspUsuarioWs;

    public generalWebService() {
        try {
            Context context = (Context) new InitialContext();
            srvPspUsuarioWs = (ejbPspPspUsuarioWsServiceLocal) context.lookup(doGenerarJNDI("ejbPasaporte", "1.0", "ejbPspPspUsuarioWsServiceLocal"));
            srvFxaEstudiante = (ejbPspFxaEstudianteServiceLocal) context.lookup(doGenerarJNDI("ejbPasaporte", "1.0", "ejbPspFxaEstudianteServiceLocal"));
        } catch (NamingException e) {
            System.out.println("error generalController: " + e);
        }
    }

    //Funciones
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response login(gralUsuarioWS request) {
        // verificando usuario 
        String rpta=this.srvPspUsuarioWs.validarUsuario(request.getUsername(), request.getPassword());
        System.out.println("llego a /general/login");
        if ("ok".equals(rpta)) {
            String token = JwtUtil.generateToken(request.getUsername());
            return Response.ok(new gralUsuarioWS(token)).build();
        }
        return Response.status(Response.Status.UNAUTHORIZED).entity("Credenciales incorrectas").build();
    }

    @GET
    @Path("/autentificarEstudiante/{strCodigo}/{strClave}")
    @Produces(MediaType.APPLICATION_JSON)
    public int autentificarEstudiante(@PathParam("strCodigo") String strCodigo, @PathParam("strClave") String strClave) {
        ejbPspFxaEstudiante objEstudiante = this.srvFxaEstudiante.buscarCodigo(strCodigo);
        return this.srvFxaEstudiante.autentificarEstudiante(objEstudiante, objEstudiante.getDrtPersonanatural().getNumeroPndid(), framework.doEncriptar(strClave, "SHA-1"));
    }

}
