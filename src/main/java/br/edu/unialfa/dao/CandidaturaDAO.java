package br.edu.unialfa.dao;

import br.edu.unialfa.exception.PortalException;
import br.edu.unialfa.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CandidaturaDAO extends Dao implements ICandidaturaDAO {

    // Uma única query com JOIN busca candidatura + aluno + vaga + empresa de uma vez.
    // Isso elimina o problema de N+1 consultas ao banco.
    private static final String SQL_SELECT =
        "SELECT c.id, c.dataCandidatura, c.status, c.observacao, " +
        "       a.id AS alu_id, a.nome AS alu_nome, a.email AS alu_email, " +
        "       a.telefone AS alu_tel, a.curso, a.periodo, a.aptoEstagio, a.usuarioId AS alu_usuarioId, " +
        "       v.id AS vag_id, v.titulo, v.descricao, v.requisitos, v.bolsa, v.modalidade, v.status AS vag_status, " +
        "       e.id AS emp_id, e.razaoSocial, e.nomeFantasia, e.cnpj, " +
        "       e.email AS emp_email, e.telefone AS emp_tel, e.status AS emp_status, e.usuarioId AS emp_usuarioId " +
        "FROM candidaturas c " +
        "JOIN alunos a   ON c.alunoId  = a.id " +
        "JOIN vagas v    ON c.vagaId   = v.id " +
        "JOIN empresas e ON v.empresaId = e.id ";

    @Override
    public void inserir(Candidatura c) throws PortalException {
        String sql = "INSERT INTO candidaturas (alunoId, vagaId, dataCandidatura, status, observacao) VALUES (?,?,?,?,?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, c.getAluno().getId());
            ps.setInt(2, c.getVaga().getId());
            ps.setTimestamp(3, new Timestamp(c.getDataCandidatura().toEpochMilli()));
            ps.setString(4, c.getStatus().name());
            ps.setString(5, c.getObservacao());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setId(rs.getInt(1));
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao inserir candidatura: " + e.getMessage(), e);
        }
    }

    @Override
    public void atualizar(Candidatura c) throws PortalException {
        String sql = "UPDATE candidaturas SET alunoId=?, vagaId=?, dataCandidatura=?, status=?, observacao=? WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getAluno().getId());
            ps.setInt(2, c.getVaga().getId());
            ps.setTimestamp(3, new Timestamp(c.getDataCandidatura().toEpochMilli()));
            ps.setString(4, c.getStatus().name());
            ps.setString(5, c.getObservacao());
            ps.setInt(6, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PortalException("Erro ao atualizar candidatura: " + e.getMessage(), e);
        }
    }

    @Override
    public void excluir(int id) throws PortalException {
        String sql = "DELETE FROM candidaturas WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PortalException("Erro ao excluir candidatura: " + e.getMessage(), e);
        }
    }

    @Override
    public Candidatura buscarPorId(int id) throws PortalException {
        String sql = SQL_SELECT + "WHERE c.id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao buscar candidatura: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Candidatura> listar() throws PortalException {
        List<Candidatura> lista = new ArrayList<>();
        String sql = SQL_SELECT + "ORDER BY c.dataCandidatura DESC";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new PortalException("Erro ao listar candidaturas: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void atualizarStatus(int id, StatusCandidatura status) throws PortalException {
        String sql = "UPDATE candidaturas SET status=? WHERE id=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PortalException("Erro ao atualizar status da candidatura: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Candidatura> filtrarPorStatus(StatusCandidatura status) throws PortalException {
        List<Candidatura> lista = new ArrayList<>();
        String sql = SQL_SELECT + "WHERE c.status=? ORDER BY c.dataCandidatura DESC";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PortalException("Erro ao filtrar candidaturas: " + e.getMessage(), e);
        }
        return lista;
    }

    private Candidatura mapear(ResultSet rs) throws SQLException {
        int aluUsuId = rs.getInt("alu_usuarioId");
        Integer aluUsuarioId = rs.wasNull() ? null : aluUsuId;

        Aluno aluno = new Aluno(
                rs.getInt("alu_id"),
                rs.getString("alu_nome"),
                rs.getString("alu_email"),
                rs.getString("alu_tel"),
                rs.getString("curso"),
                rs.getInt("periodo"),
                rs.getBoolean("aptoEstagio"),
                aluUsuarioId
        );

        int empUsuId = rs.getInt("emp_usuarioId");
        Integer empUsuarioId = rs.wasNull() ? null : empUsuId;

        Empresa empresa = new Empresa(
                rs.getInt("emp_id"),
                rs.getString("razaoSocial"),
                rs.getString("nomeFantasia"),
                rs.getString("cnpj"),
                rs.getString("emp_email"),
                rs.getString("emp_tel"),
                StatusEmpresa.valueOf(rs.getString("emp_status")),
                empUsuarioId
        );

        Vaga vaga = new Vaga(
                rs.getInt("vag_id"),
                rs.getString("titulo"),
                rs.getString("descricao"),
                rs.getString("requisitos"),
                rs.getBigDecimal("bolsa"),
                ModalidadeVaga.valueOf(rs.getString("modalidade")),
                StatusVaga.valueOf(rs.getString("vag_status")),
                empresa
        );

        return new Candidatura(
                rs.getInt("id"),
                aluno,
                vaga,
                rs.getTimestamp("dataCandidatura").toInstant(),
                StatusCandidatura.valueOf(rs.getString("status")),
                rs.getString("observacao")
        );
    }
}
