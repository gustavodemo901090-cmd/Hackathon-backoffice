package br.edu.unialfa.dao;

import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.model.Aluno;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlunoDAO extends Dao implements IAlunoDAO {

    @Override
    public void inserir(Aluno aluno) throws PortalException {
        String sql = "INSERT INTO alunos (nome, email, telefone, curso, periodo, aptoEstagio, usuarioId, createdAt, updatedAt) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, aluno.getNome());
            ps.setString(2, aluno.getEmail());
            ps.setString(3, aluno.getTelefone());
            ps.setString(4, aluno.getCurso());
            ps.setInt(5, aluno.getPeriodo());
            ps.setBoolean(6, aluno.isAptoEstagio());
            if (aluno.getUsuarioId() != null) ps.setInt(7, aluno.getUsuarioId());
            else ps.setNull(7, Types.INTEGER);
            ps.setTimestamp(8, new Timestamp(System.currentTimeMillis()));
            ps.setTimestamp(9, new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) aluno.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062)
                throw new PortalException("Ja existe um aluno com esse e-mail.", e);
            throw new PortalException("Erro ao inserir aluno: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Aluno aluno) throws PortalException {
        String sql = "UPDATE alunos SET nome=?, email=?, telefone=?, curso=?, periodo=?, aptoEstagio=?, updatedAt=? WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, aluno.getNome());
            ps.setString(2, aluno.getEmail());
            ps.setString(3, aluno.getTelefone());
            ps.setString(4, aluno.getCurso());
            ps.setInt(5, aluno.getPeriodo());
            ps.setBoolean(6, aluno.isAptoEstagio());
            ps.setTimestamp(7, new Timestamp(System.currentTimeMillis()));
            ps.setInt(8, aluno.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062)
                throw new PortalException("Ja existe outro aluno com esse e-mail.", e);
            throw new PortalException("Erro ao atualizar aluno: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) throws PortalException {
        String sql = "DELETE FROM alunos WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451)
                throw new PortalException("Nao e possivel excluir o aluno pois existem candidaturas vinculadas a ele.", e);
            throw new PortalException("Erro ao excluir aluno: " + e.getMessage(), e);
        }
    }

    @Override
    public Aluno buscarPorId(int id) throws PortalException {
        String sql = "SELECT * FROM alunos WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao buscar aluno: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Aluno> listar() throws PortalException {
        List<Aluno> lista = new ArrayList<>();
        String sql = "SELECT * FROM alunos ORDER BY nome";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new PortalException("Erro ao listar alunos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public List<Aluno> buscarPorNomeOuEmail(String termo) throws PortalException {
        List<Aluno> lista = new ArrayList<>();
        String sql = "SELECT * FROM alunos WHERE nome LIKE ? OR email LIKE ? ORDER BY nome";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String like = "%" + termo + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao pesquisar alunos: " + e.getMessage(), e);
        }
        return lista;
    }

    private Aluno mapear(ResultSet rs) throws SQLException {
        int usuarioIdRaw = rs.getInt("usuarioId");
        Integer usuarioId = rs.wasNull() ? null : usuarioIdRaw;
        return new Aluno(
                rs.getInt("id"),
                rs.getString("nome"),
                rs.getString("email"),
                rs.getString("telefone"),
                rs.getString("curso"),
                rs.getInt("periodo"),
                rs.getBoolean("aptoEstagio"),
                usuarioId
        );
    }
}
