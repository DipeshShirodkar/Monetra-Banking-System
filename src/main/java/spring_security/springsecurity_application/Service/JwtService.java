package spring_security.springsecurity_application.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoder;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;

@Service
//     1.GENERATE SECRET  KEY
//     2.GENERATE TOKEN
//     3.VALIDATE TOKEN

public class JwtService {
    //45
    private static final String SECRET =
            "YOUR_SECRET";


    private SecretKey generateSecretKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET));
    }

    public String generateToken(String empName){
        return Jwts.builder()
                .subject(empName)
                .expiration(new Date(System.currentTimeMillis()+ 1000 * 60 * 60 * 24))
                .signWith(generateSecretKey())
                .compact();

    }

    public Claims validateToken(String token){
        return Jwts.parser()
                .verifyWith(generateSecretKey())
                .build()
                .parseSignedClaims(token).getBody();

    }

}
