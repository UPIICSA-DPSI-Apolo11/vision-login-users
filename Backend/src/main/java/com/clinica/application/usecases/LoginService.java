package com.clinica.application.usecases;

import com.clinica.domain.model.Credenciales;
import com.clinica.infrastructure.repositories.CredencialesRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class LoginService {
    @Autowired
    private CredencialesRepository credencialesRepository;

    public Optional<Credenciales> authenticate(String username, String password) {
        Optional<Credenciales> credOpt = credencialesRepository.findByUsername(username);
        if (credOpt.isPresent()) {
            Credenciales cred = credOpt.get();
            // Aquí deberías validar el hash y salt de la contraseña
            // Por simplicidad, solo compara el texto plano (NO USAR EN PRODUCCIÓN)
            if (cred.getPasswordHash().equals(password)) {
                return Optional.of(cred);
            }
        }
        return Optional.empty();
    }
}
