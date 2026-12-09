package br.edu.iftm.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.edu.iftm.api.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>{
	public boolean existsByEmail(String email);
}
