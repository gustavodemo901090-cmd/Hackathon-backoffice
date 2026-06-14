package br.edu.unialfa.dao;

import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.model.Empresa;
import br.edu.unialfa.model.StatusEmpresa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpresaDAO extends Dao implements IEmpresaDAO {

    @Override
    public void inserir(Empresa empresa) throws PortalException {
        String sql = "INSERT INTO empresas (razaoSocial, nomeFantasia, cnpj, email, telefone, status, usuarioId, createdAt, updatedAt) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, empresa.getRazaoSocial());
            ps.setString(2, empresa.getNomeFantasia());
            ps.setString(3, empresa.getCnpj());
            ps.setString(4, empresa.getEmail());
            ps.setString(5, empresa.getTelefone());
            ps.setString(6, empresa.getStatus().name());
            if (empresa.getUsuarioId() != null) ps.setInt(7, empresa.getUsuarioId());
            else ps.setNull(7, Types.INTEGER);
            ps.setTimestamp(8, new Timestamp(System.currentTimeMillis()));
            ps.setTimestamp(9, new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) empresa.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062)
                throw new PortalException("Ja existe uma empresa com esse CNPJ ou e-mail.", e);
            throw new PortalException("Erro ao inserir empresa: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Empresa empresa) throws PortalException {
        String sql = "UPDATE empresas SET razaoSocial=?, nomeFantasia=?, cnpj=?, email=?, telefone=?, status=?, updatedAt=? WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, empresa.getRazaoSocial());
            ps.setString(2, empresa.getNomeFantasia());
            ps.setString(3, empresa.getCnpj());
            ps.setString(4, empresa.getEmail());
            ps.setString(5, empresa.getTelefone());
            ps.setString(6, empresa.getStatus().name());
            ps.setTimestamp(7, new Timestamp(System.currentTimeMillis()));
            ps.setInt(8, empresa.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062)
                throw new PortalException("Ja existe outra empresa com esse CNPJ ou e-mail.", e);
            throw new PortalException("Erro ao atualizar empresa: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) throws PortalException {
        String sql = "DELETE FROM empresas WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451)
                throw new PortalException("Nao e possivel excluir a empresa pois existem vagas vinculadas a ela.", e);
            throw new PortalException("Erro ao excluir empresa: " + e.getMessage(), e);
        }
    }

    @Override
    public Empresa buscarPorId(int id) throws PortalException {
        String sql = "SELECT * FROM empresas WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao buscar empresa: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Empresa> listar() throws PortalException {
        List<Empresa> lista = new ArrayList<>();
        String sql = "SELECT * FROM empresas ORDER BY razaoSocial";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new PortalException("Erro ao listar empresas: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public List<Empresa> buscarPorNomeOuCnpj(String termo) throws PortalException {
        List<Empresa> lista = new ArrayList<>();
        String sql = "SELECT * FROM empresas WHERE razaoSocial LIKE ? OR nomeFantasia LIKE ? OR cnpj LIKE ? ORDER BY razaoSocial";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String like = "%" + termo + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao pesquisar empresas: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void atualizarStatus(int id, StatusEmpresa status) throws PortalException {
        String sql = "UPDATE empresas SET status=?, updatedAt=? WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setTimestamp(2, new Timestamp(System.currentTimeMillis()));
            ps.setInt(3, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PortalException("Erro ao atualizar status da empresa: " + e.getMessage(), e);
        }
    }

    private Empresa mapear(ResultSet rs) throws SQLException {
        int usuarioIdRaw = rs.getInt("usuarioId");
        Integer usuarioId = rs.wasNull() ? null : usuarioIdRaw;
        return new Empresa(
                rs.getInt("id"),
                rs.getString("razaoSocial"),
                rs.getString("nomeFantasia"),
                rs.getString("cnpj"),
                rs.getString("email"),
                rs.getString("telefone"),
                StatusEmpresa.valueOf(rs.getString("status")),
                usuarioId
        );
    }
}
