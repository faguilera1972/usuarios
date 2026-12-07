package ce.ventas.usuarios.security;

import ce.ventas.usuarios.domain.UsuarioDomain;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * Emite tokens JWT firmados con HS256. Los demás servicios deben validarlos con el mismo secreto.
 */
@Component
public class JwtService {

    public static final String EMISOR = "usuarios";
    private static final int SECRETO_MIN_BYTES = 32;

    private final byte[] secreto;
    private final Duration duracion;

    public JwtService(@Value("${jwt.secret}") String secreto,
                      @Value("${jwt.expiration-minutes}") long minutos) {
        this.secreto = secreto.getBytes(StandardCharsets.UTF_8);
        if (this.secreto.length < SECRETO_MIN_BYTES) {
            throw new IllegalStateException("jwt.secret debe tener al menos " + SECRETO_MIN_BYTES + " bytes");
        }
        this.duracion = Duration.ofMinutes(minutos);
    }

    public String generarToken(UsuarioDomain usuario) {
        Instant ahora = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(EMISOR)
                .subject(String.valueOf(usuario.id()))
                .claim("correo", usuario.correoElectronico())
                .claim("nombre", usuario.nombre())
                .issueTime(Date.from(ahora))
                .expirationTime(Date.from(ahora.plus(duracion)))
                .build();
        try {
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            jwt.sign(new MACSigner(secreto));
            return jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException("No se pudo firmar el token", e);
        }
    }

    public long duracionEnSegundos() {
        return duracion.toSeconds();
    }
}
