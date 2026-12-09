package br.edu.iftm.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.edu.iftm.api.entity.Usuario;
import br.edu.iftm.api.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    // Injeção de dependência via construtor (boa prática no Spring)
    // Pode usar o allArgsConstructor do Lombok	
    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return repository.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado com o ID: " + id));
    }

    @Transactional
    public Usuario salvar(Usuario usuario) {
    	// Se quiser fazer a validação manual
    	validarCamposObrigatorios(usuario);

        if (repository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("Este e-mail já está cadastrado.");
        }
//Já tem o @PrePersist na Entity	
//        if (usuario.getDataRegistro() == null) {
//            usuario.setDataRegistro(LocalDateTime.now());
//        }

        return repository.save(usuario);
    }

    @Transactional
    public Usuario atualizar(Long id, Usuario dadosAtualizados) {
        Usuario usuarioExistente = buscarPorId(id);
// Não podemos atualizar email ou criamos alguma estratégia para verificar...
//        usuarioExistente.setEmail(dadosAtualizados.getEmail());
        usuarioExistente.setNome(dadosAtualizados.getNome());
        usuarioExistente.setSenha(dadosAtualizados.getSenha());
        
        // Atualize outros campos conforme a sua entidade 

        return repository.save(usuarioExistente);
    }

    @Transactional
    public void deletar(Long id) {
        Usuario usuario = buscarPorId(id);
        repository.delete(usuario);
    }
    
    private void validarCamposObrigatorios(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Os dados do usuário não podem ser nulos.");
        }
        if (usuario.getNome() == null || usuario.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório.");
        }
        if (usuario.getEmail() == null || usuario.getEmail().isBlank()) {
            throw new IllegalArgumentException("O e-mail é obrigatório.");
        }
        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            throw new IllegalArgumentException("A senha é obrigatória.");
        }
    }
}
