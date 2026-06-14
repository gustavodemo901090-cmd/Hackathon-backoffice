package br.edu.unialfa.dao;

import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.model.Empresa;
import br.edu.unialfa.model.ModalidadeVaga;
import br.edu.unialfa.model.StatusEmpresa;
import br.edu.unialfa.model.StatusVaga;
import br.edu.unialfa.model.Vaga;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VagaDAO extends Dao implements IVagaDAO {

    // SQL base que sempre faz JOIN com empresas — elimina consultas extras por vaga
    private static final String SQL_SELECT =
        "SELECT v.*, e.id AS emp_id, e.razaoSocial, e.nomeFantasia, e.cnpj, " +
        "       e.email AS emp_email, e.telefone AS emp_telefone, e.status AS emp_status, e.usuarioId AS emp_usuarioId " +
        "FROM vagas v " +
        "JOIN empresas e ON v.empresaId = e.id ";

    @Override
    public void inserir(Vaga vaga) throws PortalException {
        String sql = "INSERT INTO vagas (titulo, descricao, requisitos, bolsa, modalidade, status, empresaId, createdAt, updatedAt) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, vaga.getTitulo());
            ps.setString(2, vaga.getDescricao());
            ps.setString(3, vaga.getRequisitos());
            ps.setBigDecimal(4, vaga.getBolsa());
            ps.setString(5, vaga.getModalidade().name());
            ps.setString(6, vaga.getStatus().name());
            ps.setInt(7, vaga.getEmpresa().getId());
            ps.setTimestamp(8, new Timestamp(System.currentTimeMillis()));
            ps.setTimestamp(9, new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) vaga.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao inserir vaga: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Vaga vaga) throws PortalException {
        String sql = "UPDATE vagas SET titulo=?, descricao=?, requisitos=?, bolsa=?, modalidade=?, status=?, empresaId=?, updatedAt=? WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, vaga.getTitulo());
            ps.setString(2, vaga.getDescricao());
            ps.setString(3, vaga.getRequisitos());
            ps.setBigDecimal(4, vaga.getBolsa());
            ps.setString(5, vaga.getModalidade().name());
            ps.setString(6, vaga.getStatus().name());
            ps.setInt(7, vaga.getEmpresa().getId());
            ps.setTimestamp(8, new Timestamp(System.currentTimeMillis()));
            ps.setInt(9, vaga.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PortalException("Erro ao atualizar vaga: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) throws PortalException {
        String sql = "DELETE FROM vagas WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451)
                throw new PortalException("Nao e possivel excluir a vaga pois existem candidaturas vinculadas a ela.", e);
            throw new PortalException("Erro ao excluir vaga: " + e.getMessage(), e);
        }
    }

    @Override
    public Vaga buscarPorId(int id) throws PortalException {
        String sql = SQL_SELECT + "WHERE v.id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao buscar vaga: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Vaga> listar() throws PortalException {
        List<Vaga> lista = new ArrayList<>();
        String sql = SQL_SELECT + "ORDER BY v.titulo";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new PortalException("Erro ao listar vagas: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public List<Vaga> filtrarPorStatus(StatusVaga status) throws PortalException {
        List<Vaga> lista = new ArrayList<>();
        String sql = SQL_SELECT + "WHERE v.status=? ORDER BY v.titulo";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao filtrar vagas: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public List<Vaga> filtrarPorEmpresa(int empresaId) throws PortalException {
        List<Vaga> lista = new ArrayList<>();
        String sql = SQL_SELECT + "WHERE v.empresaId=? ORDER BY v.titulo";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, empresaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao filtrar vagas por empresa: " + e.getMessage(), e);
        }
        return lista;
    }

    private Vaga mapear(ResultSet rs) throws SQLException {
        int empUsuarioIdRaw = rs.getInt("emp_usuarioId");
        Integer empUsuarioId = rs.wasNull() ? null : empUsuarioIdRaw;

        Empresa empresa = new Empresa(
                rs.getInt("emp_id"),
                rs.getString("razaoSocial"),
                rs.getString("nomeFantasia"),
                rs.getString("cnpj"),
                rs.getString("emp_email"),
                rs.getString("emp_telefone"),
                StatusEmpresa.valueOf(rs.getString("emp_status")),
                empUsuarioId
        );

        Vaga vaga = new Vaga(
                rs.getInt("id"),
                rs.getString("titulo"),
                rs.getString("descricao"),
                rs.getString("requisitos"),
                rs.getBigDecimal("bolsa"),
                ModalidadeVaga.valueOf(rs.getString("modalidade")),
                StatusVaga.valueOf(rs.getString("status")),
                empresa
        );
        // Campos adicionados pelo portal/API (podem ser nulos em vagas antigas)
        vaga.setArea(rs.getString("area"));
        vaga.setLocal(rs.getString("local"));
        vaga.setCargaHoraria(rs.getString("cargaHoraria"));
        vaga.setAtividades(rs.getString("atividades"));
        return vaga;
    }
}
