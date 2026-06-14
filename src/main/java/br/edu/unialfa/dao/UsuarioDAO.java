package br.edu.unialfa.dao;

import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.model.PerfilAcesso;
import br.edu.unialfa.model.Usuario;
import br.edu.unialfa.util.SenhaUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO extends Dao implements IUsuarioDAO {

    @Override
    public Usuario autenticar(String login, String senha) throws PortalException {
        // Busca pelo login ativo; depois verifica o hash da senha
        String sql = "SELECT * FROM usuarios WHERE login=? AND ativo=TRUE";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = mapear(rs);
                    if (SenhaUtil.verificar(senha, u.getSenha())) return u;
                }
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao autenticar usuario: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public Usuario buscarPorLogin(String login) throws PortalException {
        String sql = "SELECT * FROM usuarios WHERE login=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao buscar usuario por login: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public void inserir(Usuario usuario) throws PortalException {
        String sql = "INSERT INTO usuarios (nome, login, senha, perfil, ativo) VALUES (?,?,?,?,?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getLogin());
            ps.setString(3, usuario.getSenha());
            ps.setString(4, usuario.getPerfil().name());
            ps.setBoolean(5, usuario.isAtivo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) usuario.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062)
                throw new PortalException("Ja existe um usuario com esse login.", e);
            throw new PortalException("Erro ao inserir usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Usuario usuario) throws PortalException {
        String sql = "UPDATE usuarios SET nome=?, login=?, perfil=? WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getLogin());
            ps.setString(3, usuario.getPerfil().name());
            ps.setInt(4, usuario.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062)
                throw new PortalException("Ja existe outro usuario com esse login.", e);
            throw new PortalException("Erro ao atualizar usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) throws PortalException {
        String sql = "DELETE FROM usuarios WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PortalException("Erro ao excluir usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public Usuario buscarPorId(int id) throws PortalException {
        String sql = "SELECT * FROM usuarios WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao buscar usuario: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Usuario> listar() throws PortalException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE perfil NOT IN ('ALUNO','EMPRESA') ORDER BY nome";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new PortalException("Erro ao listar usuarios: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void atualizarAtivo(int id, boolean ativo) throws PortalException {
        String sql = "UPDATE usuarios SET ativo=? WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, ativo);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PortalException("Erro ao atualizar status do usuario: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizarSenha(int id, String novoHash) throws PortalException {
        String sql = "UPDATE usuarios SET senha=? WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, novoHash);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PortalException("Erro ao redefinir senha: " + e.getMessage(), e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("login"),
                rs.getString("senha"),
                PerfilAcesso.valueOf(rs.getString("perfil")),
                rs.getBoolean("ativo")
        );
    }
}
