package ws;

import ejbPasaporte.ejb.negocio.ejbPspFxaEstudianteServiceLocal;
import ejbPasaporte.entidades.ejbPspFxaEstudiante;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import javax.naming.*;
import libreriaUdemsi.funciones.libreriaGeneral;
import static libreriaUdemsi.funciones.libreriaGeneral.doGenerarJNDI;
import lombok.*;


@Path("/acceso")
@Getter
public class NewWebService {

    private libreriaGeneral framework =new libreriaGeneral();
    
    ejbPspFxaEstudianteServiceLocal srvFxaEstudiante;
    
    public NewWebService(){
        try{
        Context context=(Context) new InitialContext();
        srvFxaEstudiante=(ejbPspFxaEstudianteServiceLocal) context.lookup(doGenerarJNDI("ejbPasaporte","1.0","ejbPspFxaEstudianteServiceLocal"));
        }catch(NamingException e){
            
        }
    }
    
    @GET
    @Path("/auntenficar/{strCodigo}/{strClave}")
    @Produces(MediaType.APPLICATION_JSON)
    public int auntentificar(@PathParam("strCodigo") String strCodigo, @PathParam("strClave") String strClave) {
        ejbPspFxaEstudiante objEstudiante=this.srvFxaEstudiante.buscarCodigo(strCodigo);
        return this.srvFxaEstudiante.autentificarEstudiante(objEstudiante, objEstudiante.getDrtPersonanatural().getNumeroPndid(), framework.doEncriptar(strClave, "SHA-1"));
    }

}
