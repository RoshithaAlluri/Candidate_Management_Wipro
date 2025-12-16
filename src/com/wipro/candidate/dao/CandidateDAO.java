package com.wipro.candidate.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import com.wipro.candidate.bean.CandidateBean;
import com.wipro.candidate.util.DBUtil;

public class CandidateDAO {

    public String addCandidate(CandidateBean candidateBean) {
        Connection con = null;
        PreparedStatement ps = null;
        try {
            con = DBUtil.getDBConn();
            if (con == null) return "FAIL"; // Stop if no connection

            String sql = "INSERT INTO CANDIDATE_TBL (ID, NAME, M1, M2, M3, RESULT, GRADE) VALUES (?, ?, ?, ?, ?, ?, ?)";
            ps = con.prepareStatement(sql);
            ps.setString(1, candidateBean.getId());
            ps.setString(2, candidateBean.getName());
            ps.setInt(3, candidateBean.getM1());
            ps.setInt(4, candidateBean.getM2());
            ps.setInt(5, candidateBean.getM3());
            ps.setString(6, candidateBean.getResult());
            ps.setString(7, candidateBean.getGrade());

            if (ps.executeUpdate() > 0) {
                return "SUCCESS";
            }
            return "FAIL";
        } catch (SQLException e) {
            e.printStackTrace();
            return "FAIL";
        } finally {
            closeResources(con, ps, null);
        }
    }

    public ArrayList<CandidateBean> getByResult(String criteria) {
        ArrayList<CandidateBean> list = new ArrayList<>();
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        String sql = "";

        try {
            con = DBUtil.getDBConn();
            if (con == null) return null;

            if ("ALL".equalsIgnoreCase(criteria)) sql = "SELECT * FROM CANDIDATE_TBL";
            else if ("PASS".equalsIgnoreCase(criteria)) sql = "SELECT * FROM CANDIDATE_TBL WHERE RESULT = 'PASS'";
            else if ("FAIL".equalsIgnoreCase(criteria)) sql = "SELECT * FROM CANDIDATE_TBL WHERE RESULT = 'FAIL'";
            else return null;

            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();

            while (rs.next()) {
                CandidateBean cb = new CandidateBean();
                cb.setId(rs.getString("ID"));
                cb.setName(rs.getString("NAME"));
                cb.setM1(rs.getInt("M1"));
                cb.setM2(rs.getInt("M2"));
                cb.setM3(rs.getInt("M3"));
                cb.setResult(rs.getString("RESULT"));
                cb.setGrade(rs.getString("GRADE"));
                list.add(cb);
            }
            return list.isEmpty() ? null : list;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        } finally {
            closeResources(con, ps, rs);
        }
    }

    public String generateCandidateId(String name) {
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        String newId = "";
        try {
            con = DBUtil.getDBConn();
            if (con == null) return "";

            // 1. Increment Sequence
            ps = con.prepareStatement("UPDATE CANDID_SEQ SET next_val = next_val + 1");
            ps.executeUpdate();
            ps.close();

            // 2. Fetch New Sequence Value
            ps = con.prepareStatement("SELECT next_val FROM CANDID_SEQ");
            rs = ps.executeQuery();
            int seqVal = 0;
            if (rs.next()) {
                seqVal = rs.getInt("next_val"); // Matches the SQL column name
            }

            // 3. Generate ID (XX + Sequence)
            if (name != null && name.length() >= 2) {
                newId = name.substring(0, 2).toUpperCase() + seqVal;
            } else {
                newId = "XX" + seqVal;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            closeResources(con, ps, rs);
        }
        return newId;
    }

    private void closeResources(Connection con, PreparedStatement ps, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (ps != null) ps.close();
            if (con != null) con.close();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}