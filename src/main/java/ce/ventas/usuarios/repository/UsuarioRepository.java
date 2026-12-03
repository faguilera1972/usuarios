package ce.ventas.usuarios.repository;

import ce.ventas.usuarios.entities.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Integer> {

    boolean existsByCorreoElectronico(String correoElectronico);

    boolean existsByCorreoElectronicoAndIdNot(String correoElectronico, Integer id);

    List<UsuarioEntity> findByNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);
}
